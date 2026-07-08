package com.vv.blog.danmaku.dto.req;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class DanmakuCreateReqDTO {

    @NotBlank(message = "弹幕内容不能为空")
    @Size(max = 100, message = "弹幕不能超过 100 字")
    private String content;
}
