package com.polycafe.api.controller;

import com.polycafe.api.dto.ApiResponse;
import com.polycafe.api.dto.request.LoginRequest;
import com.polycafe.api.dto.request.RegisterRequest;
import com.polycafe.api.dto.request.ResetPasswordRequest;
import com.polycafe.api.dto.response.AuthResponse;
import com.polycafe.api.service.AuthService;
import jakarta.validation.Valid;

import com.polycafe.api.dto.request.OtpRequest;
import com.polycafe.api.service.EmailService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;

@RestController
@RequestMapping("/api/v1/auth")
@CrossOrigin(origins = "*")
public class AuthController {

    // Lưu trữ tạm thời OTP ở Memroy (Sử dụng ConcurrentHashMap cho an toàn Thread)
    // Cấu trúc: [Email] -> [Mã OTP] phục vụ Đăng Ký
    private final ConcurrentHashMap<String, String> otpStorage = new ConcurrentHashMap<>();
    
    // Cấu trúc: [Email] -> [Mã OTP] phục vụ Quên Mật Khẩu
    private final ConcurrentHashMap<String, String> forgotPasswordOtpStorage = new ConcurrentHashMap<>();

    private final AuthService authService;
    private final EmailService emailService;

    public AuthController(AuthService authService, EmailService emailService) {
        this.authService = authService;
        this.emailService = emailService;
    }

    @PostMapping("/otp/send")
    public ResponseEntity<ApiResponse<String>> sendOtp(@Valid @RequestBody OtpRequest request) {
        try {
            // Sinh mã OTP 6 số ngẫu nhiên
            String optCode = String.format("%06d", new Random().nextInt(999999));
            
            // Lưu vào kho chứa
            otpStorage.put(request.getEmail(), optCode);
            
            // Gửi đi
            emailService.sendOtpEmail(request.getEmail(), optCode);

            return ResponseEntity.ok(ApiResponse.<String>builder()
                    .success(true)
                    .message("Mã xác thực đã được gửi đến email của bạn.")
                    .build());
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(
                    ApiResponse.<String>builder()
                            .success(false)
                            .message("Lỗi khi gửi OTP: " + e.getMessage())
                            .build()
            );
        }
    }

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<AuthResponse>> register(
        @RequestParam(required = false) String otp, 
        @Valid @RequestBody RegisterRequest request) {
        try {
            // Kiểm tra mã OTP
            if (otp == null || otp.isEmpty()) {
                throw new RuntimeException("Vui lòng nhập Mã Xác thực OTP.");
            }
            
            String cacheOtp = otpStorage.get(request.getEmail());
            if (cacheOtp == null || !cacheOtp.equals(otp)) {
                throw new RuntimeException("Mã OTP không chính xác hoặc đã hết hạn.");
            }

            AuthResponse res = authService.register(request);
            
            // Đăng ký xong là xóa OTP thừa ngay
            otpStorage.remove(request.getEmail());
            
            return ResponseEntity.ok(ApiResponse.<AuthResponse>builder()
                    .success(true)
                    .message("User registered successfully")
                    .data(res)
                    .build());
                    
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(
                    ApiResponse.<AuthResponse>builder()
                            .success(false)
                            .message(e.getMessage())
                            .build()
            );
        }
    }

    @PostMapping("/forgot-password/send")
    public ResponseEntity<ApiResponse<String>> sendForgotPasswordOtp(@Valid @RequestBody OtpRequest request) {
        try {
            // Kiểm tra email tồn tại (Sử dụng hàm có sẵn của AuthService)
            boolean exists = authService.checkEmailExists(request.getEmail());
            if (!exists) {
                throw new RuntimeException("Email không tồn tại trong hệ thống.");
            }

            // Sinh mã OTP 6 số ngẫu nhiên
            String optCode = String.format("%06d", new Random().nextInt(999999));
            
            // Lưu vào kho chứa
            forgotPasswordOtpStorage.put(request.getEmail(), optCode);
            
            // Gửi đi
            emailService.sendOtpEmail(request.getEmail(), optCode);

            return ResponseEntity.ok(ApiResponse.<String>builder()
                    .success(true)
                    .message("Mã khôi phục mật khẩu đã được gửi đến email của bạn.")
                    .build());
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(
                    ApiResponse.<String>builder()
                            .success(false)
                            .message("Lỗi khi gửi OTP: " + e.getMessage())
                            .build()
            );
        }
    }

    @PostMapping("/forgot-password/reset")
    public ResponseEntity<ApiResponse<String>> resetPassword(@Valid @RequestBody ResetPasswordRequest request) {
        try {
            if (request.getNewPassword() == null || request.getNewPassword().length() < 6) {
                throw new RuntimeException("Vui lòng nhập Mật khẩu mới hợp lệ (ít nhất 6 ký tự).");
            }
            
            String cacheOtp = forgotPasswordOtpStorage.get(request.getEmail());
            if (cacheOtp == null || !cacheOtp.equals(request.getOtp())) {
                throw new RuntimeException("Mã OTP không chính xác hoặc đã hết hạn.");
            }

            // Gọi AuthService để đổi pass
            authService.resetPassword(request.getEmail(), request.getNewPassword());
            
            // Đổi xong xóa Cache ngay
            forgotPasswordOtpStorage.remove(request.getEmail());
            
            return ResponseEntity.ok(ApiResponse.<String>builder()
                    .success(true)
                    .message("Khôi phục mật khẩu thành công. Bạn có thể đăng nhập ngay.")
                    .build());
                    
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(
                    ApiResponse.<String>builder()
                            .success(false)
                            .message(e.getMessage())
                            .build()
            );
        }
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResponse>> login(@Valid @RequestBody LoginRequest request) {
        try {
            AuthResponse res = authService.login(request);
            
            return ResponseEntity.ok(ApiResponse.<AuthResponse>builder()
                    .success(true)
                    .message("Login successful")
                    .data(res)
                    .build());
        } catch (Exception e) {
            return ResponseEntity.status(401).body(
                    ApiResponse.<AuthResponse>builder()
                            .success(false)
                            .message(e.getMessage() != null ? e.getMessage() : "Invalid email or password")
                            .build()
            );
        }
    }
}
