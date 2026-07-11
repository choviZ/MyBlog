package com.vv.blog.siteconfig.service;

import com.vv.blog.siteconfig.dto.req.SiteConfigUpdateReqDTO;
import com.vv.blog.siteconfig.dto.resp.SiteConfigRespDTO;

public interface SiteConfigService {

    /**
     * 读取站点配置(公开接口,首页与管理后台共用)。
     *
     * @return 站点配置 DTO
     */
    SiteConfigRespDTO get();

    /**
     * 更新站点配置(单行表固定 id=1,管理端调用)。
     *
     * @param req 站点名 / 标语更新请求
     */
    void update(SiteConfigUpdateReqDTO req);
}
