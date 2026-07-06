package com.vv.blog.comment.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.vv.blog.article.dao.entity.ArticleDO;
import com.vv.blog.article.dao.mapper.ArticleMapper;
import com.vv.blog.article.enums.ArticleStatusEnum;
import com.vv.blog.common.RateLimiter;
import com.vv.blog.comment.dao.entity.CommentDO;
import com.vv.blog.comment.dao.mapper.CommentMapper;
import com.vv.blog.comment.dto.req.CommentCreateReqDTO;
import com.vv.blog.comment.dto.req.CommentPageReqDTO;
import com.vv.blog.comment.dto.resp.CommentRespDTO;
import com.vv.blog.comment.dto.resp.CommentWithRepliesRespDTO;
import com.vv.blog.comment.service.CommentService;
import com.vv.blog.exception.BaseErrorCode;
import com.vv.blog.exception.ServiceException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CommentServiceImpl implements CommentService {

    private static final long PAGE_SIZE_LIMIT = 50L;

    private static final int REPLY_PRELOAD = 5;

    private static final int RATE_LIMIT_MAX = 3;

    private static final long RATE_LIMIT_WINDOW_MS = 60_000L;

    private final CommentMapper commentMapper;

    private final ArticleMapper articleMapper;

    private final RateLimiter rateLimiter;

    @Override
    public Long create(Long articleId, CommentCreateReqDTO req, String ip) {
        ArticleDO article = articleMapper.selectById(articleId);
        if (article == null || article.getStatus() == null
                || article.getStatus() != ArticleStatusEnum.PUBLISHED) {
            throw new ServiceException(BaseErrorCode.ARTICLE_NOT_FOUND);
        }

        if (!rateLimiter.tryAcquire(ip, RATE_LIMIT_MAX, RATE_LIMIT_WINDOW_MS)) {
            throw new ServiceException(BaseErrorCode.RATE_LIMIT_EXCEEDED);
        }

        Long parentId = req.getParentId() == null ? 0L : req.getParentId();
        Long replyToId = req.getReplyToId();

        if (parentId != 0L) {
            CommentDO parent = commentMapper.selectById(parentId);
            if (parent == null || !articleId.equals(parent.getArticleId())) {
                throw new ServiceException(BaseErrorCode.COMMENT_ARTICLE_MISMATCH);
            }
        }
        if (replyToId != null) {
            CommentDO replyTo = commentMapper.selectById(replyToId);
            if (replyTo == null || !articleId.equals(replyTo.getArticleId())) {
                throw new ServiceException(BaseErrorCode.COMMENT_ARTICLE_MISMATCH);
            }
        }

        CommentDO comment = new CommentDO();
        comment.setArticleId(articleId);
        comment.setParentId(parentId);
        comment.setReplyToId(replyToId);
        comment.setContent(req.getContent());
        comment.setAuthorIp(ip);

        if (StpUtil.isLogin()) {
            comment.setUserId(StpUtil.getLoginIdAsLong());
            comment.setAuthorName("博主");
        } else {
            comment.setAuthorName(generateGuestName(ip));
        }

        commentMapper.insert(comment);
        return comment.getId();
    }

    @Override
    public IPage<CommentWithRepliesRespDTO> pageByArticle(Long articleId, Long current, Long size) {
        long sz = Math.min(size == null ? 10L : size, PAGE_SIZE_LIMIT);
        long cur = current == null ? 1L : current;
        Page<CommentDO> page = new Page<>(cur, sz);

        LambdaQueryWrapper<CommentDO> qw = new LambdaQueryWrapper<CommentDO>()
                .eq(CommentDO::getArticleId, articleId)
                .eq(CommentDO::getParentId, 0L)
                .orderByDesc(CommentDO::getCreateTime);

        IPage<CommentDO> result = commentMapper.selectPage(page, qw);
        List<CommentDO> topComments = result.getRecords();
        if (topComments.isEmpty()) {
            return result.convert(c -> new CommentWithRepliesRespDTO());
        }

        List<Long> topIds = topComments.stream().map(CommentDO::getId).collect(Collectors.toList());

        Map<Long, Long> replyCountMap = new HashMap<>();
        for (Long topId : topIds) {
            Long count = commentMapper.selectCount(new LambdaQueryWrapper<CommentDO>()
                    .eq(CommentDO::getParentId, topId));
            replyCountMap.put(topId, count);
        }

        List<CommentDO> preloadedReplies = commentMapper.selectList(new LambdaQueryWrapper<CommentDO>()
                .in(CommentDO::getParentId, topIds)
                .orderByAsc(CommentDO::getCreateTime));
        Map<Long, List<CommentDO>> repliesGrouped = preloadedReplies.stream()
                .collect(Collectors.groupingBy(CommentDO::getParentId));
        Map<Long, List<CommentDO>> repliesTopN = new HashMap<>();
        for (Long topId : topIds) {
            List<CommentDO> all = repliesGrouped.getOrDefault(topId, Collections.emptyList());
            repliesTopN.put(topId, all.size() > REPLY_PRELOAD ? all.subList(0, REPLY_PRELOAD) : all);
        }

        List<Long> replyToIds = preloadedReplies.stream()
                .map(CommentDO::getReplyToId)
                .filter(java.util.Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());
        Map<Long, String> replyToNameMap = loadAuthorNames(replyToIds);

        List<CommentWithRepliesRespDTO> records = new ArrayList<>();
        for (CommentDO top : topComments) {
            CommentWithRepliesRespDTO dto = BeanUtil.copyProperties(top, CommentWithRepliesRespDTO.class);
            List<CommentDO> replies = repliesTopN.getOrDefault(top.getId(), Collections.emptyList());
            List<CommentRespDTO> replyDtos = replies.stream()
                    .map(r -> {
                        CommentRespDTO rd = BeanUtil.copyProperties(r, CommentRespDTO.class);
                        if (r.getReplyToId() != null) {
                            rd.setReplyToName(replyToNameMap.get(r.getReplyToId()));
                        }
                        return rd;
                    })
                    .collect(Collectors.toList());
            dto.setReplies(replyDtos);
            dto.setReplyCount(replyCountMap.getOrDefault(top.getId(), 0L));
            records.add(dto);
        }

        IPage<CommentWithRepliesRespDTO> r = new Page<>(cur, sz, result.getTotal());
        r.setRecords(records);
        return r;
    }

    @Override
    public IPage<CommentRespDTO> page(CommentPageReqDTO req) {
        long sz = Math.min(req.getSize() == null ? 10L : req.getSize(), PAGE_SIZE_LIMIT);
        long cur = req.getCurrent() == null ? 1L : req.getCurrent();
        Page<CommentDO> page = new Page<>(cur, sz);

        LambdaQueryWrapper<CommentDO> qw = new LambdaQueryWrapper<CommentDO>()
                .eq(req.getArticleId() != null, CommentDO::getArticleId, req.getArticleId())
                .like(StrUtil.isNotBlank(req.getKeyword()), CommentDO::getContent, req.getKeyword())
                .orderByDesc(CommentDO::getCreateTime);

        IPage<CommentDO> result = commentMapper.selectPage(page, qw);
        return result.convert(c -> BeanUtil.copyProperties(c, CommentRespDTO.class));
    }

    @Override
    public void delete(Long id) {
        CommentDO comment = commentMapper.selectById(id);
        if (comment == null) {
            throw new ServiceException(BaseErrorCode.COMMENT_NOT_FOUND);
        }
        commentMapper.deleteById(id);
        if (comment.getParentId() == 0L) {
            commentMapper.update(null, new LambdaUpdateWrapper<CommentDO>()
                    .set(CommentDO::getDelFlag, 1)
                    .eq(CommentDO::getParentId, id));
        }
    }

    private Map<Long, String> loadAuthorNames(List<Long> ids) {
        if (ids.isEmpty()) {
            return Collections.emptyMap();
        }
        List<CommentDO> targets = commentMapper.selectBatchIds(ids);
        return targets.stream().collect(Collectors.toMap(CommentDO::getId, CommentDO::getAuthorName));
    }

    private String generateGuestName(String ip) {
        if (StrUtil.isBlank(ip)) {
            return "访客";
        }
        int hash = ip.hashCode() & 0xFFFF;
        return "访客_" + String.format("%04x", hash);
    }
}
