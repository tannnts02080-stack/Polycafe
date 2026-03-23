package com.polycafe.api.controller;

import com.polycafe.api.dto.ApiResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.*;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/upload")
@CrossOrigin(origins = "*")
public class UploadController {

    @Value("${app.upload.dir:uploads}")
    private String uploadDir;

    @PostMapping("/image")
    public ResponseEntity<ApiResponse<String>> uploadImage(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "folder", defaultValue = "avatars") String folder) {
        try {
            // Kiểm tra file
            if (file.isEmpty()) {
                throw new RuntimeException("File không được để trống!");
            }

            // Chỉ chấp nhận ảnh
            String contentType = file.getContentType();
            if (contentType == null || !contentType.startsWith("image/")) {
                throw new RuntimeException("Chỉ chấp nhận file ảnh (jpg, png, gif, webp)!");
            }

            // Kiểm tra kích thước tối đa 5MB
            if (file.getSize() > 5 * 1024 * 1024) {
                throw new RuntimeException("File không được vượt quá 5MB!");
            }

            // Lấy extension gốc
            String originalFilename = file.getOriginalFilename();
            String extension = originalFilename != null && originalFilename.contains(".")
                    ? originalFilename.substring(originalFilename.lastIndexOf("."))
                    : ".jpg";

            // Tạo tên file độc nhất tránh trùng lặp
            String uniqueFilename = UUID.randomUUID().toString() + extension;

            // Tạo thư mục theo folder yêu cầu (avatars, products, v.v.)
            Path uploadPath = Paths.get(uploadDir, folder);
            Files.createDirectories(uploadPath);

            // Lưu file
            Path filePath = uploadPath.resolve(uniqueFilename);
            Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

            // Trả về URL để client lưu vào DB
            String fileUrl = "http://localhost:8080/uploads/" + folder + "/" + uniqueFilename;

            return ResponseEntity.ok(ApiResponse.<String>builder()
                    .success(true)
                    .message("Upload ảnh thành công!")
                    .data(fileUrl)
                    .build());

        } catch (IOException e) {
            return ResponseEntity.badRequest().body(ApiResponse.<String>builder()
                    .success(false)
                    .message("Lỗi lưu file: " + e.getMessage())
                    .build());
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.<String>builder()
                    .success(false)
                    .message(e.getMessage())
                    .build());
        }
    }
}
