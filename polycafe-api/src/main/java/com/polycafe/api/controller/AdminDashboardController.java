package com.polycafe.api.controller;

import com.polycafe.api.dto.ApiResponse;
import com.polycafe.api.repository.OrderRepository;
import com.polycafe.api.repository.ProductRepository;
import com.polycafe.api.repository.UserRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/admin/dashboard")
@CrossOrigin("*")
@PreAuthorize("hasRole('ADMIN')")
public class AdminDashboardController {

    private final OrderRepository orderRepository;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;

    public AdminDashboardController(OrderRepository orderRepository, UserRepository userRepository, ProductRepository productRepository) {
        this.orderRepository = orderRepository;
        this.userRepository = userRepository;
        this.productRepository = productRepository;
    }

    @GetMapping("/stats")
    public ResponseEntity<?> getStats() {
        Map<String, Object> stats = new HashMap<>();
        
        Double totalRevenue = orderRepository.getTotalRevenue();
        stats.put("totalRevenue", totalRevenue != null ? totalRevenue : 0.0);
        stats.put("totalOrders", orderRepository.getTotalOrders());
        stats.put("totalUsers", userRepository.count());
        stats.put("totalProducts", productRepository.count());

        // Doanh thu 7 ngày gần nhất
        List<Object[]> revenueData = orderRepository.getRevenueLast7Days();
        List<Map<String, Object>> chartData = revenueData.stream().map(row -> {
            Map<String, Object> map = new HashMap<>();
            map.put("date", row[0].toString());
            map.put("amount", row[1]);
            return map;
        }).collect(Collectors.toList());
        
        stats.put("revenueChart", chartData);

        return ResponseEntity.ok(ApiResponse.builder()
                .success(true)
                .data(stats)
                .build());
    }
}
