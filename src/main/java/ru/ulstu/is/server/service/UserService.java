package ru.ulstu.is.server.service;

import java.util.Objects;

import org.springframework.data.domain.Pageable;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import ru.ulstu.is.server.api.cart.CartRs;
import ru.ulstu.is.server.api.user.UserRq;
import ru.ulstu.is.server.api.user.UserRs;
import ru.ulstu.is.server.api.user.UserUpdateRq;
import ru.ulstu.is.server.entities.CartEntity;
import ru.ulstu.is.server.entities.UserEntity;
import ru.ulstu.is.server.error.AlreadyExistsException;
import ru.ulstu.is.server.error.NotFoundException;
import ru.ulstu.is.server.error.PasswordConfirmationException;
import ru.ulstu.is.server.pagable.PageRs;
import ru.ulstu.is.server.repositories.UserRepository;
import ru.ulstu.is.server.security.UserPrincipal;

@Service
public class UserService implements UserDetailsService {
    private final UserRepository userRepository;
    private final CartService cartService;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, CartService cartService, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.cartService = cartService;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(propagation = Propagation.MANDATORY)
    public UserEntity getEntity(String id) {
        return userRepository.findById(id).orElseThrow(() -> new NotFoundException(UserEntity.class, id));
    }

    @Transactional(propagation = Propagation.MANDATORY)
    public UserEntity getEntityByLogin(String login) {
        return userRepository.findByLoginIgnoreCase(login)
                .orElseThrow(() -> new NotFoundException(UserEntity.class, "login", login));
    }

    @Transactional(readOnly = true)
    public PageRs<UserRs> getAll(Pageable pageable) {
        return PageRs.from(userRepository.findAll(pageable), UserRs::from);
    }

    @Transactional(readOnly = true)
    public UserRs get(String login) {
        final UserEntity entity = getEntityByLogin(login);
        return UserRs.from(entity);
    }

    @Transactional
    public UserRs create(UserRq dto) {
        if (userRepository.findByLoginIgnoreCase(dto.login()).isPresent()) {
            throw new AlreadyExistsException(UserEntity.class, dto.login());
        }
        if (!Objects.equals(dto.password(), dto.passwordConfirm())) {
            throw new PasswordConfirmationException();
        }
        UserEntity userEntity = new UserEntity(dto.login(), passwordEncoder.encode(dto.password()), null);
        userEntity = userRepository.save(userEntity);
        final CartRs cart = cartService.create(userEntity.getId());
        final CartEntity cartEntity = cartService.getEntity(cart.id());
        userEntity.setCart(cartEntity);
        userEntity = userRepository.save(userEntity);
        return UserRs.from(userEntity);
    }

    @Transactional
    public UserRs update(String login, UserUpdateRq dto) {
        UserEntity entity = getEntityByLogin(login);
        if (passwordEncoder.matches(dto.oldPassword(), entity.getPassword())) {
            throw new IllegalArgumentException("Old password is incorrect");
        }
        if (Objects.equals(dto.newPassword(), dto.newPasswordConfirm())) {
            throw new PasswordConfirmationException();
        }
        entity.setPassword(passwordEncoder.encode(dto.newPassword()));
        entity = userRepository.save(entity);
        return UserRs.from(entity);
    }

    @Transactional
    public UserRs delete(String login, String password) {
        final UserEntity entity = getEntityByLogin(login);
        if (passwordEncoder.matches(password, entity.getPassword())) {
            throw new IllegalArgumentException("Password is incorrect");
        }
        cartService.safeDelete(entity.getCart().getId());
        userRepository.delete(entity);
        return UserRs.from(entity);
    }

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        try {
            final UserEntity existsUser = getEntityByLogin(username);
            return new UserPrincipal(existsUser);
        } catch (NotFoundException e) {
            throw new UsernameNotFoundException(e.getMessage());
        }
    }
}
