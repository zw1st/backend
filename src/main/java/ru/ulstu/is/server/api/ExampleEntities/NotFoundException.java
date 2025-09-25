package ru.ulstu.is.server.api.ExampleEntities;

public class NotFoundException extends RuntimeException {
    public <T> NotFoundException(Class<T> clazz, String id) {
        super(String.format("%s with id %s is not found", clazz.getSimpleName(), id));
    }
}
