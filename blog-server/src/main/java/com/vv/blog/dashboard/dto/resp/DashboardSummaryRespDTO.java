package com.vv.blog.dashboard.dto.resp;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class DashboardSummaryRespDTO {

    private Long articleCount;

    private Long noteCount;

    private Long todayPv;

    private Long todayUv;
}
