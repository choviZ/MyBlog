package com.vv.blog.siteconfig.dto.req;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class SiteConfigUpdateReqDTO {

    @NotBlank(message = "站点名称不能为空")
    @Size(max = 100, message = "站点名称不能超过 100 字")
    private String siteName;

    @Size(max = 200, message = "首页标语不能超过 200 字")
    private String slogan;
}
