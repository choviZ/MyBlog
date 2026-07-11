package com.vv.blog.seo.controller;

import com.vv.blog.seo.service.SitemapService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * SEO 相关端点。sitemap.xml 不走 /api 前缀，方便搜索引擎直接抓取根路径；
 * 但生产 nginx 需把 /sitemap.xml 路由到后端（/api/* 默认已代理）。
 */
@RestController
@RequiredArgsConstructor
public class SeoController {

    private final SitemapService sitemapService;

    /** 站点地图，同时在 /sitemap.xml 和 /api/sitemap.xml 暴露 */
    @GetMapping(value = {"/sitemap.xml", "/api/sitemap.xml"}, produces = MediaType.APPLICATION_XML_VALUE)
    public String sitemap() {
        return sitemapService.buildSitemap();
    }
}
