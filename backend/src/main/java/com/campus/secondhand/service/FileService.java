package com.campus.secondhand.service;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.IdUtil;
import com.campus.secondhand.common.BusinessException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * 【文件职责】文件业务：校验图片格式、按日期保存、返回 URL
 * 【所在层】业务层（Service）
 * 【学习提示】重点看类上的注解、构造器注入，以及方法内部的 // 注释。
 */
@Slf4j
@Service
public class FileService {

    @Value("${app.upload-dir}")
    private String uploadDir;

    private static final List<String> ALLOWED = List.of("jpg", "jpeg", "png", "gif", "webp", "svg");

    public String upload(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException("请选择要上传的文件");
        }
        String ext = FileUtil.extName(file.getOriginalFilename());
        ext = ext == null ? "" : ext.toLowerCase(Locale.ROOT);
        if (!ALLOWED.contains(ext)) {
            throw new BusinessException("仅支持 jpg/png/gif/webp/svg 格式图片");
        }
        String dateDir = DateUtil.format(new Date(), "yyyyMMdd");
        File dir = new File(uploadDir, dateDir);
        if (!dir.exists() && !dir.mkdirs()) {
            throw new BusinessException("上传目录创建失败");
        }
        String fileName = IdUtil.fastSimpleUUID() + "." + ext;
        try {
            file.transferTo(new File(dir, fileName));
        } catch (Exception e) {
            log.error("文件保存失败", e);
            throw new BusinessException("文件上传失败");
        }
        return "/api/uploads/" + dateDir + "/" + fileName;
    }
}
