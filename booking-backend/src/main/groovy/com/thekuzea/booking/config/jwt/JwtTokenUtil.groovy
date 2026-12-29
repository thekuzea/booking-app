package com.thekuzea.booking.config.jwt

import groovy.util.logging.Slf4j

import com.thekuzea.booking.config.jwt.props.JwtProperties
import com.thekuzea.booking.user.model.constant.DefaultProfileConstants
import io.jsonwebtoken.Claims
import io.jsonwebtoken.JwtException
import io.jsonwebtoken.Jwts
import io.jsonwebtoken.io.Decoders
import io.jsonwebtoken.security.Keys
import org.springframework.security.core.userdetails.UserDetails
import org.springframework.stereotype.Component

import java.util.function.Function
import javax.crypto.SecretKey

import com.thekuzea.booking.user.model.dto.LoginUserDto

@Slf4j
@Component
class JwtTokenUtil {

  private final JwtProperties jwtProperties
  private final SecretKey signingKey

  JwtTokenUtil(final JwtProperties jwtProperties) {
    this.jwtProperties = jwtProperties

    if (!jwtProperties.getSecret()?.trim()) {
      throw new IllegalStateException("booking.security.jwt.secret must be configured")
    }

    this.signingKey = Keys.hmacShaKeyFor(Decoders.BASE64.decode(jwtProperties.getSecret()))
  }

  String getUsernameFromToken(final String token) {
    return getClaimFromToken(token, { obj -> obj.getSubject() })
  }

  <T> T getClaimFromToken(final String token, final Function<Claims, T> claimsResolver) {
    final Claims claims = getAllClaimsFromToken(token)
    return claimsResolver.apply(claims)
  }

  private Claims getAllClaimsFromToken(final String token) {
    return Jwts.parser()
        .verifyWith(signingKey)
        .requireIssuer(jwtProperties.getIssuer())
        .build()
        .parseSignedClaims(token)
        .getPayload()
  }

  boolean validateToken(final String token, final UserDetails userDetails) {
    final Claims claims
    try {
      claims = getAllClaimsFromToken(token)
    } catch (JwtException e) {
      log.debug("Token validation failure", e)
      return false
    }

    return claims.getSubject() == userDetails.getUsername() &&
        claims.getExpiration().after(new Date())
  }

  String generateToken(final LoginUserDto loginUserDto, final String role = DefaultProfileConstants.DEFAULT_PROFILE_ROLE) {
    return doGenerateToken(loginUserDto.getUsername(), role)
  }

  private String doGenerateToken(final String subject, final String role) {
    final Map<String, Object> claims = [
        scopes: [role]
    ]

    final Date issuedAt = new Date()
    final Date expiration = new Date(issuedAt.getTime() + jwtProperties.getAccessTokenValiditySeconds() * 1000L)

    return Jwts.builder()
        .claims(claims)
        .subject(subject)
        .issuer(jwtProperties.getIssuer())
        .issuedAt(issuedAt)
        .expiration(expiration)
        .signWith(signingKey, Jwts.SIG.HS256)
        .compact()
  }
}
