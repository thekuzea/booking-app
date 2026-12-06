package com.thekuzea.booking.config.jwt

import com.thekuzea.booking.config.jwt.props.JwtProperties
import com.thekuzea.booking.model.constant.DefaultProfileConstants
import io.jsonwebtoken.Claims
import io.jsonwebtoken.Jwts
import io.jsonwebtoken.SignatureAlgorithm
import io.jsonwebtoken.io.Decoders
import io.jsonwebtoken.security.Keys
import org.springframework.security.core.userdetails.UserDetails
import org.springframework.stereotype.Component

import java.util.function.Function
import javax.crypto.SecretKey

import com.thekuzea.booking.model.dto.LoginUserDto

@Component
class JwtTokenUtil {

    private final JwtProperties jwtProperties
    private final SecretKey signingKey

    JwtTokenUtil(JwtProperties jwtProperties) {
        this.jwtProperties = jwtProperties

        if (!jwtProperties.secret?.trim()) {
            throw new IllegalStateException("booking.security.jwt.secret must be configured")
        }

        this.signingKey = Keys.hmacShaKeyFor(Decoders.BASE64.decode(jwtProperties.secret))
    }

    String getUsernameFromToken(String token) {
        return getClaimFromToken(token, { obj -> obj.getSubject() })
    }

    <T> T getClaimFromToken(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = getAllClaimsFromToken(token)
        return claimsResolver.apply(claims)
    }

    private Claims getAllClaimsFromToken(String token) {
        return Jwts.parser()
                .verifyWith(signingKey)
                .requireIssuer(jwtProperties.issuer)
                .build()
                .parseSignedClaims(token)
                .getPayload()
    }

    boolean validateToken(String token, UserDetails userDetails) {
        final Claims claims = getAllClaimsFromToken(token)

        return claims.getSubject() == userDetails.getUsername() &&
                claims.getExpiration().after(new Date())
    }

    String generateToken(LoginUserDto loginUserDto) {
        return doGenerateToken(loginUserDto.getUsername())
    }

    private String doGenerateToken(String subject) {
        Map<String, Object> claims = [
                scopes: [DefaultProfileConstants.DEFAULT_PROFILE_ROLE]
        ]

        Date issuedAt = new Date()
        Date expiration = new Date(issuedAt.getTime() + jwtProperties.accessTokenValiditySeconds * 1000L)

        return Jwts.builder()
                .claims(claims)
                .subject(subject)
                .issuer(jwtProperties.issuer)
                .issuedAt(issuedAt)
                .expiration(expiration)
                .signWith(signingKey, SignatureAlgorithm.HS256)
                .compact()
    }
}
