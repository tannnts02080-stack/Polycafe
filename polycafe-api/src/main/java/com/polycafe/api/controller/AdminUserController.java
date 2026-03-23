package com.polycafe.api.controller;

import com.polycafe.api.dto.ApiResponse;
import com.polycafe.api.entity.Role;
import com.polycafe.api.entity.User;
import com.polycafe.api.repository.UserRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/users/admin")
@CrossOrigin(origins = "*")
public class AdminUserController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AdminUserController(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // Lấy danh sách nhân sự (ADMIN & STAFF)
    @GetMapping("/staff")
    public ResponseEntity<ApiResponse<List<User>>> getStaffList() {
        List<User> staff = userRepository.findByRoleIn(Arrays.asList(Role.ADMIN, Role.STAFF));
        return ResponseEntity.ok(ApiResponse.<List<User>>builder()
                .success(true)
                .data(staff)
                .build());
    }

    // Lấy danh sách thành viên (USER)
    @GetMapping("/members")
    public ResponseEntity<ApiResponse<List<User>>> getMemberList() {
        List<User> members = userRepository.findByRole(Role.USER);
        return ResponseEntity.ok(ApiResponse.<List<User>>builder()
                .success(true)
                .data(members)
                .build());
    }

    // ADMIN thêm nhân viên mới
    @PostMapping("/staff")
    public ResponseEntity<ApiResponse<User>> addStaff(@RequestBody User user) {
        try {
            if (userRepository.existsByEmail(user.getEmail())) {
                throw new RuntimeException("Email đã tồn tại trong hệ thống.");
            }
            user.setPassword(passwordEncoder.encode("123456@")); // Mật khẩu mặc định mới
            user.setRole(Role.STAFF);
            user.setIsActive(true);
            User saved = userRepository.save(user);
            return ResponseEntity.ok(ApiResponse.<User>builder()
                    .success(true)
                    .message("Đã thêm nhân viên thành công. Mật khẩu mặc định: 123456@")
                    .data(saved)
                    .build());
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.<User>builder()
                    .success(false)
                    .message(e.getMessage())
                    .build());
        }
    }

    // Cập nhật trạng thái Active/Inactive
    @PatchMapping("/{id}/status")
    public ResponseEntity<ApiResponse<User>> toggleStatus(@PathVariable Long id, @RequestBody Map<String, Boolean> body) {
        try {
            User user = userRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Không tìm thấy người dùng."));
            user.setIsActive(body.get("isActive"));
            userRepository.save(user);
            return ResponseEntity.ok(ApiResponse.<User>builder()
                    .success(true)
                    .message("Đã cập nhật trạng thái người dùng.")
                    .data(user)
                    .build());
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.<User>builder()
                    .success(false)
                    .message(e.getMessage())
                    .build());
        }
    }

    // Lập lương theo giờ cho nhân viên
    @PatchMapping("/{id}/wage")
    public ResponseEntity<ApiResponse<User>> updateHourlyWage(@PathVariable Long id, @RequestBody Map<String, Double> body) {
        try {
            User user = userRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Không tìm thấy người dùng."));
            user.setHourlyWage(body.get("hourlyWage"));
            userRepository.save(user);
            return ResponseEntity.ok(ApiResponse.<User>builder()
                    .success(true)
                    .message("Đã cập nhật mức lương theo giờ thành công.")
                    .data(user)
                    .build());
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.<User>builder()
                    .success(false)
                    .message(e.getMessage())
                    .build());
        }
    }

    // Xóa người dùng
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<String>> deleteUser(@PathVariable Long id) {
        try {
            userRepository.deleteById(id);
            return ResponseEntity.ok(ApiResponse.<String>builder()
                    .success(true)
                    .message("Đã xóa người dùng thành công.")
                    .build());
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.<String>builder()
                    .success(false)
                    .message("Lỗi khi xóa: " + e.getMessage())
                    .build());
        }
    }
}
