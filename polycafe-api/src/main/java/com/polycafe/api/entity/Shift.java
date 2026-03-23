package com.polycafe.api.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "shifts")
public class Shift {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @CreationTimestamp
    private LocalDateTime startTime;

    private LocalDateTime endTime;

    private Double initialBalance; // Tiền mặt đầu ca

    private Double finalBalance;   // Tiền mặt cuối ca (khi đóng ca)

    private Double totalRevenue;   // Tổng doanh thu trong ca (tự tính từ orders)

    @Column(length = 20)
    private String status; // OPENING, CLOSED

    private Double hoursWorked; // Số giờ làm việc thực tế

    private Double calculatedSalary; // Tiền lương ca làm việc (VND)

    private Double penaltyAmount; // Số tiền phạt trong ca

    @Column(columnDefinition = "NVARCHAR(500)")
    private String penaltyReason; // Lý do phạt

    public Shift() {
    }

    public Shift(Long id, User user, LocalDateTime startTime, LocalDateTime endTime, Double initialBalance, Double finalBalance, Double totalRevenue, String status, Double hoursWorked, Double calculatedSalary, Double penaltyAmount, String penaltyReason) {
        this.id = id;
        this.user = user;
        this.startTime = startTime;
        this.endTime = endTime;
        this.initialBalance = initialBalance;
        this.finalBalance = finalBalance;
        this.totalRevenue = totalRevenue;
        this.status = status;
        this.hoursWorked = hoursWorked;
        this.calculatedSalary = calculatedSalary;
        this.penaltyAmount = penaltyAmount;
        this.penaltyReason = penaltyReason;
    }

    public static ShiftBuilder builder() {
        return new ShiftBuilder();
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    public LocalDateTime getStartTime() { return startTime; }
    public void setStartTime(LocalDateTime startTime) { this.startTime = startTime; }

    public LocalDateTime getEndTime() { return endTime; }
    public void setEndTime(LocalDateTime endTime) { this.endTime = endTime; }

    public Double getInitialBalance() { return initialBalance; }
    public void setInitialBalance(Double initialBalance) { this.initialBalance = initialBalance; }

    public Double getFinalBalance() { return finalBalance; }
    public void setFinalBalance(Double finalBalance) { this.finalBalance = finalBalance; }

    public Double getTotalRevenue() { return totalRevenue; }
    public void setTotalRevenue(Double totalRevenue) { this.totalRevenue = totalRevenue; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Double getHoursWorked() { return hoursWorked; }
    public void setHoursWorked(Double hoursWorked) { this.hoursWorked = hoursWorked; }

    public Double getCalculatedSalary() { return calculatedSalary; }
    public void setCalculatedSalary(Double calculatedSalary) { this.calculatedSalary = calculatedSalary; }

    public Double getPenaltyAmount() { return penaltyAmount; }
    public void setPenaltyAmount(Double penaltyAmount) { this.penaltyAmount = penaltyAmount; }

    public String getPenaltyReason() { return penaltyReason; }
    public void setPenaltyReason(String penaltyReason) { this.penaltyReason = penaltyReason; }

    // Manual Builder Class
    public static class ShiftBuilder {
        private Long id;
        private User user;
        private LocalDateTime startTime;
        private LocalDateTime endTime;
        private Double initialBalance;
        private Double finalBalance;
        private Double totalRevenue;
        private String status;
        private Double hoursWorked;
        private Double calculatedSalary;
        private Double penaltyAmount;
        private String penaltyReason;

        ShiftBuilder() {}

        public ShiftBuilder id(Long id) { this.id = id; return this; }
        public ShiftBuilder user(User user) { this.user = user; return this; }
        public ShiftBuilder startTime(LocalDateTime startTime) { this.startTime = startTime; return this; }
        public ShiftBuilder endTime(LocalDateTime endTime) { this.endTime = endTime; return this; }
        public ShiftBuilder initialBalance(Double initialBalance) { this.initialBalance = initialBalance; return this; }
        public ShiftBuilder finalBalance(Double finalBalance) { this.finalBalance = finalBalance; return this; }
        public ShiftBuilder totalRevenue(Double totalRevenue) { this.totalRevenue = totalRevenue; return this; }
        public ShiftBuilder status(String status) { this.status = status; return this; }
        public ShiftBuilder hoursWorked(Double hoursWorked) { this.hoursWorked = hoursWorked; return this; }
        public ShiftBuilder calculatedSalary(Double calculatedSalary) { this.calculatedSalary = calculatedSalary; return this; }
        public ShiftBuilder penaltyAmount(Double penaltyAmount) { this.penaltyAmount = penaltyAmount; return this; }
        public ShiftBuilder penaltyReason(String penaltyReason) { this.penaltyReason = penaltyReason; return this; }

        public Shift build() {
            return new Shift(id, user, startTime, endTime, initialBalance, finalBalance, totalRevenue, status, hoursWorked, calculatedSalary, penaltyAmount, penaltyReason);
        }
    }
}
