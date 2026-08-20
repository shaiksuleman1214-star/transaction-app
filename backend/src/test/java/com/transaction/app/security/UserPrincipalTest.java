package com.transaction.app.security;

import com.transaction.app.entity.Role;
import com.transaction.app.entity.User;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UserPrincipalTest {

    @Test
    void mapsUserDetailsFromActiveUser() {
        User user = new User();
        user.setUsername("user");
        user.setPassword("pass");
        user.setRole(Role.USER);
        user.setActive(true);

        UserPrincipal principal = new UserPrincipal(user);

        assertEquals("user", principal.getUsername());
        assertEquals("pass", principal.getPassword());
        assertEquals(user, principal.getUser());
        assertEquals("ROLE_USER", principal.getAuthorities().iterator().next().getAuthority());
        assertTrue(principal.isAccountNonExpired());
        assertTrue(principal.isAccountNonLocked());
        assertTrue(principal.isCredentialsNonExpired());
        assertTrue(principal.isEnabled());
    }

    @Test
    void inactiveUser_isLockedAndDisabled() {
        User user = new User();
        user.setUsername("user");
        user.setPassword("pass");
        user.setRole(Role.USER);
        user.setActive(false);

        UserPrincipal principal = new UserPrincipal(user);

        assertFalse(principal.isAccountNonLocked());
        assertFalse(principal.isEnabled());
    }
}
