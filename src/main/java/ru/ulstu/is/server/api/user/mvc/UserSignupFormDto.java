package ru.ulstu.is.server.api.user.mvc;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import ru.ulstu.is.server.api.user.UserRq;
import ru.ulstu.is.server.validation.password.PasswordMatch;

@PasswordMatch(first = "password", second = "passwordConfirm")
public record UserSignupFormDto(
        @NotBlank @Size(min = 3, max = 20) String login,
        @NotBlank @Size(min = 3, max = 60) String password,
        @NotBlank @Size(min = 3, max = 60) String passwordConfirm) {

    public static UserSignupFormDto empty() {
        return new UserSignupFormDto(null, null, null);
    }

    public UserRq toRq() {
        return new UserRq(login, password, passwordConfirm);
    }
}
