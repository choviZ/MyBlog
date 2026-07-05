package com.vv.blog.note.dao.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import com.vv.blog.common.BaseDO;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName(value = "note", autoResultMap = true)
public class NoteDO extends BaseDO {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String content;

    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<String> images;
}
