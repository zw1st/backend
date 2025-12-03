package ru.ulstu.is.server.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;

@Entity
@Table(name = "users")
public class UserEntity extends BaseEntity {

    @NotBlank
    private String login;

    @Column(nullable = false)
    private String password;

    @OneToOne
    private CartEntity cart;

    public UserEntity(String login, String password, CartEntity cart) {
        this.login = login;
        this.password = password;
        this.cart = cart;
    }

    public UserEntity() {
        super();
    }

    public String getLogin() {
        return login;
    }

    public void setLogin(String login) {
        this.login = login;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public CartEntity getCart() {
        return cart;
    }

    public void setCart(CartEntity cart) {
        this.cart = cart;
    }
}
