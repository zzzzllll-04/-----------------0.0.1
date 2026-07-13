package com.sqnu.server.auth.service;

import com.sqnu.server.auth.dto.LoginRequest;
import com.sqnu.server.auth.dto.LoginResponse;
import com.sqnu.server.auth.dto.RegisterRequest;
import com.sqnu.server.auth.dto.UserInfoVO;
import com.sqnu.server.common.R;

/**
 * 认证服务接口
 *
 * @author 商丘市智能农田管理系统
 */
public interface AuthService {

    /**
     * 用户登录
     *
     * @param request 登录请求
     * @return 登录结果（含 Token 和用户信息）
     */
    LoginResponse login(LoginRequest request);

    /**
     * 用户注册
     *
     * @param request 注册请求
     */
    void register(RegisterRequest request);

    /**
     * 获取当前登录用户信息
     *
     * @return 用户信息 VO
     */
    UserInfoVO getCurrentUser();
}
