package ru.toporkov.NauJava.service;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import ru.toporkov.NauJava.entity.User;
import ru.toporkov.NauJava.repository.UserRepository;

import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceImplUnitTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserServiceImpl userService;

    @Test
    void registerNewUser_shouldSaveAdminWithEncodedPassword_whenUsernameContainsAdmin() {
        User user = new User();
        user.setUsername("admin_test");
        user.setPassword("plain");

        when(userRepository.findByUsername("admin_test")).thenReturn(Optional.empty());
        when(passwordEncoder.encode("plain")).thenReturn("encoded");

        userService.registerNewUser(user);

        Assertions.assertEquals("encoded", user.getPassword());
        Assertions.assertEquals("ROLE_ADMIN", user.getRole());
        Assertions.assertNotNull(user.getRegistrationDate());
        verify(userRepository).save(user);
    }

    @Test
    void registerNewUser_shouldSaveRegularUser_whenUsernameIsNotAdmin() {
        User user = new User();
        user.setUsername("simple_user");
        user.setPassword("plain");

        when(userRepository.findByUsername("simple_user")).thenReturn(Optional.empty());
        when(passwordEncoder.encode("plain")).thenReturn("encoded");

        userService.registerNewUser(user);

        Assertions.assertEquals("ROLE_USER", user.getRole());
        verify(userRepository).save(user);
    }

    @Test
    void registerNewUser_shouldThrowException_whenUsernameAlreadyExists() {
        User existing = new User();
        existing.setUsername("occupied");

        User candidate = new User();
        candidate.setUsername("occupied");
        candidate.setPassword("plain");

        when(userRepository.findByUsername("occupied")).thenReturn(Optional.of(existing));

        IllegalArgumentException exception = Assertions.assertThrows(
                IllegalArgumentException.class,
                () -> userService.registerNewUser(candidate)
        );

        Assertions.assertTrue(exception.getMessage().contains("already exists"));
    }

    @Test
    void registerNewUser_shouldPropagateRepositoryException_whenSaveFails() {
        User user = new User();
        user.setUsername("new_user");
        user.setPassword("plain");

        when(userRepository.findByUsername("new_user")).thenReturn(Optional.empty());
        when(passwordEncoder.encode("plain")).thenReturn("encoded");
        when(userRepository.save(any(User.class))).thenThrow(new RuntimeException("db error"));

        RuntimeException exception = Assertions.assertThrows(
                RuntimeException.class,
                () -> userService.registerNewUser(user)
        );

        Assertions.assertEquals("db error", exception.getMessage());
    }
}
