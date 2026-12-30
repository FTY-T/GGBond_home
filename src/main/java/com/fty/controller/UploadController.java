package com.fty.controller;

import com.fty.common.BizException;
import com.fty.dto.Result;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * 图片上传。只收图片，重命名后保存到 ./upload/，返回可直接访问的相对路径。
 */
@RestController
@RequestMapping("/upload")
public class UploadController {

    private static final List<String> ALLOW_EXT = Arrays.asList("jpg", "jpeg", "png", "gif", "webp");
    private static final long MAX_SIZE = 5 * 1024 * 1024L;

    @Value("${fty.upload.dir:./upload/}")
    private String uploadDir;

    @PostMapping("/image")
    public Result<Map<String, String>> uploadImage(@RequestParam("file") MultipartFile file) throws Exception {
        if (file == null || file.isEmpty()) {
            throw new BizException("请选择要上传的文件");
        }
        if (file.getSize() > MAX_SIZE) {
            throw new BizException("图片不能超过 5MB");
        }

        String original = file.getOriginalFilename();
        String ext = "";
        if (original != null && original.contains(".")) {
            ext = original.substring(original.lastIndexOf('.') + 1).toLowerCase();
        }
        if (!ALLOW_EXT.contains(ext)) {
            throw new BizException("只支持 jpg / png / gif / webp 格式");
        }

        // 重命名：避免重名，也避免原文件名带来的路径注入
        String fileName = UUID.randomUUID().toString().replace("-", "") + "." + ext;

        // 必须用绝对路径。transferTo 遇到相对路径时会相对于 Tomcat 的
        // multipart 临时目录解析，而不是项目根目录，会报 FileNotFoundException。
        File dir = new File(uploadDir).getAbsoluteFile();
        if (!dir.exists() && !dir.mkdirs()) {
            throw new BizException(500, "创建上传目录失败");
        }
        File dest = new File(dir, fileName);
        try (java.io.InputStream in = file.getInputStream()) {
            java.nio.file.Files.copy(in, dest.toPath(),
                    java.nio.file.StandardCopyOption.REPLACE_EXISTING);
        }

        Map<String, String> data = new HashMap<>();
        data.put("url", "/upload/" + fileName);
        data.put("name", fileName);
        return Result.success("上传成功", data);
    }
}
