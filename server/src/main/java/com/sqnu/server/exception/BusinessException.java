package com.sqnu.server.exception;

/**
 * 业务异常基类
 * <p>所有业务异常继承此类，由 GlobalExceptionHandler 统一处理</p>
 *
 * @author 商丘市智能农田管理系统
 */
public class BusinessException extends RuntimeException {

    /** 错误码 */
    private final int code;

    public BusinessException(String message) {
        super(message);
        this.code = 500;
    }

    public BusinessException(int code, String message) {
        super(message);
        this.code = code;
    }

    public int getCode() {
        return code;
    }

    // ==================== 内置子类 ====================

    /**
     * 未认证异常 (401)
     */
    public static class UnauthorizedException extends BusinessException {
        public UnauthorizedException(String message) {
            super(401, message);
        }
    }

    /**
     * 无权限异常 (403)
     */
    public static class ForbiddenException extends BusinessException {
        public ForbiddenException(String message) {
            super(403, message);
        }
    }

    /**
     * 资源不存在异常 (404)
     */
    public static class ResourceNotFoundException extends BusinessException {
        public ResourceNotFoundException(String message) {
            super(404, message);
        }
    }

    /**
     * 请求参数错误异常 (400)
     */
    public static class BadRequestException extends BusinessException {
        public BadRequestException(String message) {
            super(400, message);
        }
    }
}
