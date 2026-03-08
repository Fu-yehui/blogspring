package com.roger.blogspring.constant;

public enum ErrorCode {
//    NOT_USERNAME(-1, "用户名不存在"),


    // 通用错误 (1xxx)
    SUCCESS(200, "操作成功"),
    BAD_REQUEST(400, "请求参数错误"),
    UNAUTHORIZED(401, "未授权"),
    FORBIDDEN(403, "禁止访问"),
    NOT_FOUND(404, "资源不存在"),
    INTERNAL_ERROR(500, "服务器内部错误"),
    RATE_LIMIT(429, "请求过于频繁，请稍后再试"),
    TOKEN_EXPIRED(401, "Token 已过期"),


    // 业务错误 (2xxx - 用户相关)
    USER_EXISTS(2001, "用户已存在"),
    USER_NOT_FOUND(2002, "用户不存在"),
    PASSWORD_ERROR(2003, "密码错误"),
    EMAIL_EXISTS(2004, "邮箱已存在"),
    EMAIL_NOT_FOUND(2005, "邮箱不存在"),
    IDENTIFIER_NOT_FOUND(2006, "用户名或邮箱不存在"),
    CODE_ERROR(2007, "验证码错误"),
    PASSWORD_NOT_ALLOW_SAME(2008, "新密码不能与原密码相同"),
    USERNAME_EXISTS(2009, "用户名已存在"),

    // 业务错误 (3xxx - 文章相关)
    ARTICLE_NOT_FOUND(3001, "文章不存在"),
    CATEGORY_EXISTS(3002, "分类已存在"),
    REPEAT_LIKE(3003, "不能重复点赞"),
    NOT_CANCEL_LIKE(3004, "无法取消点赞"),

    // 验证错误 (4xxx)
    VALIDATION_ERROR(4000, "参数验证失败");
    private int code;
    private String msg;

    ErrorCode(int code, String msg) {
        this.code = code;
        this.msg = msg;
    }

    public int getCode() {
        return code;
    }

    public String getMsg() {
        return msg;
    }
}
