package com.melodyhub.utils;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

/**
 * 文件上传工具类
 */
@Component
public class FileUtil {
    
    @Value("${file.upload-path:./uploads}")
    private String uploadPath;
    
    @Value("${file.music-path:./uploads/music}")
    private String musicPath;
    
    @Value("${file.cover-path:./uploads/covers}")
    private String coverPath;
    
    @Value("${file.allowed-types:mp3,wav,flac,m4a,ogg}")
    private String allowedTypes;
    
    @Value("${file.max-size:52428800}")
    private Long maxSize;
    
    /**
     * 上传音乐文件
     */
    public String uploadMusic(MultipartFile file) throws IOException {
        validateFile(file);
        
        String filename = generateFilename(file, "music");
        Path targetPath = Paths.get(musicPath, filename);
        Files.createDirectories(targetPath.getParent());
        Files.copy(file.getInputStream(), targetPath, StandardCopyOption.REPLACE_EXISTING);
        
        return "/uploads/music/" + filename;
    }
    
    /**
     * 上传封面图片
     */
    public String uploadCover(MultipartFile file) throws IOException {
        validateImage(file);
        
        String filename = generateFilename(file, "cover");
        Path targetPath = Paths.get(coverPath, filename);
        Files.createDirectories(targetPath.getParent());
        Files.copy(file.getInputStream(), targetPath, StandardCopyOption.REPLACE_EXISTING);
        
        return "/uploads/covers/" + filename;
    }
    
    /**
     * 生成唯一文件名
     */
    private String generateFilename(MultipartFile file, String prefix) {
        String originalFilename = file.getOriginalFilename();
        String ext = originalFilename.substring(originalFilename.lastIndexOf("."));
        return String.format("%s_%s%s", prefix, UUID.randomUUID().toString().replace("-", ""), ext);
    }
    
    /**
     * 验证文件类型
     */
    private void validateFile(MultipartFile file) {
        if (file.isEmpty()) {
            throw new RuntimeException("文件不能为空");
        }
        
        if (file.getSize() > maxSize) {
            throw new RuntimeException("文件大小超出限制");
        }
        
        String filename = file.getOriginalFilename();
        String ext = filename.substring(filename.lastIndexOf(".") + 1).toLowerCase();
        String[] types = allowedTypes.split(",");
        
        boolean allowed = false;
        for (String type : types) {
            if (type.trim().equals(ext)) {
                allowed = true;
                break;
            }
        }
        
        if (!allowed) {
            throw new RuntimeException("不支持的文件类型: " + ext);
        }
    }
    
    /**
     * 验证图片文件
     */
    private void validateImage(MultipartFile file) {
        if (file.isEmpty()) {
            throw new RuntimeException("文件不能为空");
        }
        
        String[] allowedImages = {"jpg", "jpeg", "png", "gif", "webp"};
        String filename = file.getOriginalFilename();
        String ext = filename.substring(filename.lastIndexOf(".") + 1).toLowerCase();
        
        boolean allowed = false;
        for (String type : allowedImages) {
            if (type.equals(ext)) {
                allowed = true;
                break;
            }
        }
        
        if (!allowed) {
            throw new RuntimeException("不支持的图片格式: " + ext);
        }
    }
    
    /**
     * 删除文件
     */
    public void deleteFile(String filePath) {
        try {
            Path path = Paths.get(filePath);
            Files.deleteIfExists(path);
        } catch (IOException e) {
            // 忽略删除失败
        }
    }
}
