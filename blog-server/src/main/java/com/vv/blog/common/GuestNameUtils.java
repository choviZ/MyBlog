package com.vv.blog.common;

import cn.hutool.core.util.StrUtil;

/**
 * 访客昵称生成器：基于 IP 哈希生成稳定的 "访客_xxxx" 形式昵称。
 * 同一 IP 多次访问得到相同昵称，便于访客之间识别。
 */
public final class GuestNameUtils {

    private static final String DEFAULT_NAME = "访客";

    private GuestNameUtils() {
    }

    /**
     * 根据 IP 生成访客昵称；IP 为空时返回 "访客"。
     */
    public static String generate(String ip) {
        if (StrUtil.isBlank(ip)) {
            return DEFAULT_NAME;
        }
        int hash = ip.hashCode() & 0xFFFF;
        return DEFAULT_NAME + "_" + String.format("%04x", hash);
    }
}
