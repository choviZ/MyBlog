package com.vv.blog.siteconfig.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.vv.blog.exception.BaseErrorCode;
import com.vv.blog.exception.ServiceException;
import com.vv.blog.siteconfig.dao.entity.SiteConfigDO;
import com.vv.blog.siteconfig.dao.mapper.SiteConfigMapper;
import com.vv.blog.siteconfig.dto.req.SiteConfigUpdateReqDTO;
import com.vv.blog.siteconfig.dto.resp.SiteConfigRespDTO;
import com.vv.blog.siteconfig.service.SiteConfigService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class SiteConfigServiceImpl implements SiteConfigService {

    private static final Long SINGLE_ROW_ID = 1L;

    private final SiteConfigMapper siteConfigMapper;

    @Override
    public SiteConfigRespDTO get() {
        SiteConfigDO entity = siteConfigMapper.selectById(SINGLE_ROW_ID);
        if (entity == null) {
            throw new ServiceException(BaseErrorCode.SITE_CONFIG_NOT_FOUND);
        }
        return BeanUtil.copyProperties(entity, SiteConfigRespDTO.class);
    }

    @Override
    public void update(SiteConfigUpdateReqDTO req) {
        SiteConfigDO entity = siteConfigMapper.selectById(SINGLE_ROW_ID);
        if (entity == null) {
            throw new ServiceException(BaseErrorCode.SITE_CONFIG_NOT_FOUND);
        }
        BeanUtil.copyProperties(req, entity);
        entity.setId(SINGLE_ROW_ID);
        siteConfigMapper.updateById(entity);
    }
}
