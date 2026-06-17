package com.vv.blog.category.dto.resp;

import lombok.Data;

import java.util.Date;

@Data
public class CategoryListItemRespDTO {

    private Long id;

    private String name;

    private Long parentId;

    private Integer sortOrder;

    private Date createTime;
}
