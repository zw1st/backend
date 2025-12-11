package ru.ulstu.is.server.themes;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;

import jakarta.servlet.http.HttpServletRequest;

@Controller
public class ThemeController {
    private final ThemePreferences themePreferences;

    public ThemeController(ThemePreferences themePreferences) {
        this.themePreferences = themePreferences;
    }

    @PostMapping("/toggle-theme")
    public String toggleTheme(HttpServletRequest request) {
        themePreferences.toggle();
        // Возвращаем на ту же страницу, откуда пришли
        String referer = request.getHeader("Referer");
        return "redirect:" + (referer != null ? referer : "/");
    }
}