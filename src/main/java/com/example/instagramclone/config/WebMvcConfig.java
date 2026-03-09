package com.example.instagramclone.config;

import com.example.instagramclone.security.resolver.LoginUserArgumentResolver;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.lang.NonNull;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.List;

@Configuration
@RequiredArgsConstructor
public class WebMvcConfig implements WebMvcConfigurer {

    @Value("${file.upload.location}")
    private String fileDir;

    private final LoginUserArgumentResolver loginUserArgumentResolver;

    @Override
    public void addResourceHandlers(@NonNull ResourceHandlerRegistry registry) {
        // Hint: "/img/**" URL 요청을 물리적 디렉토리 "file:..." 위치로 연결합니다.
        registry.addResourceHandler("/img/**").addResourceLocations("file:" + fileDir);
    }

    @Override
    public void addArgumentResolvers(@NonNull List<HandlerMethodArgumentResolver> resolvers) {
        // 우리가 만든 해결사를 스프링에 공식 등록!
        resolvers.add(loginUserArgumentResolver);
    }
}
