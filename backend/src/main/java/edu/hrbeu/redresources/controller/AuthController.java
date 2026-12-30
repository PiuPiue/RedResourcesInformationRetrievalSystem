package edu.hrbeu.redresources.controller;

import edu.hrbeu.redresources.common.api.Result;
import edu.hrbeu.redresources.common.util.IpUtil;
import edu.hrbeu.redresources.dto.auth.ChangePasswordRequest;
import edu.hrbeu.redresources.dto.auth.LoginRequest;
import edu.hrbeu.redresources.dto.auth.SsoExchangeRequest;
import edu.hrbeu.redresources.service.AuthService;
import edu.hrbeu.redresources.vo.auth.LoginVO;
import edu.hrbeu.redresources.vo.auth.UserVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "认证与用户")
@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @Operation(summary = "账号密码登录")
    @PostMapping("/login")
    public Result<LoginVO> login(@Valid @RequestBody LoginRequest request, HttpServletRequest httpRequest) {
        return Result.ok(authService.login(request, IpUtil.getClientIp(httpRequest)));
    }

    @Operation(summary = "学校统一身份认证（SSO）换票登录")
    @PostMapping("/sso/exchange")
    public Result<LoginVO> ssoExchange(@Valid @RequestBody SsoExchangeRequest request, HttpServletRequest httpRequest) {
        return Result.ok(authService.ssoExchange(request, IpUtil.getClientIp(httpRequest)));
    }

    @Operation(summary = "获取当前登录用户信息")
    @GetMapping("/me")
    public Result<UserVO> me() {
        return Result.ok(authService.currentUser());
    }

    @Operation(summary = "修改当前用户密码")
    @PostMapping("/change-password")
    public Result<Void> changePassword(@Valid @RequestBody ChangePasswordRequest request) {
        authService.changePassword(request);
        return Result.ok();
    }

    @Operation(summary = "退出登录")
    @PostMapping("/logout")
    public Result<Void> logout() {
        authService.logout();
        return Result.ok();
    }
}
