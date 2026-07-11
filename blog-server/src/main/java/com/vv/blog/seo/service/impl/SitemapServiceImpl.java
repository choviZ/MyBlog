package com.vv.blog.seo.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.vv.blog.article.dao.entity.ArticleDO;
import com.vv.blog.article.dao.mapper.ArticleMapper;
import com.vv.blog.article.enums.ArticleStatusEnum;
import com.vv.blog.seo.service.SitemapService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SitemapServiceImpl implements SitemapService {

    private final ArticleMapper articleMapper;

    @Value("${site.url}")
    private String siteUrl;

    @Override
    public String buildSitemap() {
        // 只收录已发布文章（草稿不进 sitemap）
        LambdaQueryWrapper<ArticleDO> qw = new LambdaQueryWrapper<ArticleDO>()
                .eq(ArticleDO::getStatus, ArticleStatusEnum.PUBLISHED)
                .select(ArticleDO::getId, ArticleDO::getUpdateTime)
                .orderByDesc(ArticleDO::getUpdateTime);
        List<ArticleDO> articles = articleMapper.selectList(qw);

        StringBuilder sb = new StringBuilder(1024);
        sb.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
        sb.append("<urlset xmlns=\"http://www.sitemaps.org/schemas/sitemap/0.9\">\n");
        // 静态页面
        appendUrl(sb, siteUrl + "/", null, "daily", "1.0");
        appendUrl(sb, siteUrl + "/article", null, "weekly", "0.8");
        appendUrl(sb, siteUrl + "/notes", null, "weekly", "0.6");
        // 每篇已发布文章（有独立路由）
        SimpleDateFormat fmt = new SimpleDateFormat("yyyy-MM-dd");
        for (ArticleDO a : articles) {
            appendUrl(sb, siteUrl + "/article/" + a.getId(), fmt(a.getUpdateTime(), fmt), null, "0.7");
        }
        sb.append("</urlset>");
        return sb.toString();
    }

    private void appendUrl(StringBuilder sb, String loc, String lastmod, String changefreq, String priority) {
        sb.append("  <url>\n");
        sb.append("    <loc>").append(escapeXml(loc)).append("</loc>\n");
        if (lastmod != null) {
            sb.append("    <lastmod>").append(lastmod).append("</lastmod>\n");
        }
        if (changefreq != null) {
            sb.append("    <changefreq>").append(changefreq).append("</changefreq>\n");
        }
        if (priority != null) {
            sb.append("    <priority>").append(priority).append("</priority>\n");
        }
        sb.append("  </url>\n");
    }

    private String fmt(Date date, SimpleDateFormat fmt) {
        return date == null ? null : fmt.format(date);
    }

    private String escapeXml(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}
