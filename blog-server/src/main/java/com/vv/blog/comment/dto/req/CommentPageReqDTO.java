package com.vv.blog.comment.dto.req;

import lombok.Data;

@Data
public class CommentPageReqDTO {

    private Long current = 1L;

    private Long size = 10L;

    private Long articleId;

    private String keyword;
}
