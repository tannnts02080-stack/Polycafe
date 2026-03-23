package com.polycafe.api.controller;

import com.polycafe.api.dto.ApiResponse;
import com.polycafe.api.entity.Order;
import com.polycafe.api.entity.OrderDetail;
import com.polycafe.api.entity.Product;
import com.polycafe.api.entity.User;
import com.polycafe.api.repository.OrderRepository;
import com.polycafe.api.repository.ProductRepository;
import com.polycafe.api.repository.UserRepository;
import com.polycafe.api.repository.VoucherRepository;
import com.polycafe.api.entity.Voucher;
import com.polycafe.api.security.JwtUtils;
import com.polycafe.api.service.OrderService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/orders")
@CrossOrigin(origins = "*")
public class OrderController {

    private final OrderRepository orderRepository;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final VoucherRepository voucherRepository;
    private final OrderService orderService;
    private final JwtUtils jwtUtils;

    public OrderController(OrderRepository orderRepository, UserRepository userRepository,
                           ProductRepository productRepository, VoucherRepository voucherRepository,
                           OrderService orderService, JwtUtils jwtUtils) {
        this.orderRepository = orderRepository;
        this.userRepository = userRepository;
        this.productRepository = productRepository;
        this.voucherRepository = voucherRepository;
        this.orderService = orderService;
        this.jwtUtils = jwtUtils;
    }

    // USER: Tạo đơn hàng mới từ giỏ hàng
    @PostMapping
    public ResponseEntity<ApiResponse<Order>> createOrder(
            @RequestHeader("Authorization") String authHeader,
            @RequestBody Map<String, Object> body) {
        try {
            String email = jwtUtils.getUserNameFromJwtToken(authHeader.replace("Bearer ", ""));
            User creator = userRepository.findByEmail(email).orElse(null);

            // Tạo Order
            Order order = new Order();
            String source = (String) body.getOrDefault("orderSource", "ONLINE");
            order.setOrderSource(source);
            
            // Nếu là Online thì bắt buộc User, nếu POS thì gán staff
            if ("ONLINE".equals(source)) {
                if (creator == null) throw new RuntimeException("Cần đăng nhập để đặt hàng online.");
                order.setUser(creator);
            } else if ("POS".equals(source) && creator != null) {
                order.setStaff(creator);
            }
            
            order.setNote((String) body.getOrDefault("note", ""));
            order.setStatus((String) body.getOrDefault("status", "PENDING"));

            // Parse orderDetails
            List<Map<String, Object>> details = (List<Map<String, Object>>) body.get("orderDetails");
            List<OrderDetail> orderDetails = new ArrayList<>();
            double total = 0;

            for (Map<String, Object> d : details) {
                Long productId = Long.valueOf(d.get("productId").toString());
                int quantity = Integer.parseInt(d.get("quantity").toString());
                double price = Double.parseDouble(d.get("priceAtTimeOfPurchase").toString());

                Product product = productRepository.findById(productId)
                        .orElseThrow(() -> new RuntimeException("Sản phẩm không tồn tại: " + productId));

                // Kiểm tra tồn kho
                if (product.getStockQuantity() < quantity) {
                    throw new RuntimeException("Sản phẩm '" + product.getName() + "' không đủ tồn kho!");
                }

                // Trừ tồn kho
                product.setStockQuantity(product.getStockQuantity() - quantity);
                productRepository.save(product);

                OrderDetail od = new OrderDetail();
                od.setOrder(order);
                od.setProduct(product);
                od.setQuantity(quantity);
                od.setPriceAtTimeOfPurchase(price);
                orderDetails.add(od);
                total += price * quantity;
            }

            // Xử lý Voucher
            String voucherCode = (String) body.get("voucherCode");
            if (voucherCode != null && !voucherCode.isEmpty()) {
                Voucher v = voucherRepository.findByCodeIgnoreCaseAndIsActiveTrue(voucherCode)
                        .orElseThrow(() -> new RuntimeException("Mã giảm giá không hợp lệ."));
                
                // Rà soát lại điều kiện Voucher (Phòng hờ Client gửi láo)
                if (total < v.getMinOrderAmount()) {
                    throw new RuntimeException("Đơn hàng không đủ giá trị tối thiểu để dùng mã này.");
                }
                if (v.getUsageLimit() != -1 && v.getUsedCount() >= v.getUsageLimit()) {
                    throw new RuntimeException("Mã giảm giá đã hết lượt sử dụng.");
                }

                order.setVoucherCode(v.getCode());
                order.setDiscountAmount(v.getDiscountAmount());
                
                // Trừ tiền
                total = Math.max(0, total - v.getDiscountAmount());
                
                // Tăng số lượt dùng
                v.setUsedCount(v.getUsedCount() + 1);
                voucherRepository.save(v);
            }

            order.setTotalAmount(total);
            order.setOrderDetails(orderDetails);
            Order savedOrder = orderRepository.save(order);

            return ResponseEntity.ok(ApiResponse.<Order>builder()
                    .success(true)
                    .message("Đặt hàng thành công! Cảm ơn bạn đã tin tưởng POLY CAFE ☕")
                    .data(savedOrder)
                    .build());

        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.<Order>builder()
                    .success(false)
                    .message(e.getMessage())
                    .build());
        }
    }

    // USER: Tự hủy đơn hàng
    @PatchMapping("/cancel/{id}")
    public ResponseEntity<ApiResponse<Order>> cancelOrder(
            @RequestHeader("Authorization") String authHeader,
            @PathVariable Long id) {
        try {
            String email = jwtUtils.getUserNameFromJwtToken(authHeader.replace("Bearer ", ""));
            User user = userRepository.findByEmail(email)
                    .orElseThrow(() -> new RuntimeException("Không tìm thấy tài khoản."));
            
            Order cancelledOrder = orderService.cancelOrder(id, user.getId());
            
            return ResponseEntity.ok(ApiResponse.<Order>builder()
                    .success(true)
                    .message("Đã hủy đơn hàng thành công.")
                    .data(cancelledOrder)
                    .build());
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.<Order>builder()
                    .success(false)
                    .message(e.getMessage())
                    .build());
        }
    }

    // STAFF: Xem lịch sử bán hàng POS của cá nhân
    @GetMapping("/my-pos-history")
    public ResponseEntity<ApiResponse<List<Order>>> getMyPosHistory(@RequestHeader("Authorization") String authHeader) {
        try {
            String email = jwtUtils.getUserNameFromJwtToken(authHeader.replace("Bearer ", ""));
            User staff = userRepository.findByEmail(email)
                    .orElseThrow(() -> new RuntimeException("Không tìm thấy tài khoản."));

            List<Order> orders = orderRepository.findByStaffOrderByOrderDateDesc(staff);
            return ResponseEntity.ok(ApiResponse.<List<Order>>builder()
                    .success(true)
                    .data(orders)
                    .build());

        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.<List<Order>>builder()
                    .success(false)
                    .message(e.getMessage())
                    .build());
        }
    }

    // ADMIN: Xem tất cả đơn hàng
    @GetMapping("/admin/all")
    public ResponseEntity<ApiResponse<List<Order>>> getAllOrders() {
        return ResponseEntity.ok(ApiResponse.<List<Order>>builder()
                .success(true).data(orderService.getAllOrders()).build());
    }

    // ADMIN: Cập nhật trạng thái đơn
    @PatchMapping("/admin/{id}/status")
    public ResponseEntity<ApiResponse<Order>> updateStatus(
            @PathVariable Long id, @RequestBody Map<String, String> body) {
        try {
            return ResponseEntity.ok(ApiResponse.<Order>builder()
                    .success(true)
                    .message("Cập nhật trạng thái thành công!")
                    .data(orderService.updateStatus(id, body.get("status")))
                    .build());
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.<Order>builder()
                    .success(false).message(e.getMessage()).build());
        }
    }
}
