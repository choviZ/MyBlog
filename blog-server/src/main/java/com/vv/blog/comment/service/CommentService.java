package com.vv.blog.comment.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.vv.blog.comment.dto.req.CommentCreateReqDTO;
import com.vv.blog.comment.dto.req.CommentPageReqDTO;
import com.vv.blog.comment.dto.resp.CommentRespDTO;
import com.vv.blog.comment.dto.resp.CommentWithRepliesRespDTO;

public interface CommentService {

    Long create(Long articleId, CommentCreateReqDTO req, String ip);

    IPage<CommentWithRepliesRespDTO> pageByArticle(Long articleId, Long current, Long size);

    IPage<CommentRespDTO> page(CommentPageReqDTO req);

    void delete(Long id);
}
