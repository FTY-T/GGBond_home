package com.fty.common;

/**
 * 业务异常：可预期的错误（账号已存在、密码错误、版本冲突…）。
 * 由 GlobalExceptionHandler 统一转成 Result。
 */
public class BizException extends RuntimeException {

    private final int code;

    public BizException(String msg) {
        this(400, msg);
    }

    public BizException(int code, String msg) {
        super(msg);
        this.code = code;
    }

    public int getCode() {
        return code;
    }
}
