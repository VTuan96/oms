package com.oms.user;

import com.oms.common.PagedResponse;
import com.oms.security.JwtUtil;
import com.oms.user.dto.CreateUserRequest;
import com.oms.user.dto.UpdateUserRequest;
import com.oms.user.dto.UserResponseDto;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceCreateUpdateTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtUtil jwtUtil;

    @InjectMocks
    private UserService userService;

    private User existingUser;

    @BeforeEach
    void setUp() {
        existingUser = new User();
        existingUser.setId("11111111-1111-1111-1111-111111111111");
        existingUser.setName("Admin");
        existingUser.setMail("admin@oms.com");
        existingUser.setPassword("$2a$10$hashedpassword");
        existingUser.setActive(true);
        existingUser.setRole("USER");
    }

    // ── createUser ──────────────────────────────────────────────────────────

    @Test
    void createUser_newEmail_savesWithHashedPassword() {
        CreateUserRequest req = new CreateUserRequest();
        req.setName("Alice");
        req.setEmail("alice@oms.com");
        req.setPassword("plaintext1");

        when(userRepository.findByMail("alice@oms.com")).thenReturn(Optional.empty());
        when(passwordEncoder.encode("plaintext1")).thenReturn("$2a$10$hashed");
        when(userRepository.save(any(User.class))).thenAnswer(inv -> {
            User u = inv.getArgument(0);
            u.setId("22222222-2222-2222-2222-222222222222");
            return u;
        });

        UserResponseDto result = userService.createUser(req);

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(captor.capture());
        User saved = captor.getValue();

        assertThat(saved.getPassword()).isEqualTo("$2a$10$hashed");
        assertThat(saved.getPassword()).doesNotContain("plaintext1");
        assertThat(result.getMail()).isEqualTo("alice@oms.com");
        assertThat(result.isActive()).isTrue();
    }

    @Test
    void createUser_duplicateEmail_throwsIllegalArgumentException() {
        CreateUserRequest req = new CreateUserRequest();
        req.setName("Dup");
        req.setEmail("admin@oms.com");
        req.setPassword("password1");

        when(userRepository.findByMail("admin@oms.com")).thenReturn(Optional.of(existingUser));

        assertThatThrownBy(() -> userService.createUser(req))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Email already exists");

        verify(userRepository, never()).save(any());
    }

    @Test
    void createUser_responseDto_doesNotExposePassword() {
        CreateUserRequest req = new CreateUserRequest();
        req.setName("Bob");
        req.setEmail("bob@oms.com");
        req.setPassword("securepass");

        when(userRepository.findByMail("bob@oms.com")).thenReturn(Optional.empty());
        when(passwordEncoder.encode(any())).thenReturn("$2a$10$hashed");
        when(userRepository.save(any(User.class))).thenAnswer(inv -> {
            User u = inv.getArgument(0);
            u.setId("33333333-3333-3333-3333-333333333333");
            return u;
        });

        UserResponseDto result = userService.createUser(req);

        // UserResponseDto has no password field — verify via reflection that no password is present
        assertThat(result).hasNoNullFieldsOrPropertiesExcept();
        // The DTO class itself should not have a password field
        assertThat(result.getClass().getDeclaredFields())
                .noneMatch(f -> f.getName().equalsIgnoreCase("password"));
    }

    // ── updateUser ──────────────────────────────────────────────────────────

    @Test
    void updateUser_setActiveFalse_softDeletesUser() {
        UpdateUserRequest req = new UpdateUserRequest();
        req.setActive(false);

        when(userRepository.findById("11111111-1111-1111-1111-111111111111")).thenReturn(Optional.of(existingUser));
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        UserResponseDto result = userService.updateUser("11111111-1111-1111-1111-111111111111", req);

        assertThat(result.isActive()).isFalse();
        verify(userRepository, never()).delete(any());
    }

    @Test
    void updateUser_setName_updatesName() {
        UpdateUserRequest req = new UpdateUserRequest();
        req.setName("New Name");

        when(userRepository.findById("11111111-1111-1111-1111-111111111111")).thenReturn(Optional.of(existingUser));
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        UserResponseDto result = userService.updateUser("11111111-1111-1111-1111-111111111111", req);

        assertThat(result.getName()).isEqualTo("New Name");
    }

    @Test
    void updateUser_unknownId_throwsEntityNotFoundException() {
        when(userRepository.findById("99999999-9999-9999-9999-999999999999")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.updateUser("99999999-9999-9999-9999-999999999999", new UpdateUserRequest()))
                .isInstanceOf(EntityNotFoundException.class);
    }

    // ── findAll ─────────────────────────────────────────────────────────────

    @Test
    void findAll_returnsPaginatedResponse() {
        Pageable pageable = PageRequest.of(0, 10);
        when(userRepository.findAll(pageable))
                .thenReturn(new PageImpl<>(List.of(existingUser), pageable, 1));

        PagedResponse<UserResponseDto> response = userService.findAll(pageable);

        assertThat(response.getData()).hasSize(1);
        assertThat(response.getTotal()).isEqualTo(1);
        assertThat(response.getPage()).isEqualTo(0);
    }
}
