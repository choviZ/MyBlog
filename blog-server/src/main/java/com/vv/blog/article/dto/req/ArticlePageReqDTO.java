package com.vv.blog.article.dto.req;

import lombok.Data;

@Data
public class ArticlePageReqDTO {

    private Long current = 1L;

    private Long size = 10L;

    private String keyword;

    private Integer status;

    private Long categoryId;
}
