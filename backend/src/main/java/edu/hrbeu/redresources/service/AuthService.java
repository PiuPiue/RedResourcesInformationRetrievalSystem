package edu.hrbeu.redresources.service;

import cn.dev33.satoken.secure.BCrypt;
import cn.dev33.satoken.stp.SaTokenInfo;
import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import edu.hrbeu.redresources.common.api.ResultCode;
import edu.hrbeu.redresources.common.enums.ActionType;
import edu.hrbeu.redresources.common.exception.BusinessException;
import edu.hrbeu.redresources.dto.auth.ChangePasswordRequest;
import edu.hrbeu.redresources.dto.auth.LoginRequest;
import edu.hrbeu.redresources.dto.auth.SsoExchangeRequest;
import edu.hrbeu.redresources.entity.SysUser;
import edu.hrbeu.redresources.mapper.SysUserMapper;
import edu.hrbeu.redresources.vo.auth.LoginVO;
import edu.hrbeu.redresources.vo.auth.UserVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.Map;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final SysUserMapper sysUserMapper;
    private final AuditLogService auditLogService;

    public LoginVO login(LoginRequest request, String ip) {
        SysUser user = sysUserMapper.selectOne(
                new LambdaQueryWrapper<SysUser>().eq(SysUser::getNumber, request.getNumber().trim())
        );
        if (user == null || !StringUtils.hasText(user.getPassword())
                || !BCrypt.checkpw(request.getPassword(), user.getPassword())) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "学工号或密码错误");
        }
        if (user.getStatus() == null || user.getStatus() != 1) {
            throw new BusinessException(ResultCode.FORBIDDEN, "账号已被禁用，请联系管理员");
        }

        StpUtil.login(user.getId());
        SaTokenInfo tokenInfo = StpUtil.getTokenInfo();

        auditLogService.record(user.getId(), ActionType.LOGIN, null, null,
                Map.of("method", "PASSWORD", "number", user.getNumber()), ip);

        return new LoginVO(
                tokenInfo.getTokenValue(),
                tokenInfo.getTokenName(),
                tokenInfo.getTokenTimeout(),
                UserVO.from(user)
        );
    }

    public LoginVO ssoExchange(SsoExchangeRequest request, String ip) {
        // 预留学校统一身份认证（CAS / OAuth2）验签换票适配入口，待学校认证中心接口与密钥就绪后接入
        throw new BusinessException(ResultCode.BAD_REQUEST, "学校统一身份认证（SSO）接口尚未配置，请暂用账号密码登录");
    }

    public UserVO currentUser() {
        Long userId = StpUtil.getLoginIdAsLong();
        SysUser user = sysUserMapper.selectById(userId);
        if (user == null) {
            StpUtil.logout();
            throw new BusinessException(ResultCode.UNAUTHORIZED, "用户不存在，请重新登录");
        }
        return UserVO.from(user);
    }

    public void changePassword(ChangePasswordRequest request) {
        Long userId = StpUtil.getLoginIdAsLong();
        SysUser user = sysUserMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "用户不存在");
        }
        if (!StringUtils.hasText(user.getPassword())
                || !BCrypt.checkpw(request.getOldPassword(), user.getPassword())) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "原密码不正确");
        }
        user.setPassword(BCrypt.hashpw(request.getNewPassword()));
        sysUserMapper.updateById(user);
    }

    public void logout() {
        StpUtil.logout();
    }
}
