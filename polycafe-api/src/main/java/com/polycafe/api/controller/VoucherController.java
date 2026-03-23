package com.polycafe.api.controller;

import com.polycafe.api.entity.Voucher;
import com.polycafe.api.repository.VoucherRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/v1/vouchers")
@CrossOrigin("*")
public class VoucherController {

    @Autowired
    private VoucherRepository voucherRepository;

    @GetMapping("/check/{code}")
    public ResponseEntity<?> checkVoucher(@PathVariable String code, @RequestParam Double orderAmount) {
        Optional<Voucher> voucherOpt = voucherRepository.findByCodeIgnoreCaseAndIsActiveTrue(code);
        
        if (voucherOpt.isEmpty()) {
            return ResponseEntity.ok(new com.polycafe.api.dto.ApiResponse<>(false, "Mã giảm giá không tồn tại hoặc đã bị khóa.", null));
        }

        Voucher v = voucherOpt.get();
        LocalDateTime now = LocalDateTime.now();

        if (now.isBefore(v.getStartDate())) {
            return ResponseEntity.ok(new com.polycafe.api.dto.ApiResponse<>(false, "Mã giảm giá chưa đến thời gian áp dụng.", null));
        }
        if (now.isAfter(v.getEndDate())) {
            return ResponseEntity.ok(new com.polycafe.api.dto.ApiResponse<>(false, "Mã giảm giá đã hết hạn.", null));
        }
        if (v.getUsageLimit() != -1 && v.getUsedCount() >= v.getUsageLimit()) {
            return ResponseEntity.ok(new com.polycafe.api.dto.ApiResponse<>(false, "Mã giảm giá đã hết lượt sử dụng.", null));
        }
        if (orderAmount < v.getMinOrderAmount()) {
            return ResponseEntity.ok(new com.polycafe.api.dto.ApiResponse<>(false, "Đơn hàng tối thiểu " + String.format("%,.0f", v.getMinOrderAmount()) + "đ để dùng mã này.", null));
        }

        return ResponseEntity.ok(new com.polycafe.api.dto.ApiResponse<>(true, "Áp dụng mã thành công!", v));
    }

    // --- ADMIN ---
    @GetMapping("/admin/all")
    @org.springframework.security.access.prepost.PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    public ResponseEntity<?> getAllVouchers() {
        return ResponseEntity.ok(new com.polycafe.api.dto.ApiResponse<>(true, "OK", voucherRepository.findAll()));
    }

    @PostMapping("/admin")
    @org.springframework.security.access.prepost.PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> createVoucher(@RequestBody Voucher voucher) {
        return ResponseEntity.ok(new com.polycafe.api.dto.ApiResponse<>(true, "Tạo thành công", voucherRepository.save(voucher)));
    }

    @PutMapping("/admin/{id}")
    @org.springframework.security.access.prepost.PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> updateVoucher(@PathVariable Long id, @RequestBody Voucher voucher) {
        Voucher existing = voucherRepository.findById(id).orElseThrow();
        existing.setCode(voucher.getCode());
        existing.setDiscountAmount(voucher.getDiscountAmount());
        existing.setMinOrderAmount(voucher.getMinOrderAmount());
        existing.setStartDate(voucher.getStartDate());
        existing.setEndDate(voucher.getEndDate());
        existing.setUsageLimit(voucher.getUsageLimit());
        existing.setIsActive(voucher.getIsActive());
        return ResponseEntity.ok(new com.polycafe.api.dto.ApiResponse<>(true, "Cập nhật thành công", voucherRepository.save(existing)));
    }

    @PatchMapping("/admin/{id}/toggle")
    @org.springframework.security.access.prepost.PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> toggleVoucher(@PathVariable Long id) {
        Voucher v = voucherRepository.findById(id).orElseThrow();
        v.setIsActive(!v.getIsActive());
        return ResponseEntity.ok(new com.polycafe.api.dto.ApiResponse<>(true, "Đã đổi trạng thái", voucherRepository.save(v)));
    }

    @DeleteMapping("/admin/{id}")
    @org.springframework.security.access.prepost.PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> deleteVoucher(@PathVariable Long id) {
        voucherRepository.deleteById(id);
        return ResponseEntity.ok(new com.polycafe.api.dto.ApiResponse<>(true, "Xóa thành công", null));
    }
}
