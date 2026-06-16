package com.vv.blog.article.dto.resp;

import lombok.Data;

import java.util.Date;

@Data
public class ArticleListItemRespDTO {

    private Long id;
    private String title;
    private String summary;
    private String coverUrl;
    private Integer status;
    private Integer viewCount;
    private Long categoryId;
    private Date createTime;
}
