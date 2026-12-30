package edu.hrbeu.redresources.config;

import cn.dev33.satoken.interceptor.SaInterceptor;
import cn.dev33.satoken.router.SaRouter;
import cn.dev33.satoken.stp.StpUtil;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class SaTokenConfig implements WebMvcConfigurer {

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new SaInterceptor(handle -> {
                    // 1. 后台管理接口：必须登录且为 ADMIN 或 SUPER_ADMIN
                    SaRouter.match("/api/v1/admin/**")
                            .check(r -> {
                                StpUtil.checkLogin();
                                StpUtil.checkRoleOr("ADMIN", "SUPER_ADMIN");
                            });
                    // 2. 文件上传接口：仅限管理员
                    SaRouter.match("/api/v1/files/upload")
                            .check(r -> {
                                StpUtil.checkLogin();
                                StpUtil.checkRoleOr("ADMIN", "SUPER_ADMIN");
                            });
                    // 3. 前台门户与文件访问接口：默认需登录后访问（排除字典枚举可公开）
                    SaRouter.match("/api/v1/portal/**", "/api/v1/files/**")
                            .notMatch("/api/v1/portal/meta/enums", "/api/v1/files/upload")
                            .check(r -> StpUtil.checkLogin());
                    // 4. 认证模块中需登录的接口
                    SaRouter.match("/api/v1/auth/me", "/api/v1/auth/change-password", "/api/v1/auth/logout")
                            .check(r -> StpUtil.checkLogin());
                }))
                .addPathPatterns("/api/v1/**")
                .excludePathPatterns(
                        "/api/v1/auth/login",
                        "/api/v1/auth/sso/exchange",
                        "/v3/api-docs/**",
                        "/swagger-ui/**",
                        "/swagger-ui.html"
                );
    }
}
