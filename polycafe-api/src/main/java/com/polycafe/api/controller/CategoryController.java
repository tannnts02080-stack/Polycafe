package com.polycafe.api.controller;

import com.polycafe.api.dto.ApiResponse;
import com.polycafe.api.entity.Category;
import com.polycafe.api.service.CategoryService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/categories")
@CrossOrigin(origins = "*")
public class CategoryController {

    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    // PUBLIC: danh mục đang hoạt động
    @GetMapping
    public ResponseEntity<ApiResponse<List<Category>>> getActive() {
        return ResponseEntity.ok(ApiResponse.<List<Category>>builder()
                .success(true).data(categoryService.getActive()).build());
    }

    // ADMIN: tất cả danh mục
    @GetMapping("/admin/all")
    public ResponseEntity<ApiResponse<List<Category>>> getAll() {
        return ResponseEntity.ok(ApiResponse.<List<Category>>builder()
                .success(true).data(categoryService.getAll()).build());
    }

    // ADMIN: Tạo danh mục mới
    @PostMapping("/admin")
    public ResponseEntity<ApiResponse<Category>> create(@RequestBody Category category) {
        try {
            return ResponseEntity.ok(ApiResponse.<Category>builder()
                    .success(true)
                    .message("Tạo danh mục thành công!")
                    .data(categoryService.create(category))
                    .build());
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.<Category>builder()
                    .success(false).message(e.getMessage()).build());
        }
    }

    // ADMIN: Cập nhật danh mục
    @PutMapping("/admin/{id}")
    public ResponseEntity<ApiResponse<Category>> update(@PathVariable Long id, @RequestBody Category category) {
        try {
            return ResponseEntity.ok(ApiResponse.<Category>builder()
                    .success(true)
                    .message("Cập nhật danh mục thành công!")
                    .data(categoryService.update(id, category))
                    .build());
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.<Category>builder()
                    .success(false).message(e.getMessage()).build());
        }
    }

    // ADMIN: Xóa danh mục
    @DeleteMapping("/admin/{id}")
    public ResponseEntity<ApiResponse<String>> delete(@PathVariable Long id) {
        try {
            categoryService.delete(id);
            return ResponseEntity.ok(ApiResponse.<String>builder()
                    .success(true).message("Xóa danh mục thành công!").build());
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.<String>builder()
                    .success(false).message(e.getMessage()).build());
        }
    }
}
