package com.vv.blog.dashboard.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.vv.blog.article.dao.entity.ArticleDO;
import com.vv.blog.article.dao.mapper.ArticleMapper;
import com.vv.blog.dashboard.dto.resp.DashboardSummaryRespDTO;
import com.vv.blog.dashboard.service.DashboardService;
import com.vv.blog.note.dao.entity.NoteDO;
import com.vv.blog.note.dao.mapper.NoteMapper;
import com.vv.blog.visitorlog.dao.entity.VisitorLogDO;
import com.vv.blog.visitorlog.dao.mapper.VisitorLogMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;

@Service
@RequiredArgsConstructor
public class DashboardServiceImpl implements DashboardService {

    private final ArticleMapper articleMapper;
    private final NoteMapper noteMapper;
    private final VisitorLogMapper visitorLogMapper;

    @Override
    public DashboardSummaryRespDTO summary() {
        long articleCount = articleMapper.selectCount(new LambdaQueryWrapper<ArticleDO>());
        long noteCount = noteMapper.selectCount(new LambdaQueryWrapper<NoteDO>());

        Date todayStart = Date.from(LocalDate.now()
                .atStartOfDay(ZoneId.systemDefault())
                .toInstant());
        long todayPv = visitorLogMapper.selectCount(new LambdaQueryWrapper<VisitorLogDO>()
                .ge(VisitorLogDO::getCreateTime, todayStart));
        long todayUv = visitorLogMapper.countDistinctSessionSince(todayStart);

        return DashboardSummaryRespDTO.builder()
                .articleCount(articleCount)
                .noteCount(noteCount)
                .todayPv(todayPv)
                .todayUv(todayUv)
                .build();
    }
}
