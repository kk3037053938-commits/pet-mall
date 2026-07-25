package com.petmall.service;

import com.petmall.common.BizException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.Set;
import java.util.UUID;

@Service
public class FileService {

    private static final Set<String> ALLOW_EXT = Set.of("jpg", "jpeg", "png", "gif", "webp", "svg");

    @Value("${petmall.upload-dir}")
    private String uploadDir;

    /**
     * 解析上传目录，兼容两种启动方式：
     * 1. 在 pet-mall-server 目录下启动（java -jar / IDEA 直接打开本模块）
     * 2. 在父目录下启动（IDEA 打开外层文件夹，user.dir 为父目录）
     */
    public File resolveUploadDir() {
        String userDir = System.getProperty("user.dir");
        File direct = new File(userDir, uploadDir);
        File nested = new File(userDir, "pet-mall-server" + File.separator + uploadDir);
        File dir = new File(nested, "seed").isDirectory() ? nested : direct;
        if (!dir.exists() && !dir.mkdirs()) {
            throw new BizException("上传目录创建失败");
        }
        return dir;
    }

    public String upload(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BizException("请选择文件");
        }
        String original = file.getOriginalFilename();
        String ext = "";
        if (original != null && original.contains(".")) {
            ext = original.substring(original.lastIndexOf('.') + 1).toLowerCase();
        }
        if (!ALLOW_EXT.contains(ext)) {
            throw new BizException("仅支持图片文件（jpg/png/gif/webp/svg）");
        }
        String fileName = UUID.randomUUID().toString().replace("-", "") + "." + ext;
        File dest = new File(resolveUploadDir(), fileName);
        try {
            file.transferTo(dest.getAbsoluteFile());
        } catch (IOException e) {
            throw new BizException("文件保存失败");
        }
        return "/uploads/" + fileName;
    }
}
