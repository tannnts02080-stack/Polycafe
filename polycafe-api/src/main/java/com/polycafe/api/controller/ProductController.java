package com.polycafe.api.controller;

import com.polycafe.api.dto.ApiResponse;
import com.polycafe.api.entity.Product;
import com.polycafe.api.service.ProductService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/products")
@CrossOrigin(origins = "*")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    // PUBLIC: Khách xem danh sách sản phẩm đang bán
    @GetMapping
    public ResponseEntity<ApiResponse<List<Product>>> getAvailable(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Long categoryId) {
        try {
            List<Product> products;
            if (search != null && !search.isBlank()) {
                products = productService.searchProducts(search);
            } else if (categoryId != null) {
                products = productService.getByCategory(categoryId);
            } else {
                products = productService.getAvailableProducts();
            }
            return ResponseEntity.ok(ApiResponse.<List<Product>>builder()
                    .success(true).data(products).build());
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.<List<Product>>builder()
                    .success(false).message(e.getMessage()).build());
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Product>> getById(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(ApiResponse.<Product>builder()
                    .success(true).data(productService.getById(id)).build());
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.<Product>builder()
                    .success(false).message(e.getMessage()).build());
        }
    }

    // ADMIN: Xem tất cả sản phẩm (bao gồm đã ẩn)
    @GetMapping("/admin/all")
    public ResponseEntity<ApiResponse<List<Product>>> getAll() {
        return ResponseEntity.ok(ApiResponse.<List<Product>>builder()
                .success(true).data(productService.getAllProducts()).build());
    }

    // ADMIN: Tạo sản phẩm mới
    @PostMapping("/admin")
    public ResponseEntity<ApiResponse<Product>> create(
            @RequestBody Product product,
            @RequestParam Long categoryId) {
        try {
            return ResponseEntity.ok(ApiResponse.<Product>builder()
                    .success(true)
                    .message("Tạo sản phẩm thành công!")
                    .data(productService.create(product, categoryId))
                    .build());
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.<Product>builder()
                    .success(false).message(e.getMessage()).build());
        }
    }

    // ADMIN: Cập nhật sản phẩm
    @PutMapping("/admin/{id}")
    public ResponseEntity<ApiResponse<Product>> update(
            @PathVariable Long id,
            @RequestBody Product product,
            @RequestParam(required = false) Long categoryId) {
        try {
            return ResponseEntity.ok(ApiResponse.<Product>builder()
                    .success(true)
                    .message("Cập nhật thành công!")
                    .data(productService.update(id, product, categoryId))
                    .build());
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.<Product>builder()
                    .success(false).message(e.getMessage()).build());
        }
    }

    // ADMIN: Ẩn/Hiện sản phẩm
    @PatchMapping("/admin/{id}/toggle")
    public ResponseEntity<ApiResponse<String>> toggle(@PathVariable Long id) {
        try {
            productService.toggleAvailable(id);
            return ResponseEntity.ok(ApiResponse.<String>builder()
                    .success(true).message("Cập nhật trạng thái thành công!").build());
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.<String>builder()
                    .success(false).message(e.getMessage()).build());
        }
    }

    // ADMIN: Xóa sản phẩm
    @DeleteMapping("/admin/{id}")
    public ResponseEntity<ApiResponse<String>> delete(@PathVariable Long id) {
        try {
            productService.delete(id);
            return ResponseEntity.ok(ApiResponse.<String>builder()
                    .success(true).message("Xóa sản phẩm thành công!").build());
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.<String>builder()
                    .success(false).message(e.getMessage()).build());
        }
    }
}
