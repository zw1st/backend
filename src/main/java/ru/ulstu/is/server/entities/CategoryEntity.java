package ru.ulstu.is.server.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

@Entity
@Table(name = "categories")
public class CategoryEntity extends BaseEntity {
    @Column(nullable = false, name = "name")
    private String name;

    public void setName(String name) {
        this.name = name;
    }

    public CategoryEntity() {
        super();
    }

    public CategoryEntity(String name) {
        this();
        this.name = name;
    }

    public String getName() {
        return name;
    }
}