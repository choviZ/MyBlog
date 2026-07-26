package com.vv.blog.article.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.vv.blog.article.dto.req.ArticlePageReqDTO;
import com.vv.blog.article.dto.req.ArticlePublishReqDTO;
import com.vv.blog.article.dto.resp.ArticleDetailRespDTO;
import com.vv.blog.article.dto.resp.ArticleListItemRespDTO;
import com.vv.blog.article.service.ArticleService;
import com.vv.blog.result.Result;
import com.vv.blog.result.Results;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/articles")
@RequiredArgsConstructor
public class ArticleController {

    private final ArticleService articleService;

    /** 发布文章 */
    @SaCheckLogin
    @PostMapping
    public Result<Long> publish(@Valid @RequestBody ArticlePublishReqDTO req) {
        return Results.success(articleService.publish(req));
    }

    /** 编辑文章 */
    @SaCheckLogin
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @Valid @RequestBody ArticlePublishReqDTO req) {
        articleService.update(id, req);
        return Results.success();
    }

    /** 文章详情 */
    @GetMapping("/{id}")
    public Result<ArticleDetailRespDTO> detail(@PathVariable Long id) {
        return Results.success(articleService.detail(id));
    }

    /** 文章分页列表 */
    @GetMapping
    public Result<IPage<ArticleListItemRespDTO>> page(@ModelAttribute ArticlePageReqDTO req) {
        return Results.success(articleService.page(req));
    }

    /** 删除文章 */
    @SaCheckLogin
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        articleService.delete(id);
        return Results.success();
    }

    /** 修改文章状态 */
    @SaCheckLogin
    @PatchMapping("/{id}/status")
    public Result<Void> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        articleService.updateStatus(id, status);
        return Results.success();
    }
}
