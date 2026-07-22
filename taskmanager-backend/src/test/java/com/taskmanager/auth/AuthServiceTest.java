package com.taskmanager.auth;

import com.taskmanager.common.ConflictException;
import com.taskmanager.security.JwtService;
import com.taskmanager.user.User;
import com.taskmanager.user.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    private AuthService authService;

    @BeforeEach
    void setUp() {
        authService = new AuthService(userRepository, passwordEncoder, jwtService);
    }

    @Test
    void register_savesUserWithHashedPassword_andReturnsToken() {
        RegisterRequest request = new RegisterRequest("Cesar", "cesar@example.com", "password123");

        when(userRepository.existsByEmail("cesar@example.com")).thenReturn(false);
        when(passwordEncoder.encode("password123")).thenReturn("hashed-password");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
            User user = invocation.getArgument(0);
            user.setId(UUID.randomUUID());
            return user;
        });
        when(jwtService.generateToken(any(UUID.class), anyString())).thenReturn("fake-jwt");

        AuthResponse response = authService.register(request);

        assertThat(response.token()).isEqualTo("fake-jwt");
        assertThat(response.email()).isEqualTo("cesar@example.com");

        ArgumentCaptor<User> savedUser = ArgumentCaptor.forClass(User.class);
        org.mockito.Mockito.verify(userRepository).save(savedUser.capture());
        assertThat(savedUser.getValue().getPasswordHash()).isEqualTo("hashed-password");
    }

    @Test
    void register_withExistingEmail_throwsConflict() {
        RegisterRequest request = new RegisterRequest("Cesar", "cesar@example.com", "password123");
        when(userRepository.existsByEmail("cesar@example.com")).thenReturn(true);

        assertThatThrownBy(() -> authService.register(request))
                .isInstanceOf(ConflictException.class);
    }

    @Test
    void login_withCorrectPassword_returnsToken() {
        User user = User.builder()
                .id(UUID.randomUUID())
                .name("Cesar")
                .email("cesar@example.com")
                .passwordHash("hashed-password")
                .build();

        LoginRequest request = new LoginRequest("cesar@example.com", "password123");

        when(userRepository.findByEmail("cesar@example.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("password123", "hashed-password")).thenReturn(true);
        when(jwtService.generateToken(user.getId(), user.getEmail())).thenReturn("fake-jwt");

        AuthResponse response = authService.login(request);

        assertThat(response.token()).isEqualTo("fake-jwt");
        assertThat(response.userId()).isEqualTo(user.getId());
    }

    @Test
    void login_withWrongPassword_throwsBadCredentials() {
        User user = User.builder()
                .id(UUID.randomUUID())
                .name("Cesar")
                .email("cesar@example.com")
                .passwordHash("hashed-password")
                .build();

        LoginRequest request = new LoginRequest("cesar@example.com", "wrong-password");

        when(userRepository.findByEmail("cesar@example.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("wrong-password", "hashed-password")).thenReturn(false);

        assertThatThrownBy(() -> authService.login(request))
                .isInstanceOf(BadCredentialsException.class);
    }

    @Test
    void login_withUnknownEmail_throwsBadCredentials() {
        LoginRequest request = new LoginRequest("ghost@example.com", "password123");
        when(userRepository.findByEmail("ghost@example.com")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> authService.login(request))
                .isInstanceOf(BadCredentialsException.class);
    }
}
