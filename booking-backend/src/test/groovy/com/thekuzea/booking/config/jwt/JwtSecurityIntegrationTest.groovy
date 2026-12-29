package com.thekuzea.booking.config.jwt

import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.context.annotation.Import
import org.springframework.security.core.userdetails.User
import org.springframework.security.core.userdetails.UserDetailsService
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.test.context.bean.override.mockito.MockitoBean
import org.springframework.test.web.servlet.MockMvc
import org.springframework.http.MediaType
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RestController

import com.thekuzea.booking.config.jwt.props.JwtProperties
import com.thekuzea.booking.user.model.dto.LoginUserDto

import static org.mockito.Mockito.verify
import static org.mockito.Mockito.when
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status

@SpringBootTest(properties = ["booking.security.jwt.secret=MDEyMzQ1Njc4OWFiY2RlZjAxMjM0NTY3ODlhYmNkZWY="])
@AutoConfigureMockMvc
@Import(ProtectedEndpoint)
class JwtSecurityIntegrationTest {

  private static final String USERNAME = "test.user"
  private static final String SECRET = "MDEyMzQ1Njc4OWFiY2RlZjAxMjM0NTY3ODlhYmNkZWY="
  private static final String ISSUER = "http://localhost:8080"

  @Autowired
  private MockMvc mockMvc

  @Autowired
  private JwtTokenUtil jwtTokenUtil

  @MockitoBean
  private UserDetailsService userDetailsService

  @BeforeEach
  void setUp() {
    when(userDetailsService.loadUserByUsername(USERNAME)).thenReturn(
        User.withUsername(USERNAME).password("unused").authorities("ROLE_USER").build()
    )
  }

  @Test
  void rejectsRequestWithoutToken() {
    mockMvc.perform(get("/__jwt-security-test__"))
        .andExpect(status().isUnauthorized())
  }

  @Test
  void rejectsMalformedToken() {
    mockMvc.perform(get("/__jwt-security-test__").header("Authorization", "Bearer not-a-jwt"))
        .andExpect(status().isUnauthorized())
  }

  @Test
  void rejectsTokenSignedWithAnotherSecret() {
    final JwtTokenUtil otherTokenUtil = tokenUtil(
        "bmV3LXN1cGVyLXNlY3JldC1rZXktZm9yLWp3dC10ZXN0aW5n",
        18000L
    )
    final String token = otherTokenUtil.generateToken(new LoginUserDto(username: USERNAME))

    mockMvc.perform(get("/__jwt-security-test__").header("Authorization", "Bearer " + token))
        .andExpect(status().isUnauthorized())
  }

  @Test
  void rejectsExpiredToken() {
    final String token = tokenUtil(SECRET, -1L).generateToken(new LoginUserDto(username: USERNAME))

    mockMvc.perform(get("/__jwt-security-test__").header("Authorization", "Bearer " + token))
        .andExpect(status().isUnauthorized())
  }

  @Test
  void acceptsValidTokenAndAuthenticatesUser() {
    final String token = jwtTokenUtil.generateToken(new LoginUserDto(username: USERNAME))

    mockMvc.perform(get("/__jwt-security-test__").header("Authorization", "Bearer " + token))
        .andExpect(status().isOk())
        .andExpect(content().string("authenticated"))

    verify(userDetailsService).loadUserByUsername(USERNAME)
  }

  @Test
  void rejectsUserAtAdminOnlyEndpoint() {
    final String token = jwtTokenUtil.generateToken(new LoginUserDto(username: USERNAME))

    mockMvc.perform(get("/__jwt-admin-test__").header("Authorization", "Bearer " + token))
        .andExpect(status().isForbidden())
  }

  @Test
  void acceptsAdminAtAdminOnlyEndpoint() {
    when(userDetailsService.loadUserByUsername(USERNAME)).thenReturn(
        User.withUsername(USERNAME).password("unused").authorities("ROLE_ADMIN").build())
    final String token = jwtTokenUtil.generateToken(new LoginUserDto(username: USERNAME))

    mockMvc.perform(get("/__jwt-admin-test__").header("Authorization", "Bearer " + token))
        .andExpect(status().isOk())
        .andExpect(content().string("admin"))
  }

  @Test
  void rejectsUserAtProfileAdministrationServiceMethods() {
    final String token = jwtTokenUtil.generateToken(new LoginUserDto(username: USERNAME))

    mockMvc.perform(get("/profiles/search?query=traveler").header("Authorization", "Bearer " + token))
        .andExpect(status().isForbidden())
    mockMvc.perform(put("/profiles/traveler/admin").header("Authorization", "Bearer " + token))
        .andExpect(status().isForbidden())
    mockMvc.perform(delete("/profiles/traveler/admin").header("Authorization", "Bearer " + token))
        .andExpect(status().isForbidden())
  }

  @Test
  void rejectsUserBookingForAnotherProfileInTheService() {
    final String token = jwtTokenUtil.generateToken(new LoginUserDto(username: USERNAME))

    mockMvc.perform(post("/trips/book-for-profile")
        .header("Authorization", "Bearer " + token)
        .contentType(MediaType.APPLICATION_JSON)
        .content('{"tripId":"trip-1","profileId":"another-user","column":"A","row":1}'))
        .andExpect(status().isForbidden())
  }

  private static JwtTokenUtil tokenUtil(final String secret, final long validitySeconds) {
    return new JwtTokenUtil(new JwtProperties(
        secret: secret,
        issuer: ISSUER,
        accessTokenValiditySeconds: validitySeconds,
        header: "Authorization",
        tokenPrefix: "Bearer "
    ))
  }

  @RestController
  static class ProtectedEndpoint {

    @GetMapping("/__jwt-security-test__")
    String authenticated() {
      return "authenticated"
    }

    @GetMapping("/__jwt-admin-test__")
    @PreAuthorize("hasRole('ADMIN')")
    String adminOnly() {
      return "admin"
    }
  }
}
