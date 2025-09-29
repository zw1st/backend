package ru.ulstu.is.server.entities;

public class BrandEntity extends BaseEntity {
    private String name;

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
}
