package com.fty.dto;

import lombok.Data;

/**
 * 统一返回结构：{ code, msg, data }
 * code = 200 成功；400 参数错；401 未登录；403 无权限；409 版本冲突；500 服务异常
 */
@Data
public class Result<T> {

    private Integer code;
    private String msg;
    private T data;

    public static <T> Result<T> success(T data) {
        Result<T> res = new Result<>();
        res.setCode(200);
        res.setMsg("操作成功");
        res.setData(data);
        return res;
    }

    public static <T> Result<T> success(String msg, T data) {
        Result<T> res = new Result<>();
        res.setCode(200);
        res.setMsg(msg);
        res.setData(data);
        return res;
    }

    public static <T> Result<T> fail(String msg) {
        return error(500, msg);
    }

    public static <T> Result<T> error(int code, String msg) {
        Result<T> res = new Result<>();
        res.setCode(code);
        res.setMsg(msg);
        return res;
    }
}
