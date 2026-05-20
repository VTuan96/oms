package com.oms.user;

import com.oms.common.ApiResponse;
import com.oms.security.JwtUtil;
import com.oms.user.dto.LoginResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthControllerTest {

    @Mock
    private UserService userService;

    @Mock
    private JwtUtil jwtUtil;

    @InjectMocks
    private AuthController authController;

    private void setUpSecurityContext() {
        Authentication authentication = mock(Authentication.class);
        when(authentication.getName()).thenReturn("admin@oms.com");

        SecurityContext securityContext = mock(SecurityContext.class);
        when(securityContext.getAuthentication()).thenReturn(authentication);

        SecurityContextHolder.setContext(securityContext);
    }

    @Test
    void refresh_validToken_returnsNewToken() {
        setUpSecurityContext();
        LoginResponse.UserDto userDto = new LoginResponse.UserDto("11111111-1111-1111-1111-111111111111", "Admin", "admin@oms.com", "ADMIN");
        LoginResponse loginResponse = new LoginResponse("new-jwt-token", userDto);
        when(userService.refreshToken("admin@oms.com")).thenReturn(loginResponse);

        ResponseEntity<ApiResponse<LoginResponse>> response = authController.refresh();

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getData().getToken()).isEqualTo("new-jwt-token");
        assertThat(response.getBody().getData().getUser().getMail()).isEqualTo("admin@oms.com");
    }

    @Test
    void refresh_userNotFound_throwsBadCredentialsException() {
        setUpSecurityContext();
        when(userService.refreshToken("admin@oms.com"))
                .thenThrow(new BadCredentialsException("User not found"));

        org.assertj.core.api.Assertions.assertThatThrownBy(() -> authController.refresh())
                .isInstanceOf(BadCredentialsException.class)
                .hasMessage("User not found");
    }

    @Test
    void logout_returnsSuccessMessage() {
        ResponseEntity<ApiResponse<String>> response = authController.logout();

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getData()).isEqualTo("Logged out successfully");
    }
}
