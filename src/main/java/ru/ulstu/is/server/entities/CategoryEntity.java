package ru.ulstu.is.server.entities;

public class CategoryEntity extends BaseEntity {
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