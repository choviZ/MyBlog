package com.vv.blog.article.util;

import cn.hutool.core.util.StrUtil;

import java.util.regex.Pattern;

/**
 * 从 Markdown 正文提取纯文本摘要。
 */
public final class SummaryExtractor {

    private static final int DEFAULT_MAX_LENGTH = 200;

    private SummaryExtractor() {
    }

    public static String extract(String markdown) {
        return extract(markdown, DEFAULT_MAX_LENGTH);
    }

    public static String extract(String markdown, int maxLength) {
        if (StrUtil.isBlank(markdown)) {
            return "";
        }
        String text = markdown;
        text = Pattern.compile("```[\\s\\S]*?```").matcher(text).replaceAll("");
        text = Pattern.compile("~~~[\\s\\S]*?~~~").matcher(text).replaceAll("");
        text = Pattern.compile("`[^`]*`").matcher(text).replaceAll("");
        text = Pattern.compile("!\\[[^\\]]*\\]\\([^\\)]*\\)").matcher(text).replaceAll("");
        text = Pattern.compile("<[^>]+>").matcher(text).replaceAll("");
        text = Pattern.compile("(?m)^\\s{0,3}#{1,6}\\s*").matcher(text).replaceAll("");
        text = Pattern.compile("(?m)^\\s{0,3}>+\\s*").matcher(text).replaceAll("");
        text = Pattern.compile("(?m)^\\s{0,3}[-*+]\\s+").matcher(text).replaceAll("");
        text = Pattern.compile("(?m)^\\s{0,3}\\d+\\.\\s+").matcher(text).replaceAll("");
        text = Pattern.compile("(?m)^\\s{0,3}\\|.*\\|\\s*$").matcher(text).replaceAll("");
        text = Pattern.compile("---+|\\*\\*\\*+|___+").matcher(text).replaceAll("");
        text = Pattern.compile("\\[([^\\]]*)\\]\\([^\\)]*\\)").matcher(text).replaceAll("$1");
        text = Pattern.compile("[*_=~]{1,3}").matcher(text).replaceAll("");
        text = Pattern.compile("\\s+").matcher(text).replaceAll(" ").trim();

        if (text.isEmpty()) {
            return "";
        }
        if (text.length() <= maxLength) {
            return text;
        }
        return text.substring(0, maxLength) + "…";
    }
}
