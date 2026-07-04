package com.suitime.kitchen.controller;

import com.suitime.kitchen.common.ApiResponse;
import com.suitime.kitchen.dto.AuthDtos;
import com.suitime.kitchen.entity.User;
import com.suitime.kitchen.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    public ApiResponse<AuthDtos.AuthResp> register(@Valid @RequestBody AuthDtos.RegisterReq req) {
        return ApiResponse.success("注册成功", authService.register(req));
    }

    @PostMapping("/login")
    public ApiResponse<AuthDtos.AuthResp> login(@Valid @RequestBody AuthDtos.LoginReq req) {
        return ApiResponse.success("登录成功", authService.login(req));
    }

    @GetMapping("/me")
    public ApiResponse<User> me(@RequestHeader("Authorization") String token) {
        return ApiResponse.success(authService.currentUser(token));
    }

    @PostMapping("/bind-wechat")
    public ApiResponse<User> bindWechat(@RequestHeader("Authorization") String token,
                                        @Valid @RequestBody AuthDtos.BindWechatReq req) {
        return ApiResponse.success("绑定成功", authService.bindWechat(token, req.getOpenid()));
    }
}
