package com.polycafe.api.controller;

import com.polycafe.api.dto.ApiResponse;
import com.polycafe.api.entity.Shift;
import com.polycafe.api.security.CustomUserDetails;
import com.polycafe.api.service.ShiftService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.List;

@RestController
@RequestMapping("/api/v1/shifts")
@CrossOrigin(origins = "*")
public class ShiftController {

    private final ShiftService shiftService;

    public ShiftController(ShiftService shiftService) {
        this.shiftService = shiftService;
    }

    @GetMapping("/current")
    public ResponseEntity<ApiResponse<Shift>> getCurrentShift(@AuthenticationPrincipal CustomUserDetails userDetails) {
        return shiftService.getCurrentShift(userDetails.getId())
                .map(shift -> ResponseEntity.ok(ApiResponse.<Shift>builder().success(true).data(shift).build()))
                .orElse(ResponseEntity.ok(ApiResponse.<Shift>builder().success(false).message("Không có ca đang mở").build()));
    }

    @PostMapping("/open")
    public ResponseEntity<ApiResponse<Shift>> openShift(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @RequestBody Map<String, Double> request) {
        try {
            Double initialBalance = request.getOrDefault("initialBalance", 0.0);
            Shift shift = shiftService.openShift(userDetails.getId(), initialBalance);
            return ResponseEntity.ok(ApiResponse.<Shift>builder().success(true).message("Mở ca thành công!").data(shift).build());
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.<Shift>builder().success(false).message(e.getMessage()).build());
        }
    }

    @PostMapping("/close")
    public ResponseEntity<ApiResponse<Shift>> closeShift(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @RequestBody Map<String, Double> request) {
        try {
            Double finalBalance = request.getOrDefault("finalBalance", 0.0);
            Shift shift = shiftService.closeShift(userDetails.getId(), finalBalance);
            return ResponseEntity.ok(ApiResponse.<Shift>builder().success(true).message("Đóng ca thành công!").data(shift).build());
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.<Shift>builder().success(false).message(e.getMessage()).build());
        }
    }

    @GetMapping("/all")
    public ResponseEntity<ApiResponse<List<Shift>>> getAllShifts() {
        try {
            List<Shift> shifts = shiftService.getAllShifts();
            return ResponseEntity.ok(ApiResponse.<List<Shift>>builder().success(true).data(shifts).build());
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.<List<Shift>>builder().success(false).message(e.getMessage()).build());
        }
    }

    @GetMapping("/my-shifts")
    public ResponseEntity<ApiResponse<List<Shift>>> getMyShifts(@AuthenticationPrincipal CustomUserDetails userDetails) {
        try {
            List<Shift> shifts = shiftService.getMyShifts(userDetails.getId());
            return ResponseEntity.ok(ApiResponse.<List<Shift>>builder().success(true).data(shifts).build());
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.<List<Shift>>builder().success(false).message(e.getMessage()).build());
        }
    }

    @PatchMapping("/admin/{id}/penalty")
    public ResponseEntity<ApiResponse<Shift>> applyPenalty(
            @PathVariable Long id,
            @RequestBody Map<String, Object> request) {
        try {
            Double penaltyAmount = null;
            if (request.containsKey("penaltyAmount") && request.get("penaltyAmount") != null) {
                penaltyAmount = Double.valueOf(request.get("penaltyAmount").toString());
            }
            String penaltyReason = (String) request.get("penaltyReason");
            
            Shift shift = shiftService.applyPenalty(id, penaltyAmount, penaltyReason);
            return ResponseEntity.ok(ApiResponse.<Shift>builder().success(true).message("Đã cập nhật tiền phạt thành công!").data(shift).build());
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.<Shift>builder().success(false).message(e.getMessage()).build());
        }
    }

    @GetMapping("/admin/{id}/orders")
    public ResponseEntity<ApiResponse<List<com.polycafe.api.entity.Order>>> getShiftOrders(@PathVariable Long id) {
        try {
            List<com.polycafe.api.entity.Order> orders = shiftService.getShiftOrders(id);
            return ResponseEntity.ok(ApiResponse.<List<com.polycafe.api.entity.Order>>builder().success(true).data(orders).build());
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.<List<com.polycafe.api.entity.Order>>builder().success(false).message(e.getMessage()).build());
        }
    }
}
