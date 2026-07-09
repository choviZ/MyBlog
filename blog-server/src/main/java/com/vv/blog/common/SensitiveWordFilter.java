package com.vv.blog.common;

import com.github.houbb.sensitive.word.core.SensitiveWordHelper;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

/**
 * 敏感词过滤器：内置词库（houbb/sensitive-word，覆盖涉政/色情/辱骂及拼音/变体）
 * 叠加自定义词表（classpath:sensitive-words.txt，覆盖广告/URL/导流等博客常见 spam）。
 * <p>
 * 两路独立检查，任一命中即拒绝。自定义词表修改后需重启应用生效。
 */
@Slf4j
@Component
public class SensitiveWordFilter {

    private Set<String> customWords = Collections.emptySet();

    @PostConstruct
    public void init() {
        ClassPathResource resource = new ClassPathResource("sensitive-words.txt");
        if (!resource.exists()) {
            log.warn("sensitive-words.txt not found in classpath, custom words disabled");
            return;
        }
        Set<String> loaded = new HashSet<>();
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(resource.getInputStream(), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String trimmed = line.trim();
                if (!trimmed.isEmpty() && !trimmed.startsWith("#")) {
                    loaded.add(trimmed.toLowerCase());
                }
            }
        } catch (Exception e) {
            log.error("load sensitive-words.txt failed: {}", e.getMessage());
            return;
        }
        this.customWords = loaded;
        log.info("loaded {} custom sensitive words (on top of built-in library)", loaded.size());
    }

    /**
     * 检查内容是否包含敏感词：内置词库 OR 自定义词表，任一命中即返回 true。
     *
     * @param content 待检查文本
     * @return true 表示命中敏感词，应拒绝
     */
    public boolean contains(String content) {
        if (content == null || content.isEmpty()) {
            return false;
        }
        // 内置词库（含拼音/变体识别）
        if (SensitiveWordHelper.contains(content)) {
            return true;
        }
        // 自定义词表（广告/URL/导流类，简单 contains 即可）
        if (customWords.isEmpty()) {
            return false;
        }
        String lower = content.toLowerCase();
        for (String w : customWords) {
            if (lower.contains(w)) {
                return true;
            }
        }
        return false;
    }
}
