package ru.ulstu.is.server.api.user;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UserRq(
        @NotBlank String login,
        @NotBlank @Size(min = 5) String password) {

}
