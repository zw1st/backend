package ru.ulstu.is.server.validation.name;

import java.util.regex.Pattern;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class NameValidator implements ConstraintValidator<Name, String> {

    private static final String PRODUCT_NAME_PATTERN = "^[a-zA-Zа-яА-ЯёЁ0-9][a-zA-Zа-яА-ЯёЁ0-9\\s]{1,49}$";

    private static final Pattern PATTERN = Pattern.compile(PRODUCT_NAME_PATTERN);

    @Override
    public boolean isValid(String name, ConstraintValidatorContext context) {
        if (name == null) {
            return false;
        }

        if (!PATTERN.matcher(name).matches()) {
            return false;
        }
        return true;
    }
}
