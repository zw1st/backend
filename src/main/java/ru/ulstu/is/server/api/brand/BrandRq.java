package ru.ulstu.is.server.api.brand;

import jakarta.validation.constraints.NotBlank;

public class BrandRq {
    @NotBlank
    private String name;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
