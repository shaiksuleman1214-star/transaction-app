package com.transaction.app.repository;

import com.transaction.app.entity.Role;
import com.transaction.app.entity.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DataJpaTest
class UserRepositoryTest {

    @Autowired
    private UserRepository userRepository;

    @Test
    void findByUsername_returnsSavedUser() {
        User user = new User();
        user.setUsername("tester");
        user.setPassword("secret");
        user.setRole(Role.USER);
        userRepository.save(user);

        Optional<User> found = userRepository.findByUsername("tester");

        assertTrue(found.isPresent());
        assertEquals(Role.USER, found.get().getRole());
    }

    @Test
    void findByUsername_missing_returnsEmpty() {
        assertTrue(userRepository.findByUsername("missing").isEmpty());
    }
}
