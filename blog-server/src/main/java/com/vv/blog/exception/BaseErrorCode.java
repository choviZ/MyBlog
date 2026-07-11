package com.vv.blog.exception;

/**
 * 基础错误码定义
 */
public enum BaseErrorCode implements IErrorCode {

    // ========== 一级宏观错误码 客户端错误 ==========
    CLIENT_ERROR("A000001", "用户端错误"),

    // ========== 一级宏观错误码 服务端错误 ==========
    SERVICE_ERROR("B000001", "系统执行出错"),

    // ========== 文章模块 ==========
    ARTICLE_NOT_FOUND("C000001", "文章不存在"),

    // ========== 用户/鉴权模块 ==========
    USER_LOGIN_FAILED("D000001", "用户名或密码错误"),
    USER_NOT_LOGIN("D000002", "未登录"),

    // ========== 分类模块 ==========
    CATEGORY_NOT_FOUND("E000001", "分类不存在"),
    CATEGORY_HAS_CHILDREN("E000002", "该分类下存在子分类，无法删除"),
    CATEGORY_NAME_DUPLICATE("E000003", "同级下已存在同名分类"),

    // ========== 文件模块 ==========
    FILE_EMPTY("F000001", "文件不能为空"),
    FILE_UPLOAD_FAILED("F000002", "文件上传失败"),
    FILE_NOT_FOUND("F000003", "文件不存在"),
    FILE_LIST_FAILED("F000004", "文件列表查询失败"),
    FILE_DELETE_FAILED("F000005", "文件删除失败"),
    FILE_REFERENCED("F000006", "文件被引用，无法删除"),
    FILE_DOWNLOAD_FAILED("F000007", "文件下载失败"),

    // ========== 小计模块 ==========
    NOTE_NOT_FOUND("G000001", "小计不存在"),
    NOTE_TOO_MANY_IMAGES("G000002", "小计图片数量不能超过 9 张"),

    // ========== 评论模块 ==========
    COMMENT_NOT_FOUND("H000001", "评论不存在"),
    RATE_LIMIT_EXCEEDED("H000002", "操作过于频繁，请稍后再试"),
    COMMENT_ARTICLE_MISMATCH("H000003", "评论与文章不匹配"),

    // ========== 弹幕模块 ==========
    DANMAKU_SENSITIVE("I000001", "弹幕包含敏感词"),
    DANMAKU_RATE_LIMIT("I000002", "发送过于频繁，请稍后再试"),
    DANMAKU_NOT_FOUND("I000003", "弹幕不存在"),

    // ========== 站点配置模块 ==========
    SITE_CONFIG_NOT_FOUND("J000001", "站点配置不存在");

    private final String code;

    private final String message;

    BaseErrorCode(String code, String message) {
        this.code = code;
        this.message = message;
    }

    @Override
    public String code() {
        return code;
    }

    @Override
    public String message() {
        return message;
    }
}
