package com.easygame.chatroom.authservice.enums;

public enum ResultCode implements BaseEnum {
    SUCCESS(0, "操作成功"),
    FAIL(400, "操作失败"),
    UNAUTHORIZED(401, "请求未授权或登录凭证已过期"),
    FORBIDDEN(403, "访问被拒绝，请联系管理员"),
    NOT_FOUND(404, "页面未找到"),
    METHOD_NOT_ALLOWED(405, "不支持当前请求方式"),
    INTERNAL_SERVER_ERROR(500, "服务器繁忙，请稍后再试！"),
    BAD_GATEWAY(502, "服务不可用，请稍后再试!"),
    NEW_DEVICE(10005, "新的登录设备"),
    FUND_CODE_INVALID(10008, "请输入谷歌安全码"),
    CAPTCHA_INVALID(10010, "验证码不正确"),
    NO_SAFE_CODE(10011, "安全码未设置"),
    ILLEGAL_REQUEST(10012, "非法请求"),
    ILLEGAL_PARAMETER(10013, "非法参数"),
    INVALID_PARAMETER(10014, "无效的参数"),
    INVALID_ACCOUNT(10015, "账号或密码错误!"),
    DISABLED_ACCOUNT(10016, "账号已禁用!"),
    ILLEGAL_TOKEN(10017, "非法令牌"),
    BLACKLIST_TOKEN(10018, "黑名单清单！"),
    REGISTER_USER_EXIST(10019, "注册使用者已存在！"),
    ;

    private final int code;
    private final String msg;

    private ResultCode(int code, String msg) {
        this.code = code;
        this.msg = msg;
    }

    public int code() {
        return this.code;
    }

    public String msg() {
        return this.msg;
    }

    public boolean match(int code) {
        return this.code == code;
    }

    @Override
    public int getCode() {
        return code;
    }

    @Override
    public String getMsg() {
        return msg;
    }
}
