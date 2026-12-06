package com.thekuzea.booking

import io.jsonwebtoken.JwtException
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.security.core.authority.SimpleGrantedAuthority
import org.springframework.security.core.userdetails.User

import com.thekuzea.booking.config.jwt.JwtTokenUtil
import com.thekuzea.booking.config.jwt.props.JwtProperties
import com.thekuzea.booking.model.constant.DefaultProfileConstants
import com.thekuzea.booking.model.dto.LoginUserDto

import static org.junit.jupiter.api.Assertions.assertEquals
import static org.junit.jupiter.api.Assertions.assertFalse
import static org.junit.jupiter.api.Assertions.assertThrows
import static org.junit.jupiter.api.Assertions.assertTrue

@SpringBootTest(properties = ["booking.security.jwt.secret=MDEyMzQ1Njc4OWFiY2RlZjAxMjM0NTY3ODlhYmNkZWY="])
class AirBookingApplicationTests {

    @Autowired
    JwtTokenUtil jwtTokenUtil

    @Test
    void contextLoads() {
    }

    @Test
    void generatedTokenContainsAndValidatesUsername() {
        LoginUserDto loginUserDto = new LoginUserDto(username: "test.user")
        String token = jwtTokenUtil.generateToken(loginUserDto)

        assertEquals("test.user", jwtTokenUtil.getUsernameFromToken(token))
        assertEquals("http://localhost:8080", jwtTokenUtil.getClaimFromToken(token, { claims -> claims.getIssuer() }))
        assertEquals(18000000L, jwtTokenUtil.getClaimFromToken(token, { claims -> claims.getExpiration() }).time -
                jwtTokenUtil.getClaimFromToken(token, { claims -> claims.getIssuedAt() }).time)
        assertTrue(jwtTokenUtil.validateToken(
                token,
                new User("test.user", "password", [new SimpleGrantedAuthority(DefaultProfileConstants.DEFAULT_PROFILE_ROLE)])
        ))
        assertFalse(jwtTokenUtil.validateToken(
                token,
                new User("another.user", "password", [new SimpleGrantedAuthority(DefaultProfileConstants.DEFAULT_PROFILE_ROLE)])
        ))
    }

    @Test
    void rejectsTokensFromAnotherIssuer() {
        JwtProperties otherIssuerProperties = new JwtProperties(
                secret: "MDEyMzQ1Njc4OWFiY2RlZjAxMjM0NTY3ODlhYmNkZWY=",
                issuer: "https://another-issuer.example",
                accessTokenValiditySeconds: 18000L,
                header: "Authorization",
                tokenPrefix: "Bearer "
        )
        String token = new JwtTokenUtil(otherIssuerProperties).generateToken(new LoginUserDto(username: "test.user"))

        assertThrows(JwtException, { jwtTokenUtil.getUsernameFromToken(token) })
    }
}
