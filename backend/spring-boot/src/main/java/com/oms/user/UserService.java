package com.oms.user;

import com.oms.common.PagedResponse;
import com.oms.security.JwtUtil;
import com.oms.user.dto.CreateUserRequest;
import com.oms.user.dto.LoginResponse;
import com.oms.user.dto.UpdateUserRequest;
import com.oms.user.dto.UserResponseDto;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtUtil jwtUtil) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

    public LoginResponse login(String email, String password) {
        User user = userRepository.findByMail(email)
                .orElseThrow(() -> new BadCredentialsException("Invalid email or password"));

        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new BadCredentialsException("Invalid email or password");
        }

        String token = jwtUtil.generateToken(user.getMail());
        LoginResponse.UserDto userDto = new LoginResponse.UserDto(user.getId(), user.getName(), user.getMail(), user.getRole());
        return new LoginResponse(token, userDto);
    }

    public LoginResponse refreshToken(String email) {
        User user = userRepository.findByMail(email)
                .orElseThrow(() -> new BadCredentialsException("User not found"));

        String token = jwtUtil.generateToken(user.getMail());
        LoginResponse.UserDto userDto = new LoginResponse.UserDto(user.getId(), user.getName(), user.getMail(), user.getRole());
        return new LoginResponse(token, userDto);
    }

    public UserResponseDto createUser(CreateUserRequest request) {
        if (userRepository.findByMail(request.getEmail()).isPresent()) {
            throw new IllegalArgumentException("Email already exists");
        }

        User user = new User();
        user.setName(request.getName());
        user.setMail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setActive(true);
        user.setRole("USER");

        User saved = userRepository.save(user);
        return toDto(saved);
    }

    public UserResponseDto updateUser(String id, UpdateUserRequest request) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("User not found: " + id));

        if (request.getName() != null) {
            user.setName(request.getName());
        }
        if (request.getActive() != null) {
            user.setActive(request.getActive());
        }

        User saved = userRepository.save(user);
        return toDto(saved);
    }

    public PagedResponse<UserResponseDto> findAll(Pageable pageable) {
        Page<User> page = userRepository.findAll(pageable);
        java.util.List<UserResponseDto> dtos = page.getContent().stream()
                .map(this::toDto)
                .toList();
        return PagedResponse.of(dtos, page.getNumber(), page.getSize(), page.getTotalElements());
    }

    private UserResponseDto toDto(User user) {
        return new UserResponseDto(user.getId(), user.getName(), user.getMail(), user.isActive());
    }
}
