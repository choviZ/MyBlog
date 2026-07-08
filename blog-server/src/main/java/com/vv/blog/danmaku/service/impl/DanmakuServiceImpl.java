package com.vv.blog.danmaku.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.vv.blog.common.GuestNameUtils;
import com.vv.blog.common.RateLimiter;
import com.vv.blog.common.SensitiveWordFilter;
import com.vv.blog.danmaku.dao.entity.DanmakuDO;
import com.vv.blog.danmaku.dao.mapper.DanmakuMapper;
import com.vv.blog.danmaku.dto.req.DanmakuCreateReqDTO;
import com.vv.blog.danmaku.dto.req.DanmakuPageReqDTO;
import com.vv.blog.danmaku.dto.resp.DanmakuRespDTO;
import com.vv.blog.danmaku.service.DanmakuService;
import com.vv.blog.exception.BaseErrorCode;
import com.vv.blog.exception.ServiceException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DanmakuServiceImpl implements DanmakuService {

    private static final long PAGE_SIZE_LIMIT = 50L;

    private static final int LIST_LIMIT_DEFAULT = 50;

    private static final int LIST_LIMIT_MAX = 100;

    private static final int RATE_LIMIT_MAX = 3;

    private static final long RATE_LIMIT_WINDOW_MS = 60_000L;

    private final DanmakuMapper danmakuMapper;

    private final RateLimiter rateLimiter;

    private final SensitiveWordFilter sensitiveWordFilter;

    @Override
    public Long create(DanmakuCreateReqDTO req, String ip, Long userId) {
        if (!rateLimiter.tryAcquire(ip, RATE_LIMIT_MAX, RATE_LIMIT_WINDOW_MS)) {
            throw new ServiceException(BaseErrorCode.DANMAKU_RATE_LIMIT);
        }
        if (sensitiveWordFilter.contains(req.getContent())) {
            throw new ServiceException(BaseErrorCode.DANMAKU_SENSITIVE);
        }

        DanmakuDO entity = new DanmakuDO();
        entity.setContent(req.getContent());
        entity.setAuthorIp(ip);
        if (userId != null) {
            entity.setUserId(userId);
            entity.setAuthorName("博主");
        } else {
            entity.setAuthorName(GuestNameUtils.generate(ip));
        }
        danmakuMapper.insert(entity);
        return entity.getId();
    }

    @Override
    public List<DanmakuRespDTO> listLatest(Integer limit) {
        int n = limit == null ? LIST_LIMIT_DEFAULT : Math.min(Math.max(limit, 1), LIST_LIMIT_MAX);
        Page<DanmakuDO> page = new Page<>(1, n);
        LambdaQueryWrapper<DanmakuDO> qw = new LambdaQueryWrapper<DanmakuDO>()
                .orderByDesc(DanmakuDO::getCreateTime);
        IPage<DanmakuDO> result = danmakuMapper.selectPage(page, qw);
        if (result.getRecords().isEmpty()) {
            return Collections.emptyList();
        }
        return result.getRecords().stream()
                .map(d -> {
                    DanmakuRespDTO dto = BeanUtil.copyProperties(d, DanmakuRespDTO.class);
                    dto.setAuthorIp(null);
                    return dto;
                })
                .collect(Collectors.toList());
    }

    @Override
    public IPage<DanmakuRespDTO> page(DanmakuPageReqDTO req) {
        long sz = Math.min(req.getSize() == null ? 10L : req.getSize(), PAGE_SIZE_LIMIT);
        long cur = req.getCurrent() == null ? 1L : req.getCurrent();
        Page<DanmakuDO> page = new Page<>(cur, sz);

        LambdaQueryWrapper<DanmakuDO> qw = new LambdaQueryWrapper<DanmakuDO>()
                .like(StrUtil.isNotBlank(req.getKeyword()), DanmakuDO::getContent, req.getKeyword())
                .ge(req.getStartDate() != null, DanmakuDO::getCreateTime, req.getStartDate())
                .le(req.getEndDate() != null, DanmakuDO::getCreateTime, req.getEndDate())
                .orderByDesc(DanmakuDO::getCreateTime);

        IPage<DanmakuDO> result = danmakuMapper.selectPage(page, qw);
        return result.convert(d -> BeanUtil.copyProperties(d, DanmakuRespDTO.class));
    }

    @Override
    public void delete(Long id) {
        DanmakuDO exists = danmakuMapper.selectById(id);
        if (exists == null) {
            throw new ServiceException(BaseErrorCode.DANMAKU_NOT_FOUND);
        }
        danmakuMapper.deleteById(id);
    }
}
