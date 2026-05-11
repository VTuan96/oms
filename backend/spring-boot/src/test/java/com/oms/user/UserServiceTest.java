package com.oms.user;

import com.oms.security.JwtUtil;
import com.oms.user.dto.LoginResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtUtil jwtUtil;

    @InjectMocks
    private UserService userService;

    private User user;

    @BeforeEach
    void setUp() {
        user = new User();
        user.setId("11111111-1111-1111-1111-111111111111");
        user.setName("Admin");
        user.setMail("admin@oms.com");
        user.setPassword("$2a$10$hashedpassword");
    }

    @Test
    void login_validCredentials_returnsLoginResponse() {
        when(userRepository.findByMail("admin@oms.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("secret", user.getPassword())).thenReturn(true);
        when(jwtUtil.generateToken("admin@oms.com")).thenReturn("jwt-token");

        LoginResponse response = userService.login("admin@oms.com", "secret");

        assertThat(response.getToken()).isEqualTo("jwt-token");
        assertThat(response.getUser().getId()).isEqualTo("11111111-1111-1111-1111-111111111111");
        assertThat(response.getUser().getName()).isEqualTo("Admin");
        assertThat(response.getUser().getMail()).isEqualTo("admin@oms.com");
    }

    @Test
    void login_unknownEmail_throwsBadCredentialsException() {
        when(userRepository.findByMail("unknown@oms.com")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.login("unknown@oms.com", "secret"))
                .isInstanceOf(BadCredentialsException.class)
                .hasMessage("Invalid email or password");
    }

    @Test
    void login_wrongPassword_throwsBadCredentialsException() {
        when(userRepository.findByMail("admin@oms.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("wrongpassword", user.getPassword())).thenReturn(false);

        assertThatThrownBy(() -> userService.login("admin@oms.com", "wrongpassword"))
                .isInstanceOf(BadCredentialsException.class)
                .hasMessage("Invalid email or password");
    }
}
