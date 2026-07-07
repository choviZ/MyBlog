package com.vv.blog.visitorlog.dto.req;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class VisitorLogCreateReqDTO {

    @NotBlank(message = "path 不能为空")
    @Size(max = 500, message = "path 过长")
    private String path;

    @Size(max = 50)
    private String routeName;

    private Long articleId;

    @Size(max = 500)
    private String referer;

    @Size(max = 64)
    private String sessionId;
}
