package com.project.management.config;

import cn.dev33.satoken.interceptor.SaInterceptor;
import cn.dev33.satoken.router.SaRouter;
import cn.dev33.satoken.stp.StpUtil;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Sa-Token配置类
 * 配置登录拦截、会话超时等
 */
@Configuration
public class SaTokenConfig implements WebMvcConfigurer {

    /**
     * 注册Sa-Token拦截器，实现登录拦截
     */
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // 注册Sa-Token拦截器，打开注解式鉴权功能
        registry.addInterceptor(new SaInterceptor(handle -> {
            // 登录校验 -- 拦截所有路由，并排除以下路径
            SaRouter
                .match("/**")
                .notMatch(
                    "/auth/login",           // 登录接口
                    "/auth/logout",          // 登出接口  
                    "/auth/register",        // 注册接口
                    "/error",                // 错误页面
                    "/favicon.ico",          // 浏览器图标
                    "/actuator/**",          // Spring Boot Actuator
                    "/swagger-ui/**",        // Swagger UI
                    "/swagger-resources/**", // Swagger资源
                    "/v3/api-docs/**",       // OpenAPI文档
                    "/webjars/**",           // Webjars
                    "/doc.html",             // Knife4j文档
                    "/static/**",            // 静态资源
                    "/public/**"             // 公共资源
                )
                .check(r -> StpUtil.checkLogin());
        })).addPathPatterns("/**");
    }
}
