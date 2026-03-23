package com.polycafe.api.entity;

import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@Entity
@Table(name = "order_details")
public class OrderDetail {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private Product product;

    @Column(nullable = false)
    private Integer quantity;

    @Column(nullable = false)
    private Double priceAtTimeOfPurchase; // Lưu giá lịch sử lúc mua, tránh đổi giá Product làm hỏng Order cũ

    public OrderDetail() {
    }

    public OrderDetail(Long id, Order order, Product product, Integer quantity, Double priceAtTimeOfPurchase) {
        this.id = id;
        this.order = order;
        this.product = product;
        this.quantity = quantity;
        this.priceAtTimeOfPurchase = priceAtTimeOfPurchase;
    }

    public static OrderDetailBuilder builder() {
        return new OrderDetailBuilder();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Order getOrder() { return order; }
    public void setOrder(Order order) { this.order = order; }

    public Product getProduct() { return product; }
    public void setProduct(Product product) { this.product = product; }

    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }

    public Double getPriceAtTimeOfPurchase() { return priceAtTimeOfPurchase; }
    public void setPriceAtTimeOfPurchase(Double priceAtTimeOfPurchase) { this.priceAtTimeOfPurchase = priceAtTimeOfPurchase; }

    public static class OrderDetailBuilder {
        private Long id;
        private Order order;
        private Product product;
        private Integer quantity;
        private Double priceAtTimeOfPurchase;

        OrderDetailBuilder() {}

        public OrderDetailBuilder id(Long id) { this.id = id; return this; }
        public OrderDetailBuilder order(Order order) { this.order = order; return this; }
        public OrderDetailBuilder product(Product product) { this.product = product; return this; }
        public OrderDetailBuilder quantity(Integer quantity) { this.quantity = quantity; return this; }
        public OrderDetailBuilder priceAtTimeOfPurchase(Double priceAtTimeOfPurchase) { this.priceAtTimeOfPurchase = priceAtTimeOfPurchase; return this; }

        public OrderDetail build() {
            return new OrderDetail(id, order, product, quantity, priceAtTimeOfPurchase);
        }
    }
}
