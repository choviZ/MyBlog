package com.vv.blog.category.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import com.vv.blog.category.dto.req.CategoryCreateReqDTO;
import com.vv.blog.category.dto.resp.CategoryListItemRespDTO;
import com.vv.blog.category.dto.resp.CategoryTreeRespDTO;
import com.vv.blog.category.service.CategoryService;
import com.vv.blog.result.Result;
import com.vv.blog.result.Results;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/categories")
@RequiredArgsConstructor
public class CategoryController {

    private final CategoryService categoryService;

    @SaCheckLogin
    @PostMapping
    public Result<Long> create(@Valid @RequestBody CategoryCreateReqDTO req) {
        return Results.success(categoryService.create(req));
    }

    @SaCheckLogin
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @Valid @RequestBody CategoryCreateReqDTO req) {
        categoryService.update(id, req);
        return Results.success();
    }

    @SaCheckLogin
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        categoryService.delete(id);
        return Results.success();
    }

    @GetMapping("/tree")
    public Result<List<CategoryTreeRespDTO>> tree() {
        return Results.success(categoryService.tree());
    }

    @GetMapping
    public Result<List<CategoryListItemRespDTO>> list() {
        return Results.success(categoryService.list());
    }
}
