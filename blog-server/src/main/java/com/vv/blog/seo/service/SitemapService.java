package com.vv.blog.seo.service;

/**
 * SEO 相关服务：生成 sitemap.xml，供搜索引擎抓取站点结构。
 */
public interface SitemapService {

    /**
     * 构建站点地图 XML，包含首页、文章列表、小记列表及每篇已发布文章。
     * URL 拼接自配置项 site.url，lastmod 取文章 updateTime。
     *
     * @return 符合 sitemaps.org 0.9 协议的 XML 字符串
     */
    String buildSitemap();
}
