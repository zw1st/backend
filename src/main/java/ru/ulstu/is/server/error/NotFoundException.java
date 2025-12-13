package ru.ulstu.is.server.error;

public class NotFoundException extends RuntimeException {
    public <T> NotFoundException(Class<T> entClass, String id) {
        super(String.format("%s with id %s is not found", entClass.getSimpleName(), id));
    }

    public <T> NotFoundException(Class<T> entClass, String attr, Object value) {
        super(String.format("%s with %s %s is not found", entClass.getSimpleName(), attr, value));
    }
}
