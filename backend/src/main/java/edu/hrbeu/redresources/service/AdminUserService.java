package edu.hrbeu.redresources.service;

import cn.dev33.satoken.secure.BCrypt;
import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import edu.hrbeu.redresources.common.api.PageResult;
import edu.hrbeu.redresources.common.api.ResultCode;
import edu.hrbeu.redresources.common.enums.ActionType;
import edu.hrbeu.redresources.common.enums.UserRole;
import edu.hrbeu.redresources.common.exception.BusinessException;
import edu.hrbeu.redresources.dto.admin.UserCreateRequest;
import edu.hrbeu.redresources.dto.admin.UserUpdateRequest;
import edu.hrbeu.redresources.entity.SysUser;
import edu.hrbeu.redresources.mapper.SysUserMapper;
import edu.hrbeu.redresources.vo.auth.UserVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AdminUserService {

    private final SysUserMapper sysUserMapper;
    private final AuditLogService auditLogService;

    public PageResult<UserVO> page(String keyword, String role, Integer status, long page, long size) {
        long safePage = Math.max(1, page);
        long safeSize = Math.min(100, Math.max(1, size));

        LambdaQueryWrapper<SysUser> qw = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            String kw = keyword.trim();
            qw.and(w -> w.like(SysUser::getName, kw).or().like(SysUser::getNumber, kw));
        }
        if (StringUtils.hasText(role)) {
            qw.eq(SysUser::getRole, role.trim().toUpperCase());
        }
        if (status != null) {
            qw.eq(SysUser::getStatus, status);
        }
        qw.orderByDesc(SysUser::getCreateTime);

        Page<SysUser> pageData = sysUserMapper.selectPage(new Page<>(safePage, safeSize), qw);
        List<UserVO> records = pageData.getRecords().stream().map(UserVO::from).toList();
        return PageResult.from(pageData, records);
    }

    @Transactional(rollbackFor = Exception.class)
    public UserVO create(UserCreateRequest req, String ip) {
        String role = req.getRole().trim().toUpperCase();
        if (!UserRole.isValid(role)) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "非法的角色类型: " + role);
        }
        String number = req.getNumber().trim();
        Long count = sysUserMapper.selectCount(new LambdaQueryWrapper<SysUser>().eq(SysUser::getNumber, number));
        if (count != null && count > 0) {
            throw new BusinessException(ResultCode.CONFLICT, "学工号/账号已存在: " + number);
        }

        SysUser user = new SysUser();
        user.setName(req.getName().trim());
        user.setNumber(number);
        user.setPassword(BCrypt.hashpw(req.getPassword()));
        user.setDept(req.getDept());
        user.setRole(role);
        user.setStatus(1);
        sysUserMapper.insert(user);

        auditLogService.record(StpUtil.getLoginIdAsLong(), ActionType.CREATE, null, null,
                Map.of("target", "USER", "targetUserId", user.getId(), "number", number, "role", role), ip);
        return UserVO.from(user);
    }

    @Transactional(rollbackFor = Exception.class)
    public UserVO update(Long id, UserUpdateRequest req, String ip) {
        SysUser user = requireUser(id);
        String role = req.getRole().trim().toUpperCase();
        if (!UserRole.isValid(role)) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "非法的角色类型: " + role);
        }
        user.setName(req.getName().trim());
        user.setDept(req.getDept());
        user.setRole(role);
        sysUserMapper.updateById(user);

        auditLogService.record(StpUtil.getLoginIdAsLong(), ActionType.UPDATE, null, null,
                Map.of("target", "USER", "targetUserId", id, "role", role), ip);
        return UserVO.from(user);
    }

    @Transactional(rollbackFor = Exception.class)
    public void updateStatus(Long id, Integer status, String ip) {
        if (status == null || (status != 0 && status != 1)) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "用户状态仅支持 0 或 1");
        }
        if (StpUtil.getLoginIdAsLong() == id && status == 0) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "不能禁用当前登录账号");
        }
        SysUser user = requireUser(id);
        user.setStatus(status);
        sysUserMapper.updateById(user);
        if (status == 0) {
            StpUtil.kickout(id);
        }
        auditLogService.record(StpUtil.getLoginIdAsLong(), ActionType.UPDATE, null, null,
                Map.of("target", "USER_STATUS", "targetUserId", id, "status", status), ip);
    }

    @Transactional(rollbackFor = Exception.class)
    public void resetPassword(Long id, String newPassword, String ip) {
        SysUser user = requireUser(id);
        user.setPassword(BCrypt.hashpw(newPassword));
        sysUserMapper.updateById(user);
        StpUtil.kickout(id);

        auditLogService.record(StpUtil.getLoginIdAsLong(), ActionType.UPDATE, null, null,
                Map.of("target", "USER_RESET_PASSWORD", "targetUserId", id), ip);
    }

    private SysUser requireUser(Long id) {
        SysUser user = sysUserMapper.selectById(id);
        if (user == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "用户不存在");
        }
        return user;
    }
}
