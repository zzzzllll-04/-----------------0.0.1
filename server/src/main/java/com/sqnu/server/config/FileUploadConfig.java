package com.sqnu.server.config;

import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.io.File;

/**
 * 文件上传配置
 * <p>从 application.yml 读取 file.upload 开头的配置项</p>
 *
 * @author 商丘市智能农田管理系统
 */
@Configuration
@ConfigurationProperties(prefix = "file.upload")
public class FileUploadConfig {

    private static final Logger log = LoggerFactory.getLogger(FileUploadConfig.class);

    /** 文件上传根目录 */
    private String dir = "D:/uploads/";

    /** 单文件最大大小 (字节) */
    private long maxSize = 10485760; // 默认10MB

    /**
     * 服务启动时自动创建上传目录
     */
    @PostConstruct
    public void init() {
        File uploadDir = new File(dir);
        if (!uploadDir.exists()) {
            boolean created = uploadDir.mkdirs();
            if (created) {
                log.info("文件上传目录已创建: {}", uploadDir.getAbsolutePath());
            } else {
                log.warn("文件上传目录创建失败: {}", uploadDir.getAbsolutePath());
            }
        }
        log.info("文件上传配置: dir={}, maxSize={}MB", dir, maxSize / 1024 / 1024);
    }

    // ==================== Getter/Setter ====================

    public String getDir() {
        return dir;
    }

    public void setDir(String dir) {
        this.dir = dir;
    }

    public long getMaxSize() {
        return maxSize;
    }

    public void setMaxSize(long maxSize) {
        this.maxSize = maxSize;
    }
}
