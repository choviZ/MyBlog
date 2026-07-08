package com.vv.blog.danmaku.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.vv.blog.danmaku.dto.req.DanmakuCreateReqDTO;
import com.vv.blog.danmaku.dto.req.DanmakuPageReqDTO;
import com.vv.blog.danmaku.dto.resp.DanmakuRespDTO;
import com.vv.blog.danmaku.service.DanmakuService;
import com.vv.blog.result.Result;
import com.vv.blog.result.Results;
import com.vv.blog.visitorlog.util.IpUtils;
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

import java.util.List;

@RestController
@RequiredArgsConstructor
public class DanmakuController {

    private final DanmakuService danmakuService;

    /** 发弹幕（公开） */
    @PostMapping("/api/danmaku")
    public Result<Long> create(@Valid @RequestBody DanmakuCreateReqDTO req,
                               HttpServletRequest request) {
        String ip = IpUtils.getClientIp(request);
        Long userId = StpUtil.isLogin() ? StpUtil.getLoginIdAsLong() : null;
        return Results.success(danmakuService.create(req, ip, userId));
    }

    /** 拉最新 N 条弹幕（公开，不返回 IP） */
    @GetMapping("/api/danmaku")
    public Result<List<DanmakuRespDTO>> listLatest(
            @RequestParam(required = false, defaultValue = "50") Integer limit) {
        return Results.success(danmakuService.listLatest(limit));
    }

    /** 管理端分页 */
    @SaCheckLogin
    @GetMapping("/api/danmaku/page")
    public Result<IPage<DanmakuRespDTO>> page(@ModelAttribute DanmakuPageReqDTO req) {
        return Results.success(danmakuService.page(req));
    }

    /** 删除弹幕 */
    @SaCheckLogin
    @DeleteMapping("/api/danmaku/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        danmakuService.delete(id);
        return Results.success();
    }
}
