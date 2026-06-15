package com.vv.blog.user.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import com.vv.blog.result.Result;
import com.vv.blog.result.Results;
import com.vv.blog.user.dto.req.LoginReqDTO;
import com.vv.blog.user.dto.resp.CurrentUserRespDTO;
import com.vv.blog.user.dto.resp.LoginRespDTO;
import com.vv.blog.user.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    /** 登录 */
    @PostMapping("/login")
    public Result<LoginRespDTO> login(@Valid @RequestBody LoginReqDTO req) {
        return Results.success(authService.login(req));
    }

    /** 当前登录用户 */
    @SaCheckLogin
    @GetMapping("/me")
    public Result<CurrentUserRespDTO> me() {
        return Results.success(authService.current());
    }

    /** 登出 */
    @SaCheckLogin
    @PostMapping("/logout")
    public Result<Void> logout() {
        authService.logout();
        return Results.success();
    }
}
