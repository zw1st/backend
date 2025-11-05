package ru.ulstu.is.server.api.category;

import jakarta.validation.constraints.NotBlank;

public record CategoryRq(@NotBlank String name) {
}
