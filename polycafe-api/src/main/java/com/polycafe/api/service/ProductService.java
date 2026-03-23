package com.polycafe.api.service;

import com.polycafe.api.entity.Category;
import com.polycafe.api.entity.Product;
import com.polycafe.api.repository.CategoryRepository;
import com.polycafe.api.repository.ProductRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    public ProductService(ProductRepository productRepository, CategoryRepository categoryRepository) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
    }

    // Khách xem: chỉ sản phẩm đang bán
    public List<Product> getAvailableProducts() {
        return productRepository.findByIsActiveTrue();
    }

    public List<Product> getByCategory(Long categoryId) {
        return productRepository.findByCategoryIdAndIsActiveTrue(categoryId);
    }

    public List<Product> searchProducts(String keyword) {
        return productRepository.findByNameContainingIgnoreCaseAndIsActiveTrue(keyword);
    }

    // Admin: xem tất cả sản phẩm
    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    public Product getById(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy sản phẩm với ID: " + id));
    }

    // Admin: Tạo sản phẩm mới
    public Product create(Product product, Long categoryId) {
        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy danh mục với ID: " + categoryId));
        product.setCategory(category);
        return productRepository.save(product);
    }

    // Admin: Cập nhật sản phẩm
    public Product update(Long id, Product updatedData, Long categoryId) {
        Product product = getById(id);
        product.setName(updatedData.getName());
        product.setDescription(updatedData.getDescription());
        product.setPrice(updatedData.getPrice());
        product.setImageUrl(updatedData.getImageUrl());
        product.setStockQuantity(updatedData.getStockQuantity());
        product.setIsActive(updatedData.getIsActive());

        if (categoryId != null) {
            Category category = categoryRepository.findById(categoryId)
                    .orElseThrow(() -> new RuntimeException("Không tìm thấy danh mục."));
            product.setCategory(category);
        }
        return productRepository.save(product);
    }

    // Admin: Ẩn sản phẩm (Soft delete)
    public void toggleAvailable(Long id) {
        Product product = getById(id);
        product.setIsActive(!product.getIsActive());
        productRepository.save(product);
    }

    // Admin: Xóa cứng sản phẩm
    public void delete(Long id) {
        productRepository.deleteById(id);
    }
}
