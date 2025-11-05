package ru.ulstu.is.server.api.brand;

import jakarta.validation.constraints.NotBlank;

public record BrandRq(@NotBlank String name) {
}
