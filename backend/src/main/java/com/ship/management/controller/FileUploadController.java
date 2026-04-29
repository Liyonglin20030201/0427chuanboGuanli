package com.ship.management.controller;

import com.ship.management.entity.DefectAttachment;
import com.ship.management.entity.InspectionDefect;
import com.ship.management.repository.DefectAttachmentRepository;
import com.ship.management.repository.InspectionDefectRepository;
import com.ship.management.service.FileStorageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.net.MalformedURLException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/files")
@CrossOrigin(origins = "*")
public class FileUploadController {

    @Autowired
    private FileStorageService fileStorageService;

    @Autowired
    private DefectAttachmentRepository attachmentRepository;

    @Autowired
    private InspectionDefectRepository defectRepository;

    @PostMapping("/defect/{defectId}/upload")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER', 'MANAGER')")
    public ResponseEntity<?> uploadDefectFiles(
            @PathVariable Long defectId,
            @RequestParam("files") MultipartFile[] files,
            @RequestParam(value = "attachmentType", required = false) String attachmentType,
            @RequestParam(value = "description", required = false) String description) {

        try {
            InspectionDefect defect = defectRepository.findById(defectId)
                    .orElseThrow(() -> new RuntimeException("缺陷不存在"));

            List<Map<String, Object>> uploadedFiles = new ArrayList<>();

            for (MultipartFile file : files) {
                if (!file.isEmpty()) {
                    String storedPath = fileStorageService.storeDefectFile(file, defectId);

                    DefectAttachment attachment = new DefectAttachment();
                    attachment.setFileName(storedPath);
                    attachment.setOriginalFileName(file.getOriginalFilename());
                    attachment.setFilePath(storedPath);
                    attachment.setFileType(file.getContentType());
                    attachment.setFileSize(file.getSize());
                    attachment.setAttachmentType(attachmentType != null ? attachmentType : "GENERAL");
                    attachment.setDescription(description);
                    attachment.setDefect(defect);

                    DefectAttachment savedAttachment = attachmentRepository.save(attachment);

                    Map<String, Object> fileInfo = new HashMap<>();
                    fileInfo.put("id", savedAttachment.getId());
                    fileInfo.put("fileName", savedAttachment.getFileName());
                    fileInfo.put("originalFileName", savedAttachment.getOriginalFileName());
                    fileInfo.put("fileType", savedAttachment.getFileType());
                    fileInfo.put("fileSize", savedAttachment.getFileSize());
                    fileInfo.put("fileSizeDisplay", fileStorageService.formatFileSize(savedAttachment.getFileSize()));
                    fileInfo.put("attachmentType", savedAttachment.getAttachmentType());
                    fileInfo.put("fileTypeIcon", fileStorageService.getFileTypeIcon(savedAttachment.getOriginalFileName()));
                    fileInfo.put("isImage", fileStorageService.isImageFile(savedAttachment.getOriginalFileName()));
                    fileInfo.put("uploadedAt", savedAttachment.getCreatedAt());
                    
                    uploadedFiles.add(fileInfo);
                }
            }

            return ResponseEntity.ok(uploadedFiles);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("message", "文件上传失败: " + e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @GetMapping("/defect/{defectId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER', 'MANAGER')")
    public ResponseEntity<List<Map<String, Object>>> getDefectAttachments(@PathVariable Long defectId) {
        List<DefectAttachment> attachments = attachmentRepository.findByDefectIdOrderByCreatedAtDesc(defectId);
        
        List<Map<String, Object>> result = new ArrayList<>();
        for (DefectAttachment attachment : attachments) {
            Map<String, Object> fileInfo = new HashMap<>();
            fileInfo.put("id", attachment.getId());
            fileInfo.put("fileName", attachment.getFileName());
            fileInfo.put("originalFileName", attachment.getOriginalFileName());
            fileInfo.put("fileType", attachment.getFileType());
            fileInfo.put("fileSize", attachment.getFileSize());
            fileInfo.put("fileSizeDisplay", fileStorageService.formatFileSize(attachment.getFileSize()));
            fileInfo.put("attachmentType", attachment.getAttachmentType());
            fileInfo.put("fileTypeIcon", fileStorageService.getFileTypeIcon(attachment.getOriginalFileName()));
            fileInfo.put("isImage", fileStorageService.isImageFile(attachment.getOriginalFileName()));
            fileInfo.put("isPdf", fileStorageService.isPdfFile(attachment.getOriginalFileName()));
            fileInfo.put("isDocument", fileStorageService.isDocumentFile(attachment.getOriginalFileName()));
            fileInfo.put("description", attachment.getDescription());
            fileInfo.put("uploadedAt", attachment.getCreatedAt());
            
            result.add(fileInfo);
        }
        
        return ResponseEntity.ok(result);
    }

    @DeleteMapping("/{attachmentId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<?> deleteAttachment(@PathVariable Long attachmentId) {
        try {
            DefectAttachment attachment = attachmentRepository.findById(attachmentId)
                    .orElseThrow(() -> new RuntimeException("附件不存在"));

            fileStorageService.deleteFile(attachment.getFilePath());
            attachmentRepository.deleteById(attachmentId);

            Map<String, String> result = new HashMap<>();
            result.put("message", "文件删除成功");
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("message", "文件删除失败: " + e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @GetMapping("/download/{attachmentId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER', 'MANAGER')")
    public ResponseEntity<Resource> downloadFile(@PathVariable Long attachmentId) {
        try {
            DefectAttachment attachment = attachmentRepository.findById(attachmentId)
                    .orElseThrow(() -> new RuntimeException("附件不存在"));

            Path filePath = fileStorageService.loadFileAsResource(attachment.getFilePath());
            Resource resource = new UrlResource(filePath.toUri());

            if (resource.exists() && resource.isReadable()) {
                String contentType = attachment.getFileType();
                if (contentType == null) {
                    contentType = "application/octet-stream";
                }

                return ResponseEntity.ok()
                        .contentType(MediaType.parseMediaType(contentType))
                        .header(HttpHeaders.CONTENT_DISPOSITION, 
                            "attachment; filename=\"" + attachment.getOriginalFileName() + "\"")
                        .body(resource);
            } else {
                throw new RuntimeException("文件不存在或无法读取");
            }
        } catch (MalformedURLException ex) {
            throw new RuntimeException("文件路径错误", ex);
        }
    }

    @GetMapping("/preview/{attachmentId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER', 'MANAGER')")
    public ResponseEntity<Resource> previewFile(@PathVariable Long attachmentId) {
        try {
            DefectAttachment attachment = attachmentRepository.findById(attachmentId)
                    .orElseThrow(() -> new RuntimeException("附件不存在"));

            if (!fileStorageService.isImageFile(attachment.getOriginalFileName()) && 
                !fileStorageService.isPdfFile(attachment.getOriginalFileName())) {
                throw new RuntimeException("该文件类型不支持预览");
            }

            Path filePath = fileStorageService.loadFileAsResource(attachment.getFilePath());
            Resource resource = new UrlResource(filePath.toUri());

            if (resource.exists() && resource.isReadable()) {
                String contentType = attachment.getFileType();
                if (contentType == null) {
                    contentType = "application/octet-stream";
                }

                return ResponseEntity.ok()
                        .contentType(MediaType.parseMediaType(contentType))
                        .body(resource);
            } else {
                throw new RuntimeException("文件不存在或无法读取");
            }
        } catch (MalformedURLException ex) {
            throw new RuntimeException("文件路径错误", ex);
        }
    }

    @PostMapping("/test/upload")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<?> testUpload(@RequestParam("file") MultipartFile file) {
        try {
            String storedPath = fileStorageService.storeFile(file, "test");
            
            Map<String, Object> result = new HashMap<>();
            result.put("storedPath", storedPath);
            result.put("originalFileName", file.getOriginalFilename());
            result.put("fileSize", file.getSize());
            result.put("fileType", file.getContentType());
            
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("message", "文件上传失败: " + e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
}
