package com.polycafe.api.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "orders")
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Many Orders belong to One User (Customer)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = true)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "staff_id", nullable = true)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private User staff;

    @Column(nullable = false)
    private Double totalAmount;

    @Column(columnDefinition = "NVARCHAR(500)")
    private String note;

    @Column(length = 50, nullable = false)
    private String status = "PENDING"; // PENDING, COOKING, READY, DONE, CANCELLED

    private String voucherCode;

    private Double discountAmount = 0.0;

    @Column(length = 20, nullable = false)
    private String orderSource = "ONLINE"; // ONLINE, POS

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime orderDate;

    @UpdateTimestamp
    private LocalDateTime updatedAt;
    
    // One Order has Many OrderDetails
    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL)
    private List<OrderDetail> orderDetails;

    public Order() {
    }

    public Order(Long id, User user, User staff, Double totalAmount, String note, String status, String voucherCode, Double discountAmount, String orderSource, LocalDateTime orderDate, LocalDateTime updatedAt, List<OrderDetail> orderDetails) {
        this.id = id;
        this.user = user;
        this.staff = staff;
        this.totalAmount = totalAmount;
        this.note = note;
        this.status = status;
        this.voucherCode = voucherCode;
        this.discountAmount = discountAmount;
        this.orderSource = orderSource;
        this.orderDate = orderDate;
        this.updatedAt = updatedAt;
        this.orderDetails = orderDetails;
    }

    public static OrderBuilder builder() {
        return new OrderBuilder();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    public User getStaff() { return staff; }
    public void setStaff(User staff) { this.staff = staff; }

    public Double getTotalAmount() { return totalAmount; }
    public void setTotalAmount(Double totalAmount) { this.totalAmount = totalAmount; }

    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getOrderSource() { return orderSource; }
    public void setOrderSource(String orderSource) { this.orderSource = orderSource; }

    public LocalDateTime getOrderDate() { return orderDate; }
    public void setOrderDate(LocalDateTime orderDate) { this.orderDate = orderDate; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    public List<OrderDetail> getOrderDetails() { return orderDetails; }
    public void setOrderDetails(List<OrderDetail> orderDetails) { this.orderDetails = orderDetails; }

    public String getVoucherCode() { return voucherCode; }
    public void setVoucherCode(String voucherCode) { this.voucherCode = voucherCode; }

    public String getStatusDescription() {
        return switch (status) {
            case "PENDING" -> "Chờ xử lý";
            case "COOKING" -> "Đang pha";
            case "READY" -> "Chờ lấy";
            case "DONE" -> "Xong";
            case "CANCELLED" -> "Đã hủy";
            default -> status;
        };
    }

    public Double getDiscountAmount() { return discountAmount; }
    public void setDiscountAmount(Double discountAmount) { this.discountAmount = discountAmount; }

    public static class OrderBuilder {
        private Long id;
        private User user;
        private User staff;
        private Double totalAmount;
        private String note;
        private String status = "PENDING";
        private String voucherCode;
        private Double discountAmount = 0.0;
        private String orderSource = "ONLINE";
        private LocalDateTime orderDate;
        private LocalDateTime updatedAt;
        private List<OrderDetail> orderDetails;

        OrderBuilder() {}

        public OrderBuilder id(Long id) { this.id = id; return this; }
        public OrderBuilder user(User user) { this.user = user; return this; }
        public OrderBuilder staff(User staff) { this.staff = staff; return this; }
        public OrderBuilder totalAmount(Double totalAmount) { this.totalAmount = totalAmount; return this; }
        public OrderBuilder note(String note) { this.note = note; return this; }
        public OrderBuilder status(String status) { this.status = status; return this; }
        public OrderBuilder voucherCode(String voucherCode) { this.voucherCode = voucherCode; return this; }
        public OrderBuilder discountAmount(Double discountAmount) { this.discountAmount = discountAmount; return this; }
        public OrderBuilder orderSource(String orderSource) { this.orderSource = orderSource; return this; }
        public OrderBuilder orderDate(LocalDateTime orderDate) { this.orderDate = orderDate; return this; }
        public OrderBuilder updatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; return this; }
        public OrderBuilder orderDetails(List<OrderDetail> orderDetails) { this.orderDetails = orderDetails; return this; }

        public Order build() {
            return new Order(id, user, staff, totalAmount, note, status, voucherCode, discountAmount, orderSource, orderDate, updatedAt, orderDetails);
        }
    }
}
