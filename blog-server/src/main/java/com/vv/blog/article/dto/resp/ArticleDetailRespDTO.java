package com.vv.blog.article.dto.resp;

import lombok.Data;

import java.util.Date;

@Data
public class ArticleDetailRespDTO {

    private Long id;
    private String title;
    private String summary;
    private String content;
    private String coverUrl;
    private Long categoryId;
    private Integer status;
    private Integer viewCount;
    private Date createTime;
    private Date updateTime;
}
