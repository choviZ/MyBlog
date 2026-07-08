package com.vv.blog.common;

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
 * 敏感词过滤器：启动时从 classpath:sensitive-words.txt 加载词表（一行一个词）。
 * 词表文件不存在或为空时，过滤器不生效（contains 永远返回 false）。
 * 词表修改后需重启应用生效。
 */
@Slf4j
@Component
public class SensitiveWordFilter {

    private Set<String> words = Collections.emptySet();

    @PostConstruct
    public void init() {
        ClassPathResource resource = new ClassPathResource("sensitive-words.txt");
        if (!resource.exists()) {
            log.warn("sensitive-words.txt not found in classpath, sensitive filter disabled");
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
        this.words = loaded;
        log.info("loaded {} sensitive words", loaded.size());
    }

    /**
     * 检查内容是否包含任一敏感词（大小写不敏感）。
     *
     * @param content 待检查文本
     * @return true 表示命中敏感词，应拒绝
     */
    public boolean contains(String content) {
        if (content == null || content.isEmpty() || words.isEmpty()) {
            return false;
        }
        String lower = content.toLowerCase();
        for (String w : words) {
            if (lower.contains(w)) {
                return true;
            }
        }
        return false;
    }
}
