package ru.ulstu.is.server.security;

import java.util.Collection;
import java.util.Set;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import ru.ulstu.is.server.entities.UserEntity;
import ru.ulstu.is.server.entities.UserRole;

public class UserPrincipal implements UserDetails {
    private final String id;
    private final String username;
    private final String password;
    private final Set<? extends GrantedAuthority> roles;
    private final boolean active;
    private final String cartId;

    public String getCartId() {
        return cartId;
    }

    private UserPrincipal(
            String id, String username, String password, Set<? extends GrantedAuthority> roles, boolean active) {
        this.id = id;
        this.username = username;
        this.password = password;
        this.roles = roles;
        this.active = active;
        cartId = null;
    }

    public UserPrincipal(UserEntity user) {
        this.id = user.getId();
        this.username = user.getLogin();
        this.password = user.getPassword();
        this.roles = Set.of(user.getRole());
        this.active = true;
        this.cartId = user.getCart().getId();
    }

    public static UserPrincipal anonymous() {
        return new UserPrincipal("ANONYMOUS_ID", "anonymous", null, Set.of(UserRole.ANONYMOUS), true);
    }

    public String getId() {
        return id;
    }

    @Override
    public String getUsername() {
        return username;
    }

    @Override
    public String getPassword() {
        return password;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return roles;
    }

    @Override
    public boolean isEnabled() {
        return active;
    }

    @Override
    public boolean isAccountNonExpired() {
        return isEnabled();
    }

    @Override
    public boolean isAccountNonLocked() {
        return isEnabled();
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return isEnabled();
    }
}
