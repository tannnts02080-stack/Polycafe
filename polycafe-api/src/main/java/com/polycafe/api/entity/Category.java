package com.polycafe.api.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.List;

@Entity
@Table(name = "categories")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class Category {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @JdbcTypeCode(java.sql.Types.NVARCHAR)
    @Column(nullable = false, unique = true, length = 100)
    private String name;

    @JdbcTypeCode(java.sql.Types.NVARCHAR)
    @Column(length = 255)
    private String description;

    @Column(name = "is_active")
    private Boolean isActive = true;
    
    // One Category can have Multiple Products (Không nên Fetch eager tránh N+1)
    @OneToMany(mappedBy = "category")
    @JsonIgnore
    private List<Product> products;

    public Category() {
    }

    public Category(Long id, String name, String description, Boolean isActive) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.isActive = isActive;
        // ignore products eager load for builder
    }

    public static CategoryBuilder builder() {
        return new CategoryBuilder();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Boolean getIsActive() { return isActive; }
    public void setIsActive(Boolean isActive) { this.isActive = isActive; }

    public List<Product> getProducts() { return products; }
    public void setProducts(List<Product> products) { this.products = products; }

    public static class CategoryBuilder {
        private Long id;
        private String name;
        private String description;
        private Boolean isActive = true;

        CategoryBuilder() {}

        public CategoryBuilder id(Long id) { this.id = id; return this; }
        public CategoryBuilder name(String name) { this.name = name; return this; }
        public CategoryBuilder description(String description) { this.description = description; return this; }
        public CategoryBuilder isActive(Boolean isActive) { this.isActive = isActive; return this; }

        public Category build() {
            return new Category(id, name, description, isActive);
        }
    }
}
