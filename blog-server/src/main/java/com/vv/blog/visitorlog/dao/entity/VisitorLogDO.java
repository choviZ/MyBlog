package com.vv.blog.visitorlog.dao.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.vv.blog.common.BaseDO;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("visitor_log")
public class VisitorLogDO extends BaseDO {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String ip;

    private Integer ipHash;

    private String path;

    private String routeName;

    private Long articleId;

    private String referer;

    private String userAgent;

    private Long userId;

    private String sessionId;
}
