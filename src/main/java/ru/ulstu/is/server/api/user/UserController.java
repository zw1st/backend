package ru.ulstu.is.server.api.user;

import ru.ulstu.is.server.configuration.Constants;
import ru.ulstu.is.server.service.UserService;

import java.util.List;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

@RestController
@RequestMapping(Constants.API_URL + UserController.URL)
public class UserController {
    public static final String URL = "/users";
    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping()
    public List<UserRs> getAll() {
        return userService.getAll();
    }

    @GetMapping("/{id}")
    public UserRs get(@PathVariable String id) {
        return userService.get(id);
    }

    @PostMapping()
    public UserRs create(@RequestBody @Valid UserRq entity) {
        return userService.create(entity);
    }

    // @PutMapping("/{id}")
    // public UserRs update(@PathVariable String id, @RequestBody @Valid UserRq
    // entity) {
    // return userService.update(id, entity);
    // }

    @DeleteMapping("/{id}")
    public UserRs delete(@PathVariable String id) {
        return userService.delete(id);
    }
}
