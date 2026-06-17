package com.vv.blog.category.dto.resp;

import lombok.Data;

import java.util.List;

@Data
public class CategoryTreeRespDTO {

    private Long id;

    private String name;

    private Long parentId;

    private Integer sortOrder;

    private List<CategoryTreeRespDTO> children;
}
