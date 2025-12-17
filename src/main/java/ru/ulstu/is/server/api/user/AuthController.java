package ru.ulstu.is.server.api.user;

import java.util.List;

import org.springframework.context.annotation.Profile;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import ru.ulstu.is.server.configuration.Constants;
import ru.ulstu.is.server.entities.UserRole;
import ru.ulstu.is.server.security.UserPrincipal;
import ru.ulstu.is.server.service.AuthService;
import ru.ulstu.is.server.service.UserService;
import ru.ulstu.is.server.util.JwtTokenUtil;

@Profile("front")
@RestController
@RequestMapping(AuthController.URL)
public class AuthController {
    public static final String URL = Constants.API_URL + "/auth";

    private final AuthService authService;
    private final UserService userService;

    public AuthController(AuthService authService, UserService userService) {
        this.authService = authService;
        this.userService = userService;
    }

    @PostMapping(Constants.LOGIN_URL)
    public String login(@RequestBody @Valid UserLoginRq dto) {
        return authService.authenticate(dto);
    }

    @PostMapping(Constants.LOGOUT_URL)
    public boolean logout(HttpServletRequest request) {
        authService.logout(JwtTokenUtil.getTokenFromRequest(request));
        return true;
    }

    @PostMapping(Constants.SIGNUP_URL)
    public boolean signup(@RequestBody @Valid UserRq dto) {
        userService.create(dto);
        return true;
    }

    @GetMapping(Constants.WHOAMI_URL)
    public UserRs whoAmI(@AuthenticationPrincipal UserPrincipal principal) {
        final List<? extends GrantedAuthority> auths = principal.getAuthorities().stream().toList();
        final String role = auths.isEmpty()
                ? UserRole.ANONYMOUS.getAuthority()
                : auths.getFirst().getAuthority();
        return new UserRs(principal.getId(), principal.getUsername(), role, principal.getCartId());
    }
}
