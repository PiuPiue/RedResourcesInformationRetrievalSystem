package edu.hrbeu.redresources.config;

import cn.dev33.satoken.stp.StpInterface;
import edu.hrbeu.redresources.entity.SysUser;
import edu.hrbeu.redresources.mapper.SysUserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;

@Component
@RequiredArgsConstructor
public class StpInterfaceImpl implements StpInterface {

    private final SysUserMapper sysUserMapper;

    @Override
    public List<String> getPermissionList(Object loginId, String loginType) {
        return Collections.emptyList();
    }

    @Override
    public List<String> getRoleList(Object loginId, String loginType) {
        if (loginId == null) {
            return Collections.emptyList();
        }
        Long userId = Long.valueOf(loginId.toString());
        SysUser user = sysUserMapper.selectById(userId);
        if (user == null || user.getStatus() == null || user.getStatus() != 1) {
            return Collections.emptyList();
        }
        return List.of(user.getRole());
    }
}
