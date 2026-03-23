package com.polycafe.api.config;

import com.polycafe.api.entity.Category;
import com.polycafe.api.entity.Product;
import com.polycafe.api.entity.Role;
import com.polycafe.api.entity.User;
import com.polycafe.api.repository.CategoryRepository;
import com.polycafe.api.repository.ProductRepository;
import com.polycafe.api.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;

@Component
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;

    public DataSeeder(UserRepository userRepository, CategoryRepository categoryRepository, ProductRepository productRepository) {
        this.userRepository = userRepository;
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
    }

    @Override
    @Transactional
    public void run(String... args) throws Exception {
        PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

        // Seed Users
        if (userRepository.count() == 0) {
            User admin = User.builder()
                    .email("admin@polycafe.com")
                    .fullName("Quản trị viên")
                    .password(passwordEncoder.encode("123456"))
                    .phone("0123456789")
                    .role(Role.ADMIN)
                    .isActive(true)
                    .build();

            User staff = User.builder()
                    .email("staff@polycafe.com")
                    .fullName("Nhân viên bán hàng")
                    .password(passwordEncoder.encode("123456"))
                    .phone("0987654321")
                    .role(Role.STAFF) 
                    .isActive(true)
                    .build();

            User user = User.builder()
                    .email("user@polycafe.com")
                    .fullName("Khách hàng")
                    .password(passwordEncoder.encode("123456"))
                    .phone("0111222333")
                    .role(Role.USER)
                    .isActive(true)
                    .build();

            userRepository.saveAll(Arrays.asList(admin, staff, user));
            System.out.println("✅ Sample Users created.");
        }

        // Seed Categories and Products
        if (categoryRepository.count() == 0) {
            Category coffee = Category.builder()
                    .name("Cà phê")
                    .description("Các loại cà phê truyền thống và pha máy")
                    .isActive(true)
                    .build();

            Category tea = Category.builder()
                    .name("Trà")
                    .description("Các loại trà trái cây, trà tươi")
                    .isActive(true)
                    .build();
            
            Category cake = Category.builder()
                    .name("Bánh ngọt")
                    .description("Bánh dùng kèm")
                    .isActive(true)
                    .build();

            categoryRepository.saveAll(Arrays.asList(coffee, tea, cake));

            // Populate Products
            if (productRepository.count() == 0) {
                Product p1 = Product.builder()
                        .name("Cà phê Đen Đá")
                        .description("Cà phê đậm vị truyền thống")
                        .price(29000.0)
                        .stockQuantity(100)
                        .imageUrl("https://images.unsplash.com/photo-1579888944516-64c8dbe3fc62?w=500")
                        .category(coffee)
                        .isActive(true)
                        .build();

                Product p2 = Product.builder()
                        .name("Cà phê Sữa Đá")
                        .description("Cà phê kết hợp sữa đặc ngọt ngào")
                        .price(35000.0)
                        .stockQuantity(100)
                        .imageUrl("https://images.unsplash.com/photo-1559525839-b184a4d698c7?w=500")
                        .category(coffee)
                        .isActive(true)
                        .build();

                Product p3 = Product.builder()
                        .name("Trà Đào Cam Sả")
                        .description("Trà tươi mát thanh lọc cơ thể")
                        .price(45000.0)
                        .stockQuantity(50)
                        .imageUrl("https://images.unsplash.com/photo-1556679343-c7306c1976bc?w=500")
                        .category(tea)
                        .isActive(true)
                        .build();

                Product p4 = Product.builder()
                        .name("Tiramisu")
                        .description("Bánh phô mai phong cách Ý")
                        .price(55000.0)
                        .stockQuantity(30)
                        .imageUrl("https://images.unsplash.com/photo-1571115177098-24ec42ed204d?w=500")
                        .category(cake)
                        .isActive(true)
                        .build();

                productRepository.saveAll(Arrays.asList(p1, p2, p3, p4));
                System.out.println("✅ Sample Categories and Products created.");
            }
        }
    }
}
