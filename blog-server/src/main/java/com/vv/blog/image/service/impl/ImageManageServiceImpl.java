package com.vv.blog.image.service.impl;

import cn.hutool.core.util.StrUtil;
import com.vv.blog.article.dao.entity.ArticleDO;
import com.vv.blog.article.dao.mapper.ArticleMapper;
import com.vv.blog.exception.BaseErrorCode;
import com.vv.blog.exception.ServiceException;
import com.vv.blog.image.dto.req.ImagePageReqDTO;
import com.vv.blog.image.dto.resp.ImageItemRespDTO;
import com.vv.blog.image.dto.resp.ImagePageRespDTO;
import com.vv.blog.image.service.ImageManageService;
import com.vv.blog.note.dao.entity.NoteDO;
import com.vv.blog.note.dao.mapper.NoteMapper;
import com.vv.blog.user.dao.entity.UserDO;
import com.vv.blog.user.dao.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;
import software.amazon.awssdk.core.ResponseInputStream;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.GetObjectResponse;
import software.amazon.awssdk.services.s3.model.HeadObjectRequest;
import software.amazon.awssdk.services.s3.model.ListObjectsV2Request;
import software.amazon.awssdk.services.s3.model.ListObjectsV2Response;
import software.amazon.awssdk.services.s3.model.S3Exception;
import software.amazon.awssdk.services.s3.model.S3Object;

import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

@Slf4j
@Service
@RequiredArgsConstructor
public class ImageManageServiceImpl implements ImageManageService {

    private static final String BUCKET = "blog";
    private static final long REFERENCED_CACHE_TTL_MS = 30_000L;
    private static final Pattern MARKDOWN_IMAGE_PATTERN = Pattern.compile("!\\[[^\\]]*\\]\\(([^)\\s]+)[^)]*\\)");

    private final S3Client s3Client;
    private final ArticleMapper articleMapper;
    private final NoteMapper noteMapper;
    private final UserMapper userMapper;

    @Value("${rustfs.public-url-prefix}")
    private String publicUrlPrefix;

    private volatile Set<String> referencedKeysCache;
    private volatile long referencedKeysCacheAt;

    @Override
    public ImagePageRespDTO pageImages(ImagePageReqDTO req) {
        int current = req.getCurrent() == null || req.getCurrent() < 1 ? 1 : req.getCurrent();
        int size = req.getSize() == null || req.getSize() < 1 ? 20 : Math.min(req.getSize(), 100);
        String filter = StrUtil.isBlank(req.getFilter()) ? "all" : req.getFilter();
        String keyword = StrUtil.isBlank(req.getKeyword()) ? null : req.getKeyword().trim();

        List<S3Object> objects = listAllObjects();
        Set<String> referenced = getReferencedKeys();

        List<ImageItemRespDTO> all = new ArrayList<>(objects.size());
        for (S3Object obj : objects) {
            String key = obj.key();
            boolean ref = referenced.contains(key);
            if (!matchesFilter(filter, ref)) continue;
            if (keyword != null && !key.contains(keyword)) continue;
            all.add(toDTO(obj, ref));
        }

        int total = all.size();
        int from = Math.min((current - 1) * size, total);
        int to = Math.min(from + size, total);
        List<ImageItemRespDTO> page = new ArrayList<>(all.subList(from, to));

        ImagePageRespDTO resp = new ImagePageRespDTO();
        resp.setRecords(page);
        resp.setTotal((long) total);
        return resp;
    }

    @Override
    public void deleteImage(String key) {
        if (StrUtil.isBlank(key)) {
            throw new ServiceException(BaseErrorCode.FILE_EMPTY);
        }
        ensureExists(key);
        if (getReferencedKeys().contains(key)) {
            throw new ServiceException(BaseErrorCode.FILE_REFERENCED);
        }
        try {
            s3Client.deleteObject(DeleteObjectRequest.builder().bucket(BUCKET).key(key).build());
        } catch (Exception e) {
            log.error("[deleteImage] 删除失败 key={}", key, e);
            throw new ServiceException(BaseErrorCode.FILE_DELETE_FAILED);
        }
    }

    @Override
    public void deleteImages(List<String> keys) {
        if (keys == null || keys.isEmpty()) {
            throw new ServiceException(BaseErrorCode.FILE_EMPTY);
        }
        Set<String> referenced = getReferencedKeys();
        for (String key : keys) {
            if (StrUtil.isBlank(key)) continue;
            if (referenced.contains(key)) {
                throw new ServiceException("文件 " + key + " 被引用，无法删除", BaseErrorCode.FILE_REFERENCED);
            }
        }
        for (String key : keys) {
            if (StrUtil.isBlank(key)) continue;
            try {
                s3Client.deleteObject(DeleteObjectRequest.builder().bucket(BUCKET).key(key).build());
            } catch (Exception e) {
                log.error("[deleteImages] 删除失败 key={}", key, e);
                throw new ServiceException("文件 " + key + " 删除失败", BaseErrorCode.FILE_DELETE_FAILED);
            }
        }
    }

    @Override
    public ResponseEntity<StreamingResponseBody> downloadImage(String key) {
        if (StrUtil.isBlank(key)) {
            throw new ServiceException(BaseErrorCode.FILE_EMPTY);
        }
        ensureExists(key);

        ResponseInputStream<GetObjectResponse> stream;
        String contentType;
        try {
            stream = s3Client.getObject(GetObjectRequest.builder().bucket(BUCKET).key(key).build());
            contentType = stream.response().contentType();
        } catch (Exception e) {
            log.error("[downloadImage] 下载失败 key={}", key, e);
            throw new ServiceException(BaseErrorCode.FILE_DOWNLOAD_FAILED);
        }
        HttpHeaders headers = new HttpHeaders();
        if (StrUtil.isNotBlank(contentType)) {
            headers.setContentType(MediaType.parseMediaType(contentType));
        } else {
            headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
        }
        headers.setContentDisposition(ContentDisposition.attachment()
                .filename(basename(key))
                .build());
        StreamingResponseBody body = out -> {
            try (stream) {
                stream.transferTo(out);
            }
        };
        return ResponseEntity.ok().headers(headers).body(body);
    }

    @Override
    public ResponseEntity<StreamingResponseBody> downloadImagesAsZip(List<String> keys) {
        if (keys == null || keys.isEmpty()) {
            throw new ServiceException(BaseErrorCode.FILE_EMPTY);
        }
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
        String zipName = "images-" + new SimpleDateFormat("yyyyMMddHHmmss").format(new Date()) + ".zip";
        headers.setContentDisposition(ContentDisposition.attachment().filename(zipName).build());

        StreamingResponseBody body = out -> {
            Set<String> usedNames = new HashSet<>();
            try (ZipOutputStream zos = new ZipOutputStream(out)) {
                for (String key : keys) {
                    if (StrUtil.isBlank(key)) continue;
                    try (ResponseInputStream<GetObjectResponse> stream = s3Client.getObject(
                            GetObjectRequest.builder().bucket(BUCKET).key(key).build())) {
                        zos.putNextEntry(new ZipEntry(dedupeName(basename(key), usedNames)));
                        stream.transferTo(zos);
                        zos.closeEntry();
                    } catch (S3Exception e) {
                        log.warn("[downloadImagesAsZip] 跳过不存在的 key={} ({})", key, e.statusCode());
                    }
                }
            } catch (IOException e) {
                log.error("[downloadImagesAsZip] zip 写入失败", e);
                throw new ServiceException(BaseErrorCode.FILE_DOWNLOAD_FAILED);
            }
        };
        return ResponseEntity.ok().headers(headers).body(body);
    }

    // ===== helpers =====

    private List<S3Object> listAllObjects() {
        List<S3Object> all = new ArrayList<>();
        String token = null;
        try {
            do {
                ListObjectsV2Request.Builder b = ListObjectsV2Request.builder()
                        .bucket(BUCKET)
                        .maxKeys(1000);
                if (token != null) b.continuationToken(token);
                ListObjectsV2Response resp = s3Client.listObjectsV2(b.build());
                all.addAll(resp.contents());
                token = resp.isTruncated() ? resp.nextContinuationToken() : null;
            } while (token != null);
        } catch (Exception e) {
            log.error("[listAllObjects] 列出对象失败", e);
            throw new ServiceException(BaseErrorCode.FILE_LIST_FAILED);
        }
        return all;
    }

    private Set<String> getReferencedKeys() {
        Set<String> cached = referencedKeysCache;
        if (cached != null && System.currentTimeMillis() - referencedKeysCacheAt < REFERENCED_CACHE_TTL_MS) {
            return cached;
        }
        Set<String> refs = new HashSet<>();
        String prefix = publicUrlPrefix.endsWith("/") ? publicUrlPrefix : publicUrlPrefix + "/";

        for (ArticleDO a : articleMapper.selectList(null)) {
            addUrlKey(a.getCoverUrl(), prefix, refs);
            extractMdUrls(a.getContent(), prefix, refs);
        }
        for (NoteDO n : noteMapper.selectList(null)) {
            if (n.getImages() != null) {
                for (String url : n.getImages()) {
                    addUrlKey(url, prefix, refs);
                }
            }
            extractMdUrls(n.getContent(), prefix, refs);
        }
        for (UserDO u : userMapper.selectList(null)) {
            addUrlKey(u.getAvatarUrl(), prefix, refs);
        }

        referencedKeysCache = refs;
        referencedKeysCacheAt = System.currentTimeMillis();
        return refs;
    }

    private void extractMdUrls(String markdown, String prefix, Set<String> refs) {
        if (StrUtil.isBlank(markdown)) return;
        Matcher m = MARKDOWN_IMAGE_PATTERN.matcher(markdown);
        while (m.find()) {
            addUrlKey(m.group(1), prefix, refs);
        }
    }

    private void addUrlKey(String url, String prefix, Set<String> refs) {
        if (StrUtil.isBlank(url)) return;
        if (!url.startsWith(prefix)) return;
        refs.add(url.substring(prefix.length()));
    }

    private boolean matchesFilter(String filter, boolean referenced) {
        if ("orphan".equalsIgnoreCase(filter)) return !referenced;
        if ("used".equalsIgnoreCase(filter)) return referenced;
        return true;
    }

    private ImageItemRespDTO toDTO(S3Object obj, boolean referenced) {
        ImageItemRespDTO dto = new ImageItemRespDTO();
        dto.setKey(obj.key());
        dto.setUrl(publicUrlPrefix + "/" + obj.key());
        dto.setSize(obj.size());
        dto.setLastModified(obj.lastModified() == null ? null : obj.lastModified().toString());
        dto.setContentType(guessContentType(obj.key()));
        dto.setReferenced(referenced);
        return dto;
    }

    private void ensureExists(String key) {
        try {
            s3Client.headObject(HeadObjectRequest.builder().bucket(BUCKET).key(key).build());
        } catch (S3Exception e) {
            if (e.statusCode() == 404) {
                throw new ServiceException(BaseErrorCode.FILE_NOT_FOUND);
            }
            log.error("[ensureExists] HeadObject 失败 key={}", key, e);
            throw new ServiceException(BaseErrorCode.FILE_NOT_FOUND);
        }
    }

    private static String basename(String key) {
        int idx = key.lastIndexOf('/');
        return idx >= 0 ? key.substring(idx + 1) : key;
    }

    private static String dedupeName(String name, Set<String> used) {
        if (used.add(name)) return name;
        String base = name;
        String ext = "";
        int dot = name.lastIndexOf('.');
        if (dot > 0) {
            base = name.substring(0, dot);
            ext = name.substring(dot);
        }
        for (int i = 1; i < 1000; i++) {
            String candidate = base + "(" + i + ")" + ext;
            if (used.add(candidate)) return candidate;
        }
        return name + UUID.randomUUID();
    }

    private static String guessContentType(String key) {
        return java.net.URLConnection.guessContentTypeFromName(key);
    }
}
