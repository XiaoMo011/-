package com.recommend.common;

import lombok.Data;

/**
 * 统一返回格式
 *
 * 通俗理解：无论后端返回什么数据，都用这个壳包起来，
 * 这样前端就能统一处理了，不用猜每个接口返回什么格式。
 *
 * 使用示例：
 *   Result.ok(data)           → {"code":200, "message":"success", "data":{...}}
 *   Result.error("参数错误")   → {"code":500, "message":"参数错误", "data":null}
 */
@Data
public class Result<T> {
    private int code;
    private String message;
    private T data;

    public Result() {}

    public Result(int code, String message, T data) {
        this.code = code;
        this.message = message;
        this.data = data;
    }

    /** 成功返回（带数据） */
    public static <T> Result<T> ok(T data) {
        return new Result<>(200, "success", data);
    }

    /** 成功返回（无数据） */
    public static <T> Result<T> ok() {
        return new Result<>(200, "success", null);
    }

    /** 失败返回 */
    public static <T> Result<T> error(String message) {
        return new Result<>(500, message, null);
    }

    /** 失败返回（自定义状态码） */
    public static <T> Result<T> error(int code, String message) {
        return new Result<>(code, message, null);
    }
}
