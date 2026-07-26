package com.vv.blog.article.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.vv.blog.article.dao.entity.ArticleDO;
import com.vv.blog.article.dao.mapper.ArticleMapper;
import com.vv.blog.article.dto.req.ArticlePageReqDTO;
import com.vv.blog.article.dto.req.ArticlePublishReqDTO;
import com.vv.blog.article.dto.resp.ArticleDetailRespDTO;
import com.vv.blog.article.dto.resp.ArticleListItemRespDTO;
import com.vv.blog.article.enums.ArticleStatusEnum;
import com.vv.blog.article.service.ArticleService;
import com.vv.blog.article.util.SummaryExtractor;
import com.vv.blog.exception.BaseErrorCode;
import com.vv.blog.exception.ServiceException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ArticleServiceImpl implements ArticleService {

    private static final long PAGE_SIZE_LIMIT = 50L;

    private final ArticleMapper articleMapper;

    @Override
    public Long publish(ArticlePublishReqDTO req) {
        ArticleDO article = new ArticleDO();
        BeanUtil.copyProperties(req, article);
        if (StrUtil.isBlank(article.getSummary())) {
            article.setSummary(SummaryExtractor.extract(article.getContent()));
        }
        if (article.getStatus() == null) {
            article.setStatus(ArticleStatusEnum.PUBLISHED);
        }
        article.setViewCount(0);
        articleMapper.insert(article);
        return article.getId();
    }

    @Override
    public void update(Long id, ArticlePublishReqDTO req) {
        ArticleDO article = articleMapper.selectById(id);
        if (article == null) {
            throw new ServiceException(BaseErrorCode.ARTICLE_NOT_FOUND);
        }
        BeanUtil.copyProperties(req, article);
        if (StrUtil.isBlank(article.getSummary())) {
            article.setSummary(SummaryExtractor.extract(article.getContent()));
        }
        articleMapper.updateById(article);
    }

    @Override
    public ArticleDetailRespDTO detail(Long id) {
        ArticleDO article = articleMapper.selectById(id);
        if (article == null) {
            throw new ServiceException(BaseErrorCode.ARTICLE_NOT_FOUND);
        }
        Integer status = article.getStatus();
        if (status == null || status != ArticleStatusEnum.PUBLISHED) {
            if (!StpUtil.isLogin()) {
                throw new ServiceException(BaseErrorCode.ARTICLE_NOT_FOUND);
            }
        }
        articleMapper.update(null, new LambdaUpdateWrapper<ArticleDO>()
                .setSql("view_count = view_count + 1")
                .eq(ArticleDO::getId, id));
        ArticleDetailRespDTO resp = BeanUtil.copyProperties(article, ArticleDetailRespDTO.class);
        resp.setViewCount(resp.getViewCount() + 1);
        return resp;
    }

    @Override
    public IPage<ArticleListItemRespDTO> page(ArticlePageReqDTO req) {
        long size = Math.min(req.getSize() == null ? 10L : req.getSize(), PAGE_SIZE_LIMIT);
        long current = req.getCurrent() == null ? 1L : req.getCurrent();
        Page<ArticleDO> page = new Page<>(current, size);

        LambdaQueryWrapper<ArticleDO> qw = new LambdaQueryWrapper<ArticleDO>()
                .eq(req.getStatus() != null, ArticleDO::getStatus, req.getStatus())
                .eq(req.getCategoryId() != null, ArticleDO::getCategoryId, req.getCategoryId())

                .and(StrUtil.isNotBlank(req.getKeyword()),
                        w -> w.like(ArticleDO::getTitle, req.getKeyword())
                              .or().like(ArticleDO::getSummary, req.getKeyword()))
                .orderByDesc(ArticleDO::getCreateTime);

        IPage<ArticleDO> result = articleMapper.selectPage(page, qw);
        return result.convert(article -> BeanUtil.copyProperties(article, ArticleListItemRespDTO.class));
    }

    @Override
    public void delete(Long id) {
        ArticleDO article = articleMapper.selectById(id);
        if (article == null) {
            throw new ServiceException(BaseErrorCode.ARTICLE_NOT_FOUND);
        }
        articleMapper.deleteById(id);
    }

    @Override
    public void updateStatus(Long id, Integer status) {
        ArticleDO article = articleMapper.selectById(id);
        if (article == null) {
            throw new ServiceException(BaseErrorCode.ARTICLE_NOT_FOUND);
        }
        articleMapper.update(null, new LambdaUpdateWrapper<ArticleDO>()
                .eq(ArticleDO::getId, id)
                .set(ArticleDO::getStatus, status));
    }
}
