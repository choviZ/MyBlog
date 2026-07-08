package com.vv.blog.danmaku.dao.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.vv.blog.common.BaseDO;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("danmaku")
public class DanmakuDO extends BaseDO {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String content;

    private String authorName;

    private String authorIp;

    private Long userId;
}
