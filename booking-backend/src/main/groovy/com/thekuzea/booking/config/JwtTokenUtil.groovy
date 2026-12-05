package com.thekuzea.booking.config

import com.thekuzea.booking.model.entity.Constants
import com.thekuzea.booking.model.entity.Profile
import io.jsonwebtoken.Claims
import io.jsonwebtoken.Jwts
import io.jsonwebtoken.SignatureAlgorithm
import io.jsonwebtoken.security.Keys
import org.springframework.security.core.authority.SimpleGrantedAuthority
import org.springframework.security.core.userdetails.UserDetails
import org.springframework.stereotype.Component

import java.nio.charset.StandardCharsets
import java.security.MessageDigest
import java.util.function.Function
import javax.crypto.SecretKey

@Component
class JwtTokenUtil implements Serializable {

    static Date getExpirationDateFromToken(String token) {
        return getClaimFromToken(token, { obj -> obj.getExpiration() })
    }

    static String getUsernameFromToken(String token) {
        return getClaimFromToken(token, { obj -> obj.getSubject() })
    }

    static <T> T getClaimFromToken(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = getAllClaimsFromToken(token)
        return claimsResolver.apply(claims)
    }

    private static Claims getAllClaimsFromToken(String token) {
        return Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload()
    }

    static Boolean validateToken(String token, UserDetails userDetails) {
        final String username = getUsernameFromToken(token)
        return (username == userDetails.getUsername() && !isTokenExpired(token))
    }

    private static Boolean isTokenExpired(String token) {
        final Date expiration = getExpirationDateFromToken(token)
        return expiration.before(new Date())
    }

    static String generateToken(Profile profile) {
        return doGenerateToken(profile.getUsername())
    }

    private static String doGenerateToken(String subject) {

        Map<String, Object> claims = [
                scopes: [new SimpleGrantedAuthority("ROLE_USER")]
        ]

        return Jwts.builder()
                .claims(claims)
                .subject(subject)
                .issuer("http://localhost:8080")
                .issuedAt(new Date(System.currentTimeMillis()))
                .expiration(new Date(System.currentTimeMillis() + Constants.ACCESS_TOKEN_VALIDITY_SECONDS * 1000))
                .signWith(getSigningKey(), SignatureAlgorithm.HS256)
                .compact()
    }

    private static SecretKey getSigningKey() {
        byte[] digest = MessageDigest.getInstance("SHA-256")
                .digest(Constants.SIGNING_KEY.getBytes(StandardCharsets.UTF_8))
        return Keys.hmacShaKeyFor(digest)
    }
}
