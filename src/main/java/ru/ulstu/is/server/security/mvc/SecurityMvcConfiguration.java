package ru.ulstu.is.server.security.mvc;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.annotation.web.configurers.HeadersConfigurer.FrameOptionsConfig;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.ExceptionTranslationFilter;

import ru.ulstu.is.server.api.user.mvc.UserSignupMvcController;
import ru.ulstu.is.server.configuration.Constants;
import ru.ulstu.is.server.entities.UserRole;

@Profile("!front && !nopass")
@Configuration
@EnableMethodSecurity
public class SecurityMvcConfiguration {

    @Bean
    SecurityFilterChain filterChain(HttpSecurity httpSecurity) throws Exception {
        httpSecurity.headers(headers -> headers.frameOptions(FrameOptionsConfig::sameOrigin));
        httpSecurity.csrf(AbstractHttpConfigurer::disable);
        httpSecurity.cors(Customizer.withDefaults());

        httpSecurity.addFilterAfter(new AccessDeniedInterceptor(), ExceptionTranslationFilter.class);

        httpSecurity.authorizeHttpRequests(requests -> requests
                .requestMatchers("/css/**", "/js/**", "/webjars/**", "/images/**", "/icon.svg")
                .permitAll());

        httpSecurity.authorizeHttpRequests(requests -> requests
                .requestMatchers(Constants.ADMIN_PREFIX + "/**").hasRole(UserRole.ADMIN.name())
                .requestMatchers("/h2-console/**").hasRole(UserRole.ADMIN.name())

                .requestMatchers("/brands/stats").hasRole("ADMIN")
                .requestMatchers("/categories/stats").hasRole("ADMIN")

                .requestMatchers("/" + UserSignupMvcController.VIEW).anonymous()
                .requestMatchers("/error").permitAll()
                .anyRequest().authenticated());

        httpSecurity.formLogin(formLogin -> formLogin
                .loginPage(Constants.LOGIN_URL)
                .permitAll());

        httpSecurity.rememberMe(rememberMe -> rememberMe.key("some-key"));

        httpSecurity.logout(logout -> logout
                .deleteCookies("JSESSIONID")
                .permitAll());

        return httpSecurity.build();
    }
}
