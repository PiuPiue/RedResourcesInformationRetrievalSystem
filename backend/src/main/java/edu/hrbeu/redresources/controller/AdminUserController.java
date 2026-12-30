package edu.hrbeu.redresources.controller;

import edu.hrbeu.redresources.common.api.PageResult;
import edu.hrbeu.redresources.common.api.Result;
import edu.hrbeu.redresources.common.util.IpUtil;
import edu.hrbeu.redresources.dto.admin.ResetPasswordRequest;
import edu.hrbeu.redresources.dto.admin.StatusUpdateRequest;
import edu.hrbeu.redresources.dto.admin.UserCreateRequest;
import edu.hrbeu.redresources.dto.admin.UserUpdateRequest;
import edu.hrbeu.redresources.service.AdminUserService;
import edu.hrbeu.redresources.vo.auth.UserVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "后台-用户管理")
@RestController
@RequestMapping("/api/v1/admin/users")
@RequiredArgsConstructor
public class AdminUserController {

    private final AdminUserService adminUserService;

    @Operation(summary = "分页查询用户列表")
    @GetMapping
    public Result<PageResult<UserVO>> page(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String role,
            @RequestParam(required = false) Integer status,
            @RequestParam(defaultValue = "1") long page,
            @RequestParam(defaultValue = "20") long size) {
        return Result.ok(adminUserService.page(keyword, role, status, page, size));
    }

    @Operation(summary = "新增用户/管理员")
    @PostMapping("/create")
    public Result<UserVO> create(@Valid @RequestBody UserCreateRequest req, HttpServletRequest request) {
        return Result.ok(adminUserService.create(req, IpUtil.getClientIp(request)));
    }

    @Operation(summary = "修改用户姓名与角色")
    @PostMapping("/{id}/update")
    public Result<UserVO> update(@PathVariable Long id,
                                 @Valid @RequestBody UserUpdateRequest req,
                                 HttpServletRequest request) {
        return Result.ok(adminUserService.update(id, req, IpUtil.getClientIp(request)));
    }

    @Operation(summary = "启用/禁用用户")
    @PostMapping("/{id}/status")
    public Result<Void> updateStatus(@PathVariable Long id,
                                     @Valid @RequestBody StatusUpdateRequest req,
                                     HttpServletRequest request) {
        adminUserService.updateStatus(id, req.getStatus(), IpUtil.getClientIp(request));
        return Result.ok();
    }

    @Operation(summary = "重置用户密码")
    @PostMapping("/{id}/reset-password")
    public Result<Void> resetPassword(@PathVariable Long id,
                                      @Valid @RequestBody ResetPasswordRequest req,
                                      HttpServletRequest request) {
        adminUserService.resetPassword(id, req.getNewPassword(), IpUtil.getClientIp(request));
        return Result.ok();
    }
}
