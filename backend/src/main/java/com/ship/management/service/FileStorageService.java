package com.ship.management.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class FileStorageService {

    private final Path fileStorageLocation;

    @Value("${app.file.upload-dir:uploads}")
    private String uploadDir;

    public FileStorageService(@Value("${app.file.upload-dir:uploads}") String uploadDir) {
        this.fileStorageLocation = Paths.get(uploadDir)
                .toAbsolutePath().normalize();

        try {
            Files.createDirectories(this.fileStorageLocation);
        } catch (Exception ex) {
            throw new RuntimeException("无法创建文件存储目录", ex);
        }
    }

    public String storeFile(MultipartFile file, String subDir) {
        try {
            String originalFileName = StringUtils.cleanPath(file.getOriginalFilename());
            if (originalFileName == null || originalFileName.contains("..")) {
                throw new RuntimeException("文件名包含非法路径序列: " + originalFileName);
            }

            String datePath = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd"));
            Path targetLocation = this.fileStorageLocation.resolve(subDir).resolve(datePath);
            Files.createDirectories(targetLocation);

            String fileExtension = getFileExtension(originalFileName);
            String fileName = UUID.randomUUID().toString() + "." + fileExtension;

            Path filePath = targetLocation.resolve(fileName);
            Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

            return subDir + "/" + datePath + "/" + fileName;
        } catch (IOException ex) {
            throw new RuntimeException("无法存储文件 " + file.getOriginalFilename() + "，请重试!", ex);
        }
    }

    public String storeDefectFile(MultipartFile file, Long defectId) {
        return storeFile(file, "defects/" + defectId);
    }

    public List<String> storeMultipleFiles(MultipartFile[] files, String subDir) {
        List<String> storedPaths = new ArrayList<>();
        for (MultipartFile file : files) {
            if (!file.isEmpty()) {
                String path = storeFile(file, subDir);
                storedPaths.add(path);
            }
        }
        return storedPaths;
    }

    public Path loadFileAsResource(String filePath) {
        return this.fileStorageLocation.resolve(filePath).normalize();
    }

    public void deleteFile(String filePath) {
        try {
            Path path = loadFileAsResource(filePath);
            if (Files.exists(path)) {
                Files.delete(path);
            }
        } catch (IOException ex) {
            throw new RuntimeException("无法删除文件: " + filePath, ex);
        }
    }

    public String getFileExtension(String fileName) {
        if (fileName == null || fileName.lastIndexOf(".") == -1) {
            return "unknown";
        }
        return fileName.substring(fileName.lastIndexOf(".") + 1).toLowerCase();
    }

    public String getFileDisplayName(String originalFileName) {
        if (originalFileName == null) {
            return "未知文件";
        }
        if (originalFileName.length() > 30) {
            String ext = getFileExtension(originalFileName);
            return originalFileName.substring(0, 25) + "... ." + ext;
        }
        return originalFileName;
    }

    public boolean isImageFile(String fileName) {
        String ext = getFileExtension(fileName);
        return "jpg".equals(ext) || "jpeg".equals(ext) || "png".equals(ext) || 
               "gif".equals(ext) || "bmp".equals(ext) || "webp".equals(ext);
    }

    public boolean isPdfFile(String fileName) {
        return "pdf".equals(getFileExtension(fileName));
    }

    public boolean isDocumentFile(String fileName) {
        String ext = getFileExtension(fileName);
        return "doc".equals(ext) || "docx".equals(ext) || "xls".equals(ext) || 
               "xlsx".equals(ext) || "ppt".equals(ext) || "pptx".equals(ext) ||
               "txt".equals(ext) || "pdf".equals(ext);
    }

    public String getFileTypeIcon(String fileName) {
        String ext = getFileExtension(fileName);
        if (isImageFile(fileName)) {
            return "image";
        } else if ("pdf".equals(ext)) {
            return "pdf";
        } else if ("doc".equals(ext) || "docx".equals(ext)) {
            return "word";
        } else if ("xls".equals(ext) || "xlsx".equals(ext)) {
            return "excel";
        } else if ("ppt".equals(ext) || "pptx".equals(ext)) {
            return "ppt";
        } else if ("txt".equals(ext)) {
            return "text";
        } else {
            return "file";
        }
    }

    public String formatFileSize(long size) {
        if (size < 1024) {
            return size + " B";
        } else if (size < 1024 * 1024) {
            return String.format("%.2f KB", size / 1024.0);
        } else if (size < 1024 * 1024 * 1024) {
            return String.format("%.2f MB", size / (1024.0 * 1024));
        } else {
            return String.format("%.2f GB", size / (1024.0 * 1024 * 1024));
        }
    }
}
