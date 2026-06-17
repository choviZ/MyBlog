package com.vv.blog.category.service;

import com.vv.blog.category.dto.req.CategoryCreateReqDTO;
import com.vv.blog.category.dto.resp.CategoryListItemRespDTO;
import com.vv.blog.category.dto.resp.CategoryTreeRespDTO;

import java.util.List;

public interface CategoryService {

    Long create(CategoryCreateReqDTO req);

    void update(Long id, CategoryCreateReqDTO req);

    void delete(Long id);

    List<CategoryTreeRespDTO> tree();

    List<CategoryListItemRespDTO> list();
}
