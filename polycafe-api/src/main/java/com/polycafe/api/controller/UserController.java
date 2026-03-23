package com.polycafe.api.controller;

import com.polycafe.api.dto.ApiResponse;
import com.polycafe.api.entity.Order;
import com.polycafe.api.entity.User;
import com.polycafe.api.repository.UserRepository;
import com.polycafe.api.security.JwtUtils;
import com.polycafe.api.service.OrderService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/user")
@CrossOrigin(origins = "*")
public class UserController {

    private final UserRepository userRepository;
    private final OrderService orderService;
    private final JwtUtils jwtUtils;

    public UserController(UserRepository userRepository, OrderService orderService, JwtUtils jwtUtils) {
        this.userRepository = userRepository;
        this.orderService = orderService;
        this.jwtUtils = jwtUtils;
    }

    // Lấy thông tin hồ sơ của người dùng đang đăng nhập
    @GetMapping("/profile")
    public ResponseEntity<ApiResponse<User>> getProfile(@RequestHeader("Authorization") String authHeader) {
        try {
            String token = authHeader.replace("Bearer ", "");
            String email = jwtUtils.getUserNameFromJwtToken(token);
            User user = userRepository.findByEmail(email)
                    .orElseThrow(() -> new RuntimeException("Không tìm thấy tài khoản."));
            user.setPassword(null); // Không trả password về client
            return ResponseEntity.ok(ApiResponse.<User>builder().success(true).data(user).build());
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.<User>builder()
                    .success(false).message(e.getMessage()).build());
        }
    }

    // Cập nhật hồ sơ (tên, sdt, địa chỉ)
    @PutMapping("/profile")
    public ResponseEntity<ApiResponse<User>> updateProfile(
            @RequestHeader("Authorization") String authHeader,
            @RequestBody Map<String, String> body) {
        try {
            String token = authHeader.replace("Bearer ", "");
            String email = jwtUtils.getUserNameFromJwtToken(token);
            User user = userRepository.findByEmail(email)
                    .orElseThrow(() -> new RuntimeException("Không tìm thấy tài khoản."));

            if (body.containsKey("fullName") && !body.get("fullName").isBlank())
                user.setFullName(body.get("fullName").trim());
            if (body.containsKey("phone"))
                user.setPhone(body.get("phone").trim());
            if (body.containsKey("address"))
                user.setAddress(body.get("address").trim());
            if (body.containsKey("avatarUrl"))
                user.setAvatarUrl(body.get("avatarUrl"));
            if (body.containsKey("bankName"))
                user.setBankName(body.get("bankName") != null ? body.get("bankName").trim() : null);
            if (body.containsKey("accountNumber"))
                user.setAccountNumber(body.get("accountNumber") != null ? body.get("accountNumber").trim() : null);
            if (body.containsKey("accountName"))
                user.setAccountName(body.get("accountName") != null ? body.get("accountName").trim() : null);

            userRepository.save(user);
            user.setPassword(null);
            return ResponseEntity.ok(ApiResponse.<User>builder()
                    .success(true).message("Cập nhật hồ sơ thành công!").data(user).build());
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.<User>builder()
                    .success(false).message(e.getMessage()).build());
        }
    }

    // Xem lịch sử đơn hàng của người dùng đang đăng nhập
    @GetMapping("/orders")
    public ResponseEntity<ApiResponse<List<Order>>> getMyOrders(
            @RequestHeader("Authorization") String authHeader) {
        try {
            String token = authHeader.replace("Bearer ", "");
            String email = jwtUtils.getUserNameFromJwtToken(token);
            User user = userRepository.findByEmail(email)
                    .orElseThrow(() -> new RuntimeException("Không tìm thấy tài khoản."));
            List<Order> orders = orderService.getOrdersByUser(user.getId());
            return ResponseEntity.ok(ApiResponse.<List<Order>>builder()
                    .success(true).data(orders).build());
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.<List<Order>>builder()
                    .success(false).message(e.getMessage()).build());
        }
    }
}
