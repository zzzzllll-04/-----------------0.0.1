package com.sqnu.server.common;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * 统一API响应结果封装
 * <p>所有Controller返回此对象，前端统一解析</p>
 *
 * @param <T> 响应数据类型
 * @author 商丘市智能农田管理系统
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class R<T> {

    /** 状态码 */
    private int code;

    /** 提示信息 */
    private String message;

    /** 响应数据 */
    private T data;

    /** 时间戳 */
    private String timestamp;

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private R() {
        this.timestamp = LocalDateTime.now().format(FORMATTER);
    }

    private R(int code, String message, T data) {
        this.code = code;
        this.message = message;
        this.data = data;
        this.timestamp = LocalDateTime.now().format(FORMATTER);
    }

    // ==================== 成功响应 ====================

    /**
     * 操作成功（无数据返回）
     */
    public static <T> R<T> ok() {
        return new R<>(200, "操作成功", null);
    }

    /**
     * 操作成功（自定义消息，无数据返回）
     */
    public static <T> R<T> okMsg(String message) {
        return new R<>(200, message, null);
    }

    /**
     * 操作成功（携带数据）
     *
     * @param data 响应数据
     */
    public static <T> R<T> ok(T data) {
        return new R<>(200, "操作成功", data);
    }

    /**
     * 操作成功（自定义提示信息）
     *
     * @param message 提示信息
     * @param data    响应数据
     */
    public static <T> R<T> ok(String message, T data) {
        return new R<>(200, message, data);
    }

    // ==================== 失败响应 ====================

    /**
     * 操作失败
     *
     * @param message 错误提示
     */
    public static <T> R<T> error(String message) {
        return new R<>(500, message, null);
    }

    /**
     * 操作失败（自定义错误码）
     *
     * @param code    错误码
     * @param message 错误提示
     */
    public static <T> R<T> error(int code, String message) {
        return new R<>(code, message, null);
    }

    /**
     * 参数校验失败
     *
     * @param message 校验错误信息
     */
    public static <T> R<T> badRequest(String message) {
        return new R<>(400, message, null);
    }

    /**
     * 未认证
     *
     * @param message 提示信息
     */
    public static <T> R<T> unauthorized(String message) {
        return new R<>(401, message, null);
    }

    /**
     * 无权限
     *
     * @param message 提示信息
     */
    public static <T> R<T> forbidden(String message) {
        return new R<>(403, message, null);
    }

    // ==================== Getter/Setter ====================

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

    public String getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(String timestamp) {
        this.timestamp = timestamp;
    }
}
