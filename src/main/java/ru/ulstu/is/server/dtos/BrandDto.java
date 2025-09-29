package ru.ulstu.is.server.dtos;

public class BrandDto {
    private String id;
    private String name;

    public BrandDto(String id, String name) {
        this.id = id;
        this.name = name;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

}