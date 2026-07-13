package com.sqnu.server.auth.dto;

/**
 * 登录响应 DTO
 *
 * @author 商丘市智能农田管理系统
 */
public class LoginResponse {

    /** JWT Token */
    private String token;

    /** 用户信息 */
    private UserInfoVO userInfo;

    public LoginResponse() {}

    public LoginResponse(String token, UserInfoVO userInfo) {
        this.token = token;
        this.userInfo = userInfo;
    }

    // ==================== Getter/Setter ====================

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public UserInfoVO getUserInfo() {
        return userInfo;
    }

    public void setUserInfo(UserInfoVO userInfo) {
        this.userInfo = userInfo;
    }
}
