package com.campus.secondhand.controller;

import com.campus.secondhand.common.Result;
import com.campus.secondhand.security.RequireRole;
import com.campus.secondhand.service.FileService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

/**
 * 【文件职责】文件接口：图片上传，返回可访问 URL
 * 【所在层】接口层（Controller）
 * 【学习提示】重点看类上的注解、构造器注入，以及方法内部的 // 注释。
 */
@RestController
@RequestMapping("/files")
@RequiredArgsConstructor
@RequireRole({"USER", "MERCHANT", "ADMIN"})
public class FileController {

    private final FileService fileService;

    @PostMapping("/upload")
    public Result<Map<String, String>> upload(@RequestParam("file") MultipartFile file) {
        return Result.ok(Map.of("url", fileService.upload(file)));
    }
}
