package com.sqnu.server.system.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * 操作审计日志实体
 * <p>映射 sys_audit_log 表</p>
 *
 * @author 商丘市智能农田管理系统
 */
@Entity
@Table(name = "sys_audit_log")
public class SysAuditLog {

    /** 主键 ID */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 操作人 ID */
    @Column(name = "user_id")
    private Long userId;

    /** 操作人用户名 */
    @Column(name = "username", length = 50)
    private String username;

    /** 操作类型: CREATE/UPDATE/DELETE/LOGIN/LOGOUT/EXPORT */
    @Column(name = "operation", nullable = false, length = 20)
    private String operation;

    /** 操作模块 */
    @Column(name = "module", length = 50)
    private String module;

    /** 操作对象类型 */
    @Column(name = "target_type", length = 50)
    private String targetType;

    /** 操作对象 ID */
    @Column(name = "target_id")
    private Long targetId;

    /** 请求 URL */
    @Column(name = "request_url", length = 500)
    private String requestUrl;

    /** 请求方法: GET/POST/PUT/DELETE */
    @Column(name = "request_method", length = 10)
    private String requestMethod;

    /** 请求参数 (JSON) */
    @Lob
    @Column(name = "request_params")
    private String requestParams;

    /** 响应状态码 */
    @Column(name = "response_status")
    private Integer responseStatus;

    /** 客户端 IP */
    @Column(name = "ip_address", length = 50)
    private String ipAddress;

    /** 执行耗时(毫秒) */
    @Column(name = "duration_ms")
    private Integer durationMs;

    /** 错误信息 */
    @Lob
    @Column(name = "error_msg")
    private String errorMsg;

    /** 创建时间 */
    @Column(name = "create_time")
    private LocalDateTime createTime;

    // ==================== Getter/Setter ====================

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getOperation() {
        return operation;
    }

    public void setOperation(String operation) {
        this.operation = operation;
    }

    public String getModule() {
        return module;
    }

    public void setModule(String module) {
        this.module = module;
    }

    public String getTargetType() {
        return targetType;
    }

    public void setTargetType(String targetType) {
        this.targetType = targetType;
    }

    public Long getTargetId() {
        return targetId;
    }

    public void setTargetId(Long targetId) {
        this.targetId = targetId;
    }

    public String getRequestUrl() {
        return requestUrl;
    }

    public void setRequestUrl(String requestUrl) {
        this.requestUrl = requestUrl;
    }

    public String getRequestMethod() {
        return requestMethod;
    }

    public void setRequestMethod(String requestMethod) {
        this.requestMethod = requestMethod;
    }

    public String getRequestParams() {
        return requestParams;
    }

    public void setRequestParams(String requestParams) {
        this.requestParams = requestParams;
    }

    public Integer getResponseStatus() {
        return responseStatus;
    }

    public void setResponseStatus(Integer responseStatus) {
        this.responseStatus = responseStatus;
    }

    public String getIpAddress() {
        return ipAddress;
    }

    public void setIpAddress(String ipAddress) {
        this.ipAddress = ipAddress;
    }

    public Integer getDurationMs() {
        return durationMs;
    }

    public void setDurationMs(Integer durationMs) {
        this.durationMs = durationMs;
    }

    public String getErrorMsg() {
        return errorMsg;
    }

    public void setErrorMsg(String errorMsg) {
        this.errorMsg = errorMsg;
    }

    public LocalDateTime getCreateTime() {
        return createTime;
    }

    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }
}
