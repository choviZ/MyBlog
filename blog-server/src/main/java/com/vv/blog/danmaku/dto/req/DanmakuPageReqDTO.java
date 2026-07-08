package com.vv.blog.danmaku.dto.req;

import lombok.Data;

import java.util.Date;

@Data
public class DanmakuPageReqDTO {

    private Long current = 1L;

    private Long size = 10L;

    private String keyword;

    private Date startDate;

    private Date endDate;
}
