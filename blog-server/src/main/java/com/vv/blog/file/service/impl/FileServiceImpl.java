package com.vv.blog.file.service.impl;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.IdUtil;
import com.vv.blog.exception.BaseErrorCode;
import com.vv.blog.exception.ServiceException;
import com.vv.blog.file.dto.resp.FileUploadRespDTO;
import com.vv.blog.file.service.FileService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

import java.text.SimpleDateFormat;
import java.util.Date;

@Slf4j
@Service
@RequiredArgsConstructor
public class FileServiceImpl implements FileService {

    private static final String BUCKET = "blog";

    private final S3Client s3Client;

    @Value("${rustfs.public-url-prefix}")
    private String publicUrlPrefix;

    @Override
    public FileUploadRespDTO upload(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new ServiceException(BaseErrorCode.FILE_EMPTY);
        }
        String original = file.getOriginalFilename();
        String ext = FileUtil.extName(original);
        String datePath = new SimpleDateFormat("yyyy/MM/dd").format(new Date());
        String key = datePath + "/" + IdUtil.fastSimpleUUID() + (ext == null || ext.isEmpty() ? "" : "." + ext);

        try {
            PutObjectRequest putReq = PutObjectRequest.builder()
                    .bucket(BUCKET)
                    .key(key)
                    .contentType(file.getContentType())
                    .contentLength(file.getSize())
                    .build();
            s3Client.putObject(putReq, RequestBody.fromInputStream(file.getInputStream(), file.getSize()));
        } catch (Exception e) {
            log.error("[upload] 上传到 RustFS 失败 key={}", key, e);
            throw new ServiceException(BaseErrorCode.FILE_UPLOAD_FAILED);
        }

        FileUploadRespDTO resp = new FileUploadRespDTO();
        resp.setUrl(publicUrlPrefix + "/" + key);
        resp.setKey(key);
        resp.setSize(file.getSize());
        resp.setContentType(file.getContentType());
        return resp;
    }
}
