package com.vv.blog.visitorlog.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.vv.blog.visitorlog.dao.entity.VisitorLogDO;
import com.vv.blog.visitorlog.dao.mapper.VisitorLogMapper;
import com.vv.blog.visitorlog.dto.req.VisitorLogCreateReqDTO;
import com.vv.blog.visitorlog.dto.req.VisitorLogPageReqDTO;
import com.vv.blog.visitorlog.dto.resp.VisitorLogRespDTO;
import com.vv.blog.visitorlog.service.VisitorLogService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.Date;

@Slf4j
@Service
@RequiredArgsConstructor
public class VisitorLogServiceImpl implements VisitorLogService {

    private static final long PAGE_SIZE_LIMIT = 50L;

    private static final int USER_AGENT_MAX = 500;

    private final VisitorLogMapper visitorLogMapper;

    @Override
    @Async("visitorLogExecutor")
    public void record(VisitorLogCreateReqDTO req, String ip, String userAgent, Long userId) {
        try {
            VisitorLogDO entity = new VisitorLogDO();
            entity.setIp(ip);
            entity.setIpHash(ip == null ? 0 : ip.hashCode());
            entity.setPath(req.getPath());
            entity.setRouteName(req.getRouteName());
            entity.setArticleId(req.getArticleId());
            entity.setReferer(req.getReferer());
            entity.setUserAgent(truncate(userAgent, USER_AGENT_MAX));
            entity.setUserId(userId);
            entity.setSessionId(req.getSessionId());
            visitorLogMapper.insert(entity);
        } catch (Exception e) {
            log.warn("visitor log record failed: {}", e.getMessage());
        }
    }

    @Override
    public IPage<VisitorLogRespDTO> page(VisitorLogPageReqDTO req) {
        long sz = Math.min(req.getSize() == null ? 10L : req.getSize(), PAGE_SIZE_LIMIT);
        long cur = req.getCurrent() == null ? 1L : req.getCurrent();
        Page<VisitorLogDO> page = new Page<>(cur, sz);

        LambdaQueryWrapper<VisitorLogDO> qw = new LambdaQueryWrapper<VisitorLogDO>()
                .eq(StrUtil.isNotBlank(req.getIp()), VisitorLogDO::getIp, req.getIp())
                .like(StrUtil.isNotBlank(req.getPath()), VisitorLogDO::getPath, req.getPath())
                .eq(req.getArticleId() != null, VisitorLogDO::getArticleId, req.getArticleId())
                .ge(req.getStartDate() != null, VisitorLogDO::getCreateTime, req.getStartDate())
                .le(req.getEndDate() != null, VisitorLogDO::getCreateTime, req.getEndDate())
                .orderByDesc(VisitorLogDO::getCreateTime);

        IPage<VisitorLogDO> result = visitorLogMapper.selectPage(page, qw);
        return result.convert(d -> {
            VisitorLogRespDTO dto = BeanUtil.copyProperties(d, VisitorLogRespDTO.class);
            dto.setIp(maskIp(d.getIp()));
            return dto;
        });
    }

    @Override
    public int deleteBefore(Date endDate) {
        if (endDate == null) {
            return 0;
        }
        return visitorLogMapper.update(null, new LambdaUpdateWrapper<VisitorLogDO>()
                .set(VisitorLogDO::getDelFlag, 1)
                .le(VisitorLogDO::getCreateTime, endDate));
    }

    private String truncate(String s, int max) {
        if (s == null) {
            return null;
        }
        return s.length() > max ? s.substring(0, max) : s;
    }

    /** IPv4 末段置 *，IPv6 兜底原样返回 */
    private String maskIp(String ip) {
        if (StrUtil.isBlank(ip)) {
            return ip;
        }
        int dot = ip.lastIndexOf('.');
        if (dot > 0 && dot < ip.length() - 1) {
            return ip.substring(0, dot + 1) + "*";
        }
        return ip;
    }
}
