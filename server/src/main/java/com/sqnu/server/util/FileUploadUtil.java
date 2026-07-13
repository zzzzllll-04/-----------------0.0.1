package com.sqnu.server.util;

import com.sqnu.server.config.FileUploadConfig;
import com.sqnu.server.exception.BusinessException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/**
 * 文件上传工具类
 * <p>处理文件保存到 D:/uploads/{module}/{yyyy/MM}/{UUID}.ext</p>
 *
 * @author 商丘市智能农田管理系统
 */
@Component
public class FileUploadUtil {

    private static final Logger log = LoggerFactory.getLogger(FileUploadUtil.class);

    /** 允许上传的文件扩展名 */
    private static final Set<String> ALLOWED_EXTENSIONS = new HashSet<>(Arrays.asList(
            "jpg", "jpeg", "png", "gif", "bmp",           // 图片
            "pdf", "doc", "docx", "xls", "xlsx", "ppt", "pptx", // 文档
            "txt", "csv", "json", "xml"                    // 文本
    ));

    private final FileUploadConfig fileUploadConfig;

    public FileUploadUtil(FileUploadConfig fileUploadConfig) {
        this.fileUploadConfig = fileUploadConfig;
    }

    /**
     * 上传文件到默认目录
     *
     * @param file 上传的文件
     * @param module 所属模块 (如 farmland/device/user)
     * @return 文件访问的相对URL路径
     */
    public String upload(MultipartFile file, String module) {
        return uploadToDir(file, module);
    }

    /**
     * 上传文件并指定子目录
     *
     * @param file   上传的文件
     * @param module 所属模块
     * @return 文件访问URL
     */
    private String uploadToDir(MultipartFile file, String module) {
        // 1. 校验文件
        validateFile(file);

        // 2. 生成存储路径
        String datePath = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy/MM"));
        String originalFilename = file.getOriginalFilename();
        String extension = getExtension(originalFilename);
        String storedFilename = UUID.randomUUID().toString().replace("-", "") + "." + extension;

        // 完整存储路径: D:/uploads/module/yyyy/MM/uuid.ext
        String relativePath = module + "/" + datePath;
        Path targetDir = Paths.get(fileUploadConfig.getDir(), relativePath);
        Path targetFile = targetDir.resolve(storedFilename);

        // 3. 确保目录存在
        try {
            Files.createDirectories(targetDir);
        } catch (IOException e) {
            log.error("创建上传目录失败: {}", targetDir, e);
            throw new BusinessException("文件上传失败：无法创建存储目录");
        }

        // 4. 保存文件
        try {
            Files.copy(file.getInputStream(), targetFile, StandardCopyOption.REPLACE_EXISTING);
            log.info("文件上传成功: {} -> {}", originalFilename, targetFile);
        } catch (IOException e) {
            log.error("文件保存失败: {}", targetFile, e);
            throw new BusinessException("文件上传失败，请重试");
        }

        // 5. 返回相对URL路径
        return "/uploads/" + relativePath + "/" + storedFilename;
    }

    /**
     * 删除文件
     *
     * @param fileUrl 文件URL路径 (如 /uploads/farmland/2026/06/xxx.jpg)
     */
    public void delete(String fileUrl) {
        if (fileUrl == null || fileUrl.isEmpty()) {
            return;
        }
        // 将URL路径转换为本地文件路径
        String localPath = fileUrl.replace("/uploads/", fileUploadConfig.getDir());
        if (!localPath.endsWith("/")) {
            localPath = fileUploadConfig.getDir() + fileUrl.replace("/uploads/", "");
        }
        try {
            boolean deleted = Files.deleteIfExists(Paths.get(localPath));
            if (deleted) {
                log.info("文件已删除: {}", localPath);
            }
        } catch (IOException e) {
            log.warn("文件删除失败: {}", localPath, e);
        }
    }

    /**
     * 获取文件访问URL (相对路径)
     */
    public String getFileUrl(String filePath) {
        return filePath; // 直接使用存储的相对路径
    }

    /**
     * 校验上传文件
     */
    private void validateFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException.BadRequestException("上传文件不能为空");
        }

        // 校验文件大小
        if (file.getSize() > fileUploadConfig.getMaxSize()) {
            long maxMB = fileUploadConfig.getMaxSize() / 1024 / 1024;
            throw new BusinessException.BadRequestException("文件大小不能超过 " + maxMB + "MB");
        }

        // 校验文件扩展名
        String extension = getExtension(file.getOriginalFilename());
        if (extension == null || !ALLOWED_EXTENSIONS.contains(extension.toLowerCase())) {
            throw new BusinessException.BadRequestException(
                    "不支持的文件类型: ." + extension + "，允许的类型: " + String.join(", ", ALLOWED_EXTENSIONS));
        }
    }

    /**
     * 获取文件扩展名
     */
    private String getExtension(String filename) {
        if (filename == null || !filename.contains(".")) {
            return null;
        }
        return filename.substring(filename.lastIndexOf(".") + 1);
    }
}
