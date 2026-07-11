package com.vv.blog.siteconfig.dto.resp;

import lombok.Data;

import java.util.Date;

@Data
public class SiteConfigRespDTO {

    private Long id;

    private String siteName;

    private String slogan;

    private Date createTime;

    private Date updateTime;
}
