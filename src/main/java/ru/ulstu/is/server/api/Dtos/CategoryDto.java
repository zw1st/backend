package ru.ulstu.is.server.api.Dtos;

public class CategoryDto {
    private String id;
    private final String name;

    public CategoryDto(String id, String name) {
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
