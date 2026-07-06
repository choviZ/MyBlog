package com.vv.blog.comment.dto.resp;

import lombok.Data;

import java.util.Date;

@Data
public class CommentRespDTO {

    private Long id;

    private Long articleId;

    private Long parentId;

    private Long replyToId;

    private String content;

    private String authorName;

    private String replyToName;

    private Long userId;

    private Date createTime;
}
