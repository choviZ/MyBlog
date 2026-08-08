package com.vv.blog.dashboard.service;

import com.vv.blog.dashboard.dto.resp.DashboardSummaryRespDTO;

public interface DashboardService {

    /**
     * 获取仪表盘汇总数据:文章总数、小记总数、今日 PV、今日 UV。
     * 文章/小记计数包含未发布草稿(管理端可见全量);
     * 今日 PV/UV 以服务器时区(Asia/Shanghai)当日 00:00 为起点。
     *
     * @return 汇总数据 DTO
     */
    DashboardSummaryRespDTO summary();
}
