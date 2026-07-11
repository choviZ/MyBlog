package com.vv.blog.siteconfig.dao.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.vv.blog.common.BaseDO;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("site_config")
public class SiteConfigDO extends BaseDO {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String siteName;

    private String slogan;
}
