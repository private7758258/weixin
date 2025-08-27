package com.secmon.secmonnotice.common;

public class Result<T> {
    private int code;      // 状态码
    private String message; // 提示信息
    private T data;        // 返回数据
    private boolean success; // 是否成功

    // 构造方法
    public Result() {}

    public Result(int code, String message, boolean success) {
        this.code = code;
        this.message = message;
        this.success = success;
    }

    public Result(int code, String message, T data, boolean success) {
        this.code = code;
        this.message = message;
        this.data = data;
        this.success = success;
    }

    // 快捷静态方法
    public static <T> Result<T> success(T data) {
        return new Result<>(200, "成功", data, true);
    }

    public static <T> Result<T> error(int code, String message) {
        return new Result<>(code, message, false);
    }

    public int getCode() {
        return code;
    }

    public void setCode(int code) {
        this.code = code;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public T getData() {
        return data;
    }

    public void setData(T data) {
        this.data = data;
    }

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }
}
