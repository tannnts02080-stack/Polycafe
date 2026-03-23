package com.polycafe.api.controller;

import com.polycafe.api.dto.ApiResponse;
import com.polycafe.api.entity.SalaryTransaction;
import com.polycafe.api.entity.User;
import com.polycafe.api.repository.UserRepository;
import com.polycafe.api.security.JwtUtils;
import com.polycafe.api.service.PayrollService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/payroll")
@CrossOrigin("*")
public class PayrollController {

    private final PayrollService payrollService;
    private final JwtUtils jwtUtils;
    private final UserRepository userRepository;

    public PayrollController(PayrollService payrollService, JwtUtils jwtUtils, UserRepository userRepository) {
        this.payrollService = payrollService;
        this.jwtUtils = jwtUtils;
        this.userRepository = userRepository;
    }

    private User getUserFromToken(String authHeader) {
        String token = authHeader.replace("Bearer ", "");
        String email = jwtUtils.getUserNameFromJwtToken(token);
        return userRepository.findByEmail(email).orElseThrow(() -> new RuntimeException("Unauthorized"));
    }

    // --- STAFF ENDPOINTS ---
    
    @PostMapping("/withdraw")
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    public ResponseEntity<?> requestWithdrawal(@RequestHeader("Authorization") String token, @RequestBody Map<String, Object> payload) {
        try {
            User user = getUserFromToken(token);
            Double amount = Double.parseDouble(payload.get("amount").toString());
            String bankName = (String) payload.getOrDefault("bankName", "");
            String accountNumber = (String) payload.getOrDefault("accountNumber", "");
            String accountName = (String) payload.getOrDefault("accountName", "");
            String note = (String) payload.getOrDefault("note", "");
            
            SalaryTransaction tx = payrollService.requestWithdrawal(user.getId(), amount, bankName, accountNumber, accountName, note);
            return ResponseEntity.ok(new ApiResponse<>(true, "Tạo lệnh rút tiền thành công", tx));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new ApiResponse<>(false, e.getMessage(), null));
        }
    }

    @GetMapping("/withdraw/my")
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    public ResponseEntity<?> getMyHistory(@RequestHeader("Authorization") String token) {
        try {
            User user = getUserFromToken(token);
            return ResponseEntity.ok(new ApiResponse<>(true, "OK", payrollService.getMyHistory(user.getId())));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new ApiResponse<>(false, e.getMessage(), null));
        }
    }

    // --- ADMIN ENDPOINTS ---

    @GetMapping("/admin/all")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> getAllTransactions() {
        return ResponseEntity.ok(new ApiResponse<>(true, "OK", payrollService.getAllTransactions()));
    }

    @PostMapping("/admin/{id}/approve")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> approveWithdrawal(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(new ApiResponse<>(true, "Đã duyệt lệnh rút", payrollService.approveWithdrawal(id)));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new ApiResponse<>(false, e.getMessage(), null));
        }
    }

    @PostMapping("/admin/{id}/reject")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> rejectWithdrawal(@PathVariable Long id, @RequestBody Map<String, String> payload) {
        try {
            String reason = payload.getOrDefault("reason", "Không có lý do");
            return ResponseEntity.ok(new ApiResponse<>(true, "Đã từ chối lệnh rút và hoàn tiền", payrollService.rejectWithdrawal(id, reason)));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new ApiResponse<>(false, e.getMessage(), null));
        }
    }

    @PostMapping("/admin/manual")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> manualAdjustment(@RequestBody Map<String, Object> payload) {
        try {
            Long userId = Long.valueOf(payload.get("userId").toString());
            Double amount = Double.parseDouble(payload.get("amount").toString());
            String type = (String) payload.get("type"); // PAYMENT, DEDUCTION, BONUS
            String note = (String) payload.getOrDefault("note", "");
            
            SalaryTransaction tx = payrollService.manualAdjustment(userId, amount, type, note);
            return ResponseEntity.ok(new ApiResponse<>(true, "Lập phiếu thành công", tx));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new ApiResponse<>(false, e.getMessage(), null));
        }
    }
}
