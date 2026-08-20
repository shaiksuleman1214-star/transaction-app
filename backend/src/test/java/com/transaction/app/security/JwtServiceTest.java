package com.transaction.app.security;

import com.transaction.app.entity.Role;
import com.transaction.app.entity.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.UserDetails;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JwtServiceTest {

    private JwtService jwtService;
    private UserDetails userDetails;

    @BeforeEach
    void setUp() {
        jwtService = new JwtService("TestSecretKeyForJwtSigningMustBeLongEnough123456", 1800000L);
        User user = new User();
        user.setUsername("user");
        user.setPassword("secret");
        user.setRole(Role.USER);
        userDetails = new UserPrincipal(user);
    }

    @Test
    void generateAndValidateToken() {
        String token = jwtService.generateToken(userDetails, false);

        assertEquals("user", jwtService.extractUsername(token));
        assertTrue(jwtService.isTokenValid(token, userDetails));
        assertEquals(1800000L, jwtService.getExpirationMs());
    }

    @Test
    void rememberMe_usesLongerExpiration() {
        String normal = jwtService.generateToken(userDetails, false);
        String remembered = jwtService.generateToken(userDetails, true);

        assertTrue(jwtService.isTokenValid(normal, userDetails));
        assertTrue(jwtService.isTokenValid(remembered, userDetails));
    }

    @Test
    void isTokenValid_wrongUser_returnsFalse() {
        String token = jwtService.generateToken(userDetails, false);

        User other = new User();
        other.setUsername("other");
        other.setPassword("secret");
        other.setRole(Role.USER);

        assertFalse(jwtService.isTokenValid(token, new UserPrincipal(other)));
    }
}
