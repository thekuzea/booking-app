package com.thekuzea.booking.config.jwt

import io.jsonwebtoken.JwtException
import io.jsonwebtoken.security.WeakKeyException
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.Mock
import org.mockito.junit.jupiter.MockitoExtension
import org.springframework.security.core.userdetails.UserDetails

import com.thekuzea.booking.config.jwt.props.JwtProperties
import com.thekuzea.booking.user.model.dto.LoginUserDto

import static org.junit.jupiter.api.Assertions.assertEquals
import static org.junit.jupiter.api.Assertions.assertFalse
import static org.junit.jupiter.api.Assertions.assertThrows
import static org.junit.jupiter.api.Assertions.assertTrue
import static org.mockito.Mockito.lenient
import static org.mockito.Mockito.verify
import static org.mockito.Mockito.when

@ExtendWith(MockitoExtension)
class JwtTokenUtilTest {

  private static final String SECRET = "MDEyMzQ1Njc4OWFiY2RlZjAxMjM0NTY3ODlhYmNkZWY="
  private static final String ISSUER = "http://localhost:8080"

  @Mock
  private JwtProperties jwtProperties

  @Mock
  private UserDetails userDetails

  private JwtTokenUtil jwtTokenUtil

  @BeforeEach
  void setUp() {
    lenient().when(jwtProperties.getSecret()).thenReturn(SECRET)
    lenient().when(jwtProperties.getIssuer()).thenReturn(ISSUER)
    lenient().when(jwtProperties.getAccessTokenValiditySeconds()).thenReturn(18000L)
    jwtTokenUtil = new JwtTokenUtil(jwtProperties)
  }

  @Test
  @DisplayName("""
    GIVEN: Configured JWT properties
    WHEN: Generating a token
    THEN: Include the user, issuer, timestamps, and default role scope
    """)
  void generateTokenIncludesExpectedClaims() {
    final LoginUserDto loginUserDto = new LoginUserDto(username: "test.user")

    final String token = jwtTokenUtil.generateToken(loginUserDto)

    final Date issuedAt = jwtTokenUtil.getClaimFromToken(token, { claims -> claims.getIssuedAt() })
    final Date expiration = jwtTokenUtil.getClaimFromToken(token, { claims -> claims.getExpiration() })

    assertEquals("test.user", jwtTokenUtil.getUsernameFromToken(token))
    assertEquals(ISSUER, jwtTokenUtil.getClaimFromToken(token, { claims -> claims.getIssuer() }))
    assertTrue(issuedAt.time > 0)
    assertEquals(18000000L, expiration.time - issuedAt.time)
    assertEquals(
        ["ROLE_USER"],
        jwtTokenUtil.getClaimFromToken(token, { claims -> claims.get("scopes") })
    )
  }

  @Test
  void generateTokenIncludesPersistedAdminRole() {
    final String token = jwtTokenUtil.generateToken(
        new LoginUserDto(username: "admin"), "ROLE_ADMIN")

    assertEquals(["ROLE_ADMIN"], jwtTokenUtil.getClaimFromToken(token, { claims -> claims.get("scopes") }))
  }

  @Test
  @DisplayName("""
    GIVEN: A generated token and matching user details
    WHEN: Validating the token
    THEN: Return true
    """)
  void validateTokenAcceptsMatchingValidUser() {
    final String token = jwtTokenUtil.generateToken(new LoginUserDto(username: "test.user"))
    when(userDetails.getUsername()).thenReturn("test.user")

    assertTrue(jwtTokenUtil.validateToken(token, userDetails))
    verify(userDetails).getUsername()
  }

  @Test
  @DisplayName("""
    GIVEN: A generated token and a different username
    WHEN: Validating the token
    THEN: Return false
    """)
  void validateTokenRejectsDifferentUser() {
    final String token = jwtTokenUtil.generateToken(new LoginUserDto(username: "test.user"))
    when(userDetails.getUsername()).thenReturn("another.user")

    assertFalse(jwtTokenUtil.validateToken(token, userDetails))
  }

  @Test
  @DisplayName("""
    GIVEN: A token that has already expired
    WHEN: Validating the token
    THEN: Return false
    """)
  void validateTokenRejectsExpiredToken() {
    when(jwtProperties.getAccessTokenValiditySeconds()).thenReturn(-1L)
    final JwtTokenUtil expiredTokenUtil = new JwtTokenUtil(jwtProperties)
    final String token = expiredTokenUtil.generateToken(new LoginUserDto(username: "test.user"))

    assertFalse(expiredTokenUtil.validateToken(token, userDetails))
  }

  @Test
  @DisplayName("""
    GIVEN: A token signed for another issuer
    WHEN: Reading claims
    THEN: Reject the token
    """)
  void rejectTokenFromAnotherIssuer() {
    final JwtProperties otherIssuerProperties = new JwtProperties(
        secret: SECRET,
        issuer: "https://another-issuer.example",
        accessTokenValiditySeconds: 18000L,
        header: "Authorization",
        tokenPrefix: "Bearer "
    )
    final JwtTokenUtil anotherIssuerUtil = new JwtTokenUtil(otherIssuerProperties)
    final String token = anotherIssuerUtil.generateToken(new LoginUserDto(username: "test.user"))

    assertThrows(JwtException, { jwtTokenUtil.getUsernameFromToken(token) })
  }

  @Test
  @DisplayName("""
    GIVEN: A token signed with another secret
    WHEN: Reading claims
    THEN: Reject the token
    """)
  void rejectTokenWithDifferentSignature() {
    when(jwtProperties.getIssuer()).thenReturn(ISSUER)
    when(jwtProperties.getSecret()).thenReturn("bmV3LXN1cGVyLXNlY3JldC1rZXktZm9yLWp3dC10ZXN0aW5n")
    final JwtTokenUtil anotherSecretUtil = new JwtTokenUtil(jwtProperties)
    final String token = anotherSecretUtil.generateToken(new LoginUserDto(username: "test.user"))

    assertThrows(JwtException, { jwtTokenUtil.getUsernameFromToken(token) })
  }

  @Test
  @DisplayName("""
    GIVEN: A malformed token
    WHEN: Reading claims
    THEN: Reject the token
    """)
  void rejectMalformedToken() {
    assertThrows(JwtException, { jwtTokenUtil.getUsernameFromToken("not-a-jwt") })
  }

  @Test
  @DisplayName("""
    GIVEN: Blank JWT secret configuration
    WHEN: Constructing the token utility
    THEN: Throw an illegal-state exception
    """)
  void rejectBlankSecret() {
    when(jwtProperties.getSecret()).thenReturn("   ")

    assertThrows(IllegalStateException, { new JwtTokenUtil(jwtProperties) })
  }

  @Test
  @DisplayName("""
    GIVEN: A JWT secret that is too short
    WHEN: Constructing the token utility
    THEN: Reject the signing key
    """)
  void rejectWeakSigningKey() {
    when(jwtProperties.getSecret()).thenReturn("c2hvcnQ=")

    assertThrows(WeakKeyException, { new JwtTokenUtil(jwtProperties) })
  }
}
