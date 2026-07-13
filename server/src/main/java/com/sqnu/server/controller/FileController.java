package com.sqnu.server.controller;

import com.sqnu.server.common.R;
import com.sqnu.server.util.FileUploadUtil;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

/**
 * 文件上传控制器
 *
 * @author 商丘市智能农田管理系统
 */
@RestController
@RequestMapping("/api/v1/file")
public class FileController {

    private final FileUploadUtil fileUploadUtil;

    public FileController(FileUploadUtil fileUploadUtil) {
        this.fileUploadUtil = fileUploadUtil;
    }

    /** 上传文件 */
    @PostMapping("/upload")
    public R<String> upload(@RequestParam("file") MultipartFile file,
                            @RequestParam(defaultValue = "common") String module) {
        String url = fileUploadUtil.upload(file, module);
        return R.ok("上传成功", url);
    }

    /** 删除文件 */
    @DeleteMapping
    public R<Void> delete(@RequestParam String url) {
        fileUploadUtil.delete(url);
        return R.ok();
    }
}
