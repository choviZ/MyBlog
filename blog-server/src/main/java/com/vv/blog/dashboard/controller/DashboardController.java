package com.vv.blog.dashboard.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import com.vv.blog.dashboard.dto.resp.DashboardSummaryRespDTO;
import com.vv.blog.dashboard.service.DashboardService;
import com.vv.blog.result.Result;
import com.vv.blog.result.Results;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final DashboardService dashboardService;

    @SaCheckLogin
    @GetMapping("/summary")
    public Result<DashboardSummaryRespDTO> summary() {
        return Results.success(dashboardService.summary());
    }
}
