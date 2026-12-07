package com.cmdadmin.system.controller;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import com.cmdadmin.config.AppProperties;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/upload")
@Tag(name = "文件接口", description = "上传 / 下载")
public class UploadFileController {

    @Autowired
    private AppProperties appProperties;


    @PostMapping(value = "/file", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "上传文件", description = "form-data，key 为 file")
    public Map<String, Object> upload(@RequestParam("file") @Parameter(description = "上传的文件") MultipartFile file) {

        if (file.isEmpty()) {
            throw new RuntimeException("文件为空");
        }

        try {
            // 1. 确保目录存在
            String upload_dir = appProperties.getUploadDir();
            File dir = new File(upload_dir);
            if (!dir.exists()) dir.mkdirs();

            // 2. 生成文件名（避免重名覆盖）
            String originalName = file.getOriginalFilename();
            String suffix = "";
            if (originalName != null && originalName.contains(".")) {
                suffix = originalName.substring(originalName.lastIndexOf("."));
            }
            String fileName = UUID.randomUUID() + suffix;

            // 3. 保存
            file.transferTo(new File(dir, fileName));

            // 4. 返回结果
            Map<String, Object> result = new HashMap<>();
            result.put("originalName", originalName);
            result.put("fileName", fileName);
            result.put("size", file.getSize());
            result.put("contentType", file.getContentType());
            result.put("url", "/file/download/" + fileName);
            return result;

        } catch (IOException e) {
            throw new RuntimeException("上传失败", e);
        }
    }
}

