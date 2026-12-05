package com.thekuzea.booking.config.jwt.props

import jakarta.validation.constraints.Min
import jakarta.validation.constraints.NotBlank
import org.springframework.boot.context.properties.ConfigurationProperties
import org.springframework.validation.annotation.Validated

@Validated
@ConfigurationProperties(prefix = "booking.security.jwt")
class JwtProperties {

    @NotBlank
    String secret

    @NotBlank
    String issuer

    @Min(1L)
    long accessTokenValiditySeconds

    @NotBlank
    String header

    @NotBlank
    String tokenPrefix
}
