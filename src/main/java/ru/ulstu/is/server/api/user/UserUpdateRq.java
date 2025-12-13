package ru.ulstu.is.server.api.user;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import ru.ulstu.is.server.validation.password.PasswordMatch;

@PasswordMatch(first = "newPassword", second = "newPasswordConfirm")
public record UserUpdateRq(
        @NotBlank @Size(min = 3) String oldPassword,
        @NotBlank @Size(min = 3) String newPassword,
        @NotBlank @Size(min = 3) String newPasswordConfirm) {
}