package com.vv.blog.visitorlog.dto.req;

import lombok.Data;

import java.util.Date;

@Data
public class VisitorLogPageReqDTO {

    private Long current = 1L;

    private Long size = 10L;

    private String ip;

    private String path;

    private Long articleId;

    private Date startDate;

    private Date endDate;
}
