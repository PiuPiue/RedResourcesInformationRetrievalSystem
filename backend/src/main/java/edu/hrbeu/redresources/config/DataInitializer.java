package edu.hrbeu.redresources.config;

import cn.dev33.satoken.secure.BCrypt;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import edu.hrbeu.redresources.common.enums.UserRole;
import edu.hrbeu.redresources.entity.SysUser;
import edu.hrbeu.redresources.mapper.SysUserMapper;
import edu.hrbeu.redresources.service.MinioStorageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements ApplicationRunner {

    private final SysUserMapper sysUserMapper;
    private final MinioStorageService minioStorageService;

    @Value("${app.init-admin.enabled:true}")
    private boolean initAdminEnabled;

    @Value("${app.init-admin.number:admin}")
    private String initAdminNumber;

    @Value("${app.init-admin.name:系统管理员}")
    private String initAdminName;

    @Value("${app.init-admin.password:Admin@123}")
    private String initAdminPassword;

    @Override
    public void run(ApplicationArguments args) {
        initMinioBucket();
        initDefaultAdmin();
    }

    private void initMinioBucket() {
        try {
            minioStorageService.ensureBucketExists();
        } catch (Exception e) {
            log.warn("初始化 MinIO Bucket 失败（请检查 MinIO 服务状态）: {}", e.getMessage());
        }
    }

    private void initDefaultAdmin() {
        if (!initAdminEnabled) {
            return;
        }
        Long count = sysUserMapper.selectCount(
                new LambdaQueryWrapper<SysUser>().eq(SysUser::getNumber, initAdminNumber)
        );
        if (count != null && count > 0) {
            return;
        }
        SysUser admin = new SysUser();
        admin.setNumber(initAdminNumber);
        admin.setName(initAdminName);
        admin.setPassword(BCrypt.hashpw(initAdminPassword));
        admin.setDept("哈军工纪念馆");
        admin.setRole(UserRole.SUPER_ADMIN.getCode());
        admin.setStatus(1);
        sysUserMapper.insert(admin);
        log.info("已初始化默认超级管理员账号: number={}, role=SUPER_ADMIN", initAdminNumber);
    }
}
