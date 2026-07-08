package com.vv.blog.danmaku.dto.resp;

import lombok.Data;

import java.util.Date;

@Data
public class DanmakuRespDTO {

    private Long id;

    private String content;

    private String authorName;

    /** 管理端列表才返回，公开接口不返回（避免泄露访客 IP） */
    private String authorIp;

    private Long userId;

    private Date createTime;
}
