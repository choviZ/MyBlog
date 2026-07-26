package com.vv.blog.article.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.vv.blog.article.dto.req.ArticlePageReqDTO;
import com.vv.blog.article.dto.req.ArticlePublishReqDTO;
import com.vv.blog.article.dto.resp.ArticleDetailRespDTO;
import com.vv.blog.article.dto.resp.ArticleListItemRespDTO;

public interface ArticleService {

    Long publish(ArticlePublishReqDTO req);

    void update(Long id, ArticlePublishReqDTO req);

    ArticleDetailRespDTO detail(Long id);

    IPage<ArticleListItemRespDTO> page(ArticlePageReqDTO req);

    void delete(Long id);

    void updateStatus(Long id, Integer status);
}
