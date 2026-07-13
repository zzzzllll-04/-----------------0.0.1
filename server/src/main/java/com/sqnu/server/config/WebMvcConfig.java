package com.sqnu.server.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Web MVC 配置
 * <p>配置CORS跨域、文件上传静态资源映射</p>
 *
 * @author 商丘市智能农田管理系统
 */
@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    @Value("${file.upload.dir:D:/uploads/}")
    private String uploadDir;

    /**
     * 配置跨域请求
     * <p>开发环境允许前端 Vite 开发服务器 (localhost:5173) 跨域访问</p>
     */
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
                .allowedOriginPatterns("*")               // 允许所有来源（生产环境应限制）
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS", "PATCH")
                .allowedHeaders("*")
                .allowCredentials(true)
                .maxAge(3600);                             // 预检请求缓存1小时
    }

    /**
     * 配置文件上传静态资源映射
     * <p>将本地 D:/uploads/ 目录映射为URL /uploads/**</p>
     */
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // 确保路径以 / 结尾
        String dir = uploadDir.endsWith("/") ? uploadDir : uploadDir + "/";
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations("file:" + dir);
    }
}
