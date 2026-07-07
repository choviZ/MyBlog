package com.vv.blog.visitorlog.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.vv.blog.result.Result;
import com.vv.blog.result.Results;
import com.vv.blog.visitorlog.dto.req.VisitorLogCreateReqDTO;
import com.vv.blog.visitorlog.dto.req.VisitorLogPageReqDTO;
import com.vv.blog.visitorlog.dto.resp.VisitorLogRespDTO;
import com.vv.blog.visitorlog.service.VisitorLogService;
import com.vv.blog.visitorlog.util.IpUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Date;

@RestController
@RequiredArgsConstructor
public class VisitorLogController {

    private final VisitorLogService visitorLogService;

    /** 前端打点：永远返回 success，失败静默 */
    @PostMapping("/api/visitor-logs")
    public Result<Void> record(@Valid @RequestBody VisitorLogCreateReqDTO req,
                               HttpServletRequest request) {
        String ip = IpUtils.getClientIp(request);
        String ua = request.getHeader("User-Agent");
        Long userId = StpUtil.isLogin() ? StpUtil.getLoginIdAsLong() : null;
        visitorLogService.record(req, ip, ua, userId);
        return Results.success();
    }

    /** 管理端分页 */
    @SaCheckLogin
    @GetMapping("/api/visitor-logs/page")
    public Result<IPage<VisitorLogRespDTO>> page(@ModelAttribute VisitorLogPageReqDTO req) {
        return Results.success(visitorLogService.page(req));
    }

    /** 手动清理：删除 endDate 之前（含）的日志（逻辑删除） */
    @SaCheckLogin
    @DeleteMapping("/api/visitor-logs")
    public Result<Integer> deleteBefore(@RequestParam Date endDate) {
        return Results.success(visitorLogService.deleteBefore(endDate));
    }
}
