package com.campus.secondhand.controller;

import com.campus.secondhand.common.Result;
import com.campus.secondhand.security.RequireRole;
import com.campus.secondhand.service.FileService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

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
