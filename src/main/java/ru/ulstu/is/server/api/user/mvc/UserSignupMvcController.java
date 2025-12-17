package ru.ulstu.is.server.api.user.mvc;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import ru.ulstu.is.server.configuration.Constants;
import jakarta.validation.Valid;
import ru.ulstu.is.server.error.AlreadyExistsException;
import ru.ulstu.is.server.error.PasswordConfirmationException;
import ru.ulstu.is.server.service.UserService;

//@Profile("!front")
@Profile("mvc")
@Controller
@RequestMapping("/" + UserSignupMvcController.VIEW)
public class UserSignupMvcController {
    public static final String VIEW = "signup";

    private static final String ATR_USER = "user";

    private UserService userService;

    public UserSignupMvcController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    public String getSignup(Model model) {
        model.addAttribute(ATR_USER, UserSignupFormDto.empty());
        return VIEW;
    }

    @PostMapping
    public String signup(
            @ModelAttribute(name = ATR_USER) @Valid UserSignupFormDto dto,
            BindingResult bindingResult,
            Model model) {
        if (bindingResult.hasErrors()) {
            return VIEW;
        }
        try {
            userService.create(dto.toRq());
        } catch (AlreadyExistsException ae) {
            bindingResult.rejectValue("login", "signup:login", ae.getMessage());
            model.addAttribute(ATR_USER, dto);
            return VIEW;
        } catch (PasswordConfirmationException pce) {
            bindingResult.rejectValue("password", "signup:password", pce.getMessage());
            bindingResult.rejectValue("passwordConfirm", "signup:passwordConfirm", pce.getMessage());
            model.addAttribute(ATR_USER, dto);
            return VIEW;
        }
        return "redirect:" + Constants.LOGIN_URL + "?signup";
    }
}
