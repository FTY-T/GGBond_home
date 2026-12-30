package com.fty.config;

import com.fty.interceptor.AdminInterceptor;
import com.fty.interceptor.LoginAuthInterceptor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import javax.annotation.Resource;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Resource
    private LoginAuthInterceptor loginAuthInterceptor;
    @Resource
    private AdminInterceptor adminInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // 1) 登录校验：只排除真正公开的接口，不再整个 /user/** 放开
        registry.addInterceptor(loginAuthInterceptor)
                .addPathPatterns("/**")
                .excludePathPatterns(
                        "/user/login",
                        "/user/register",
                        "/news/list",
                        "/news/detail/**",
                        "/guide/list",
                        "/guide/detail/**",
                        "/comment/list",
                        "/badge/list",
                        "/upload/**",
                        "/error",
                        "/*.html",
                        "/css/**",
                        "/js/**",
                        "/img/**",
                        "/favicon.ico"
                );

        // 2) 管理员校验：只挂在 /admin/** 上
        registry.addInterceptor(adminInterceptor)
                .addPathPatterns("/admin/**");
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/upload/**")
                .addResourceLocations("file:./upload/");
    }
}
