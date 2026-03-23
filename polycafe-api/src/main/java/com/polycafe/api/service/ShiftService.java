package com.polycafe.api.service;

import com.polycafe.api.entity.Order;
import com.polycafe.api.entity.Shift;
import com.polycafe.api.entity.User;
import com.polycafe.api.repository.OrderRepository;
import com.polycafe.api.repository.ShiftRepository;
import com.polycafe.api.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.Duration;
import java.util.List;
import java.util.Optional;

@Service
public class ShiftService {

    private final ShiftRepository shiftRepository;
    private final OrderRepository orderRepository;
    private final UserRepository userRepository;
    private final com.polycafe.api.repository.SalaryTransactionRepository salaryTransactionRepository;

    public ShiftService(ShiftRepository shiftRepository, OrderRepository orderRepository, UserRepository userRepository, com.polycafe.api.repository.SalaryTransactionRepository salaryTransactionRepository) {
        this.shiftRepository = shiftRepository;
        this.orderRepository = orderRepository;
        this.userRepository = userRepository;
        this.salaryTransactionRepository = salaryTransactionRepository;
    }

    public Optional<Shift> getCurrentShift(Long userId) {
        User user = userRepository.findById(userId).orElseThrow(() -> new RuntimeException("Không tìm thấy người dùng"));
        return shiftRepository.findByUserAndStatus(user, "OPENING");
    }

    @Transactional
    public Shift openShift(Long userId, Double initialBalance) {
        User user = userRepository.findById(userId).orElseThrow(() -> new RuntimeException("Không tìm thấy người dùng"));
        
        // Kiểm tra xem có ca nào đang mở không
        if (shiftRepository.findByUserAndStatus(user, "OPENING").isPresent()) {
            throw new RuntimeException("Bạn đang có một ca làm việc chưa đóng!");
        }

        Shift shift = Shift.builder()
                .user(user)
                .initialBalance(initialBalance)
                .status("OPENING")
                .build();

        return shiftRepository.save(shift);
    }

    @Transactional
    public Shift closeShift(Long userId, Double finalBalance) {
        User user = userRepository.findById(userId).orElseThrow(() -> new RuntimeException("Không tìm thấy người dùng"));
        Shift shift = shiftRepository.findByUserAndStatus(user, "OPENING")
                .orElseThrow(() -> new RuntimeException("Không tìm thấy ca làm việc đang mở"));

        // Tính toán doanh thu trong ca (Các đơn hàng của chính nhân viên này trong khoảng thời gian ca)
        List<Order> orders = orderRepository.findByStaffAndTimeRange(userId, shift.getStartTime(), LocalDateTime.now());
        
        Double totalRevenue = orders.stream()
                .filter(o -> !"CANCELLED".equals(o.getStatus()))
                .mapToDouble(Order::getTotalAmount)
                .sum();

        shift.setEndTime(LocalDateTime.now());
        shift.setFinalBalance(finalBalance);
        shift.setTotalRevenue(totalRevenue);
        shift.setStatus("CLOSED");

        // Tự động chấm công & tính lương
        Duration duration = Duration.between(shift.getStartTime(), shift.getEndTime());
        // Chuyển đổi ra giờ (có thể có số lẻ ví dụ: 4.5 giờ)
        double hours = (double) duration.toMinutes() / 60.0;
        // Làm tròn đến 2 chữ số thập phân
        hours = Math.round(hours * 100.0) / 100.0;
        shift.setHoursWorked(hours);

        // Lấy lương mức lương của User, nếu có thì nhân lên, không thì bằng 0
        if (user.getHourlyWage() != null) {
            double salary = hours * user.getHourlyWage();
            double penalty = shift.getPenaltyAmount() != null ? shift.getPenaltyAmount() : 0.0;
            double finalSalary = salary - penalty;
            shift.setCalculatedSalary(Math.max(0.0, Math.round(finalSalary * 100.0) / 100.0));

            // Cập nhật ví lương nhân viên
            if (shift.getCalculatedSalary() > 0) {
                user.setSalaryBalance(user.getSalaryBalance() + shift.getCalculatedSalary());
                userRepository.save(user);

                // Ghi nhận giao dịch lương ca
                com.polycafe.api.entity.SalaryTransaction tx = new com.polycafe.api.entity.SalaryTransaction();
                tx.setUser(user);
                tx.setAmount(shift.getCalculatedSalary());
                tx.setType("SHIFT_SALARY");
                tx.setStatus("COMPLETED");
                tx.setNote("Lương ca làm việc " + shift.getStartTime().toLocalDate().toString() + " (" + hours + " giờ)");
                salaryTransactionRepository.save(tx);
            }
        } else {
            shift.setCalculatedSalary(0.0);
        }

        return shiftRepository.save(shift);
    }

    public List<Shift> getAllShifts() {
        return shiftRepository.findAllByOrderByStartTimeDesc();
    }

    public List<Shift> getMyShifts(Long userId) {
        User user = userRepository.findById(userId).orElseThrow(() -> new RuntimeException("Không tìm thấy người dùng"));
        return shiftRepository.findByUserOrderByStartTimeDesc(user);
    }

    @Transactional
    public Shift applyPenalty(Long shiftId, Double penaltyAmount, String penaltyReason) {
        Shift shift = shiftRepository.findById(shiftId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy ca làm việc"));

        shift.setPenaltyAmount(penaltyAmount);
        shift.setPenaltyReason(penaltyReason);

        // Tính lại lương nếu ca đã có lương (Đã đóng)
        if ("CLOSED".equals(shift.getStatus()) && shift.getHoursWorked() != null && shift.getUser().getHourlyWage() != null) {
            double salary = shift.getHoursWorked() * shift.getUser().getHourlyWage();
            double oldFinalSalary = shift.getCalculatedSalary();
            
            double newFinalSalary = salary - (penaltyAmount != null ? penaltyAmount : 0.0);
            shift.setCalculatedSalary(Math.max(0.0, Math.round(newFinalSalary * 100.0) / 100.0));

            // Trừ lại ví lương nhân viên (nếu thay đổi)
            double diff = oldFinalSalary - shift.getCalculatedSalary();
            if (diff > 0) {
                User user = shift.getUser();
                user.setSalaryBalance(user.getSalaryBalance() - diff);
                userRepository.save(user);

                // Ghi nhận trừ tiền
                com.polycafe.api.entity.SalaryTransaction tx = new com.polycafe.api.entity.SalaryTransaction();
                tx.setUser(user);
                tx.setAmount(diff);
                tx.setType("DEDUCTION");
                tx.setStatus("COMPLETED");
                tx.setNote("Bổ sung phạt ca làm việc " + shift.getStartTime().toLocalDate().toString() + ": " + penaltyReason);
                salaryTransactionRepository.save(tx);
            }
        }

        return shiftRepository.save(shift);
    }

    public List<Order> getShiftOrders(Long shiftId) {
        Shift shift = shiftRepository.findById(shiftId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy ca làm việc"));
        return orderRepository.findByStaffAndTimeRange(shift.getUser().getId(), shift.getStartTime(), shift.getEndTime());
    }
}
