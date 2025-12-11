package ru.ulstu.is.server.themes;

import org.springframework.stereotype.Component;
import org.springframework.web.context.annotation.SessionScope;

@Component
@SessionScope
public class ThemePreferences {
    private String theme = "light";

    public String getTheme() {
        return theme;
    }

    public void setTheme(String theme) {
        this.theme = theme;
    }

    public void toggle() {
        this.theme = "light".equals(this.theme) ? "dark" : "light";
    }
}
