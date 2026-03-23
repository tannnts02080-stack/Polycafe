package com.polycafe.api.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.UpdateTimestamp;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import org.hibernate.annotations.ColumnDefault;

import java.time.LocalDateTime;

@Entity
@Table(name = "users")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 100)
    private String email;

    @JdbcTypeCode(java.sql.Types.NVARCHAR)
    @Column(nullable = false, length = 100)
    private String fullName;

    @JsonIgnore
    @Column(nullable = false)
    private String password;

    @Column(length = 20, unique = true)
    private String phone;

    @JdbcTypeCode(java.sql.Types.NVARCHAR)
    @Column(length = 255)
    private String address;

    @Column(length = 500)
    private String avatarUrl;

    @Enumerated(EnumType.STRING)
    @Column(length = 20, nullable = false)
    private Role role = Role.USER;

    private Boolean isActive = true;

    private Double hourlyWage; // Lương theo giờ (VND)

    @ColumnDefault("0")
    @Column(name = "salary_balance")
    private Double salaryBalance = 0.0;

    @JdbcTypeCode(java.sql.Types.NVARCHAR)
    @Column(length = 255)
    private String bankName;

    @Column(length = 50)
    private String accountNumber;

    @JdbcTypeCode(java.sql.Types.NVARCHAR)
    @Column(length = 255)
    private String accountName;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    public User() {
    }

    public User(Long id, String email, String fullName, String password, String phone, String address, String avatarUrl, Role role, Boolean isActive, Double hourlyWage, LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.email = email;
        this.fullName = fullName;
        this.password = password;
        this.phone = phone;
        this.address = address;
        this.avatarUrl = avatarUrl;
        this.role = role;
        this.isActive = isActive;
        this.hourlyWage = hourlyWage;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public static UserBuilder builder() {
        return new UserBuilder();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public Role getRole() { return role; }
    public void setRole(Role role) { this.role = role; }

    public Boolean getIsActive() { return isActive; }
    public void setIsActive(Boolean isActive) { this.isActive = isActive; }

    public String getAvatarUrl() { return avatarUrl; }
    public void setAvatarUrl(String avatarUrl) { this.avatarUrl = avatarUrl; }

    public Double getHourlyWage() { return hourlyWage; }
    public void setHourlyWage(Double hourlyWage) { this.hourlyWage = hourlyWage; }

    public Double getSalaryBalance() { return salaryBalance; }
    public void setSalaryBalance(Double salaryBalance) { this.salaryBalance = salaryBalance; }

    public String getBankName() { return bankName; }
    public void setBankName(String bankName) { this.bankName = bankName; }

    public String getAccountNumber() { return accountNumber; }
    public void setAccountNumber(String accountNumber) { this.accountNumber = accountNumber; }

    public String getAccountName() { return accountName; }
    public void setAccountName(String accountName) { this.accountName = accountName; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    public static class UserBuilder {
        private Long id;
        private String email;
        private String fullName;
        private String password;
        private String phone;
        private String address;
        private String avatarUrl;
        private Role role = Role.USER;
        private Boolean isActive = true;
        private Double hourlyWage;
        private Double salaryBalance = 0.0;
        private String bankName;
        private String accountNumber;
        private String accountName;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;

        UserBuilder() {}

        public UserBuilder id(Long id) { this.id = id; return this; }
        public UserBuilder email(String email) { this.email = email; return this; }
        public UserBuilder fullName(String fullName) { this.fullName = fullName; return this; }
        public UserBuilder password(String password) { this.password = password; return this; }
        public UserBuilder phone(String phone) { this.phone = phone; return this; }
        public UserBuilder address(String address) { this.address = address; return this; }
        public UserBuilder avatarUrl(String avatarUrl) { this.avatarUrl = avatarUrl; return this; }
        public UserBuilder role(Role role) { this.role = role; return this; }
        public UserBuilder isActive(Boolean isActive) { this.isActive = isActive; return this; }
        public UserBuilder hourlyWage(Double hourlyWage) { this.hourlyWage = hourlyWage; return this; }
        public UserBuilder salaryBalance(Double salaryBalance) { this.salaryBalance = salaryBalance; return this; }
        public UserBuilder bankName(String bankName) { this.bankName = bankName; return this; }
        public UserBuilder accountNumber(String accountNumber) { this.accountNumber = accountNumber; return this; }
        public UserBuilder accountName(String accountName) { this.accountName = accountName; return this; }
        public UserBuilder createdAt(LocalDateTime createdAt) { this.createdAt = createdAt; return this; }
        public UserBuilder updatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; return this; }

        public User build() {
            User user = new User(id, email, fullName, password, phone, address, avatarUrl, role, isActive, hourlyWage, createdAt, updatedAt);
            user.setSalaryBalance(this.salaryBalance);
            user.setBankName(this.bankName);
            user.setAccountNumber(this.accountNumber);
            user.setAccountName(this.accountName);
            return user;
        }
    }
}
