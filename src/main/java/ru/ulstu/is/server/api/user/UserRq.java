package ru.ulstu.is.server.api.user;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import ru.ulstu.is.server.validation.password.PasswordMatch;

@PasswordMatch(first = "password", second = "passwordConfirm")
public record UserRq(
        @NotBlank @Size(min = 3) String login,
        @NotBlank @Size(min = 3) String password,
        @NotBlank @Size(min = 3) String passwordConfirm) {
}
