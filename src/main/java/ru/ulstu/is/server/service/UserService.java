package ru.ulstu.is.server.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import ru.ulstu.is.server.api.cart.CartRs;
import ru.ulstu.is.server.api.user.UserRq;
import ru.ulstu.is.server.api.user.UserRs;
import ru.ulstu.is.server.entities.CartEntity;
import ru.ulstu.is.server.entities.UserEntity;
import ru.ulstu.is.server.error.NotFoundException;
import ru.ulstu.is.server.repositories.UserRepository;

@Service
public class UserService {
    private final UserRepository userRepository;
    private final CartService cartService;

    public UserService(UserRepository userRepository, CartService cartService) {
        this.userRepository = userRepository;
        this.cartService = cartService;
    }

    @Transactional(propagation = Propagation.MANDATORY)
    public UserEntity getEntity(String id) {
        return userRepository.findById(id).orElseThrow(() -> new NotFoundException(UserEntity.class, id));
    }

    @Transactional(readOnly = true)
    public List<UserRs> getAll() {
        return UserRs.fromList(userRepository.findAll());
    }

    @Transactional(readOnly = true)
    public UserRs get(String id) {
        return UserRs.from(getEntity(id));
    }

    @Transactional
    public UserRs create(UserRq dto) {
        // при создании пользователя корзина создается

        UserEntity entity = new UserEntity(dto.login(), dto.password(), null);
        entity = userRepository.save(entity);

        final CartRs cart = cartService.create();
        final CartEntity cartEntity = cartService.getEntity(cart.id());
        entity.setCart(cartEntity);

        return UserRs.from(entity);
    }

    // update не поддерживается
    // //корзина намертво привязывается к пользователю
    // @Transactional
    // public UserRs update(String id, UserRq dto) {
    // UserEntity entity = getEntity(id);
    // entity.setLogin(dto.login());
    // entity.setPassword(dto.password());
    // entity = userRepository.save(entity);
    // return UserRs.from(entity);
    // }

    @Transactional
    public UserRs delete(String id) {
        final UserEntity entity = getEntity(id);

        userRepository.delete(entity);
        cartService.safeDelete(entity.getCart().getId());

        return UserRs.from(entity);
    }
}
