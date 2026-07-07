package com.vv.blog.visitorlog.dto.resp;

import lombok.Data;

import java.util.Date;

@Data
public class VisitorLogRespDTO {

    private Long id;

    /** 脱敏后的 IP（最后一段置 *） */
    private String ip;

    private String path;

    private String routeName;

    private Long articleId;

    private String referer;

    private String userAgent;

    private Long userId;

    private String sessionId;

    private Date createTime;
}
