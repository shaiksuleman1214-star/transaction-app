package com.transaction.app.service;

import com.transaction.app.dto.LoginRequest;
import com.transaction.app.dto.LoginResponse;
import com.transaction.app.entity.Role;
import com.transaction.app.entity.User;
import com.transaction.app.security.JwtService;
import com.transaction.app.security.UserPrincipal;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private JwtService jwtService;

    @Mock
    private Authentication authentication;

    @InjectMocks
    private AuthService authService;

    @Test
    void login_returnsTokenAndUserDetails() {
        User user = new User();
        user.setUsername("admin");
        user.setPassword("encoded");
        user.setRole(Role.ADMIN);
        UserPrincipal principal = new UserPrincipal(user);

        LoginRequest request = new LoginRequest();
        request.setUsername("admin");
        request.setPassword("admin123");
        request.setRememberMe(true);

        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(authentication);
        when(authentication.getPrincipal()).thenReturn(principal);
        when(jwtService.generateToken(principal, true)).thenReturn("jwt-token");
        when(jwtService.getExpirationMs()).thenReturn(1800000L);

        LoginResponse response = authService.login(request);

        assertEquals("jwt-token", response.getToken());
        assertEquals("admin", response.getUsername());
        assertEquals("ADMIN", response.getRole());
        assertEquals(1800000L, response.getExpiresIn());
        verify(jwtService).generateToken(eq(principal), eq(true));
    }
}
