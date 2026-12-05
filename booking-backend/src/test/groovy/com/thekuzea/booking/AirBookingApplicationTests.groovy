package com.thekuzea.booking

import com.thekuzea.booking.config.JwtTokenUtil
import com.thekuzea.booking.model.entity.Profile
import org.junit.jupiter.api.Test
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.security.core.authority.SimpleGrantedAuthority
import org.springframework.security.core.userdetails.User

import static org.junit.jupiter.api.Assertions.assertEquals
import static org.junit.jupiter.api.Assertions.assertTrue

@SpringBootTest
class AirBookingApplicationTests {

    @Test
    void contextLoads() {
    }

    @Test
    void generatedTokenContainsAndValidatesUsername() {
        Profile profile = new Profile(username: "test.user")
        String token = JwtTokenUtil.generateToken(profile)

        assertEquals("test.user", JwtTokenUtil.getUsernameFromToken(token))
        assertTrue(JwtTokenUtil.validateToken(
                token,
                new User("test.user", "password", [new SimpleGrantedAuthority("ROLE_USER")])
        ))
    }
}
