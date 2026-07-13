package com.sqnu.server.auth.controller;

import com.sqnu.server.auth.dto.LoginRequest;
import com.sqnu.server.auth.dto.LoginResponse;
import com.sqnu.server.auth.dto.RegisterRequest;
import com.sqnu.server.auth.dto.UserInfoVO;
import com.sqnu.server.auth.service.AuthService;
import com.sqnu.server.common.R;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

/**
 * 认证控制器
 * <p>提供登录、注册、获取当前用户信息等接口</p>
 *
 * @author 商丘市智能农田管理系统
 */
@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    /**
     * 用户登录
     */
    @PostMapping("/login")
    public R<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        LoginResponse response = authService.login(request);
        return R.ok("登录成功", response);
    }

    /**
     * 用户注册
     */
    @PostMapping("/register")
    public R<Void> register(@Valid @RequestBody RegisterRequest request) {
        authService.register(request);
        return R.ok();
    }

    /**
     * 获取当前登录用户信息
     */
    @GetMapping("/current")
    public R<UserInfoVO> current() {
        UserInfoVO userInfo = authService.getCurrentUser();
        return R.ok(userInfo);
    }
}
