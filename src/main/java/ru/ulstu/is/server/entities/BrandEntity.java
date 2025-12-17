package ru.ulstu.is.server.entities;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

@Entity
@Table(name = "brands")
public class BrandEntity extends BaseEntity {
    @Column(nullable = false, name = "name")
    private String name;

    @OneToMany(mappedBy = "brand", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    private List<ProductEntity> products = new ArrayList<>();

    public BrandEntity() {
        super();
    }

    public BrandEntity(String name) {
        this();
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void addToProducts(ProductEntity productEntity) {
        products.add(productEntity);
        productEntity.setBrand(this);
    }

    public List<ProductEntity> getProducts() {
        return products;
    }

    public void deleteFromProducts(ProductEntity productEntity) {
        products.remove(productEntity);
    }
}
