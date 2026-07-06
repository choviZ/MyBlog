package com.vv.blog.comment.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.vv.blog.comment.dto.req.CommentCreateReqDTO;
import com.vv.blog.comment.dto.req.CommentPageReqDTO;
import com.vv.blog.comment.dto.resp.CommentRespDTO;
import com.vv.blog.comment.dto.resp.CommentWithRepliesRespDTO;
import com.vv.blog.comment.service.CommentService;
import com.vv.blog.result.Result;
import com.vv.blog.result.Results;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class CommentController {

    private final CommentService commentService;

    /** 发表评论 */
    @PostMapping("/api/articles/{articleId}/comments")
    public Result<Long> create(@PathVariable Long articleId,
                               @Valid @RequestBody CommentCreateReqDTO req,
                               HttpServletRequest request) {
        return Results.success(commentService.create(articleId, req, extractIp(request)));
    }

    /** 文章评论分页（带前 5 条回复） */
    @GetMapping("/api/articles/{articleId}/comments")
    public Result<IPage<CommentWithRepliesRespDTO>> pageByArticle(@PathVariable Long articleId,
                                                                  @RequestParam(required = false, defaultValue = "1") Long current,
                                                                  @RequestParam(required = false, defaultValue = "10") Long size) {
        return Results.success(commentService.pageByArticle(articleId, current, size));
    }

    /** 管理端评论分页 */
    @SaCheckLogin
    @GetMapping("/api/comments")
    public Result<IPage<CommentRespDTO>> page(@ModelAttribute CommentPageReqDTO req) {
        return Results.success(commentService.page(req));
    }

    /** 删除评论 */
    @SaCheckLogin
    @DeleteMapping("/api/comments/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        commentService.delete(id);
        return Results.success();
    }

    private String extractIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (StrUtil.isNotBlank(ip) && !"unknown".equalsIgnoreCase(ip)) {
            int comma = ip.indexOf(',');
            if (comma > 0) {
                ip = ip.substring(0, comma);
            }
            return ip.trim();
        }
        ip = request.getHeader("X-Real-IP");
        if (StrUtil.isNotBlank(ip) && !"unknown".equalsIgnoreCase(ip)) {
            return ip.trim();
        }
        return request.getRemoteAddr();
    }
}
