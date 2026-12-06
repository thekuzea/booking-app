package com.thekuzea.booking.config

import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.context.properties.EnableConfigurationProperties
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.security.authentication.AuthenticationManager
import org.springframework.security.authentication.ProviderManager
import org.springframework.security.authentication.dao.DaoAuthenticationProvider
import org.springframework.security.config.Customizer
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity
import org.springframework.security.config.annotation.web.builders.HttpSecurity
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity
import org.springframework.security.config.http.SessionCreationPolicy
import org.springframework.security.core.userdetails.UserDetailsService
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.security.web.SecurityFilterChain
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter
import org.springframework.web.servlet.config.annotation.CorsRegistry
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer

import com.thekuzea.booking.config.jwt.JwtAuthenticationEntryPoint
import com.thekuzea.booking.config.jwt.JwtAuthenticationFilter
import com.thekuzea.booking.config.jwt.props.JwtProperties
import com.thekuzea.booking.config.jwt.JwtTokenUtil

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@EnableConfigurationProperties(JwtProperties)
class WebSecurityConfig implements WebMvcConfigurer {

    @Autowired
    JwtAuthenticationEntryPoint unauthorizedHandler

    @Bean
    PasswordEncoder encoder() {
        return new BCryptPasswordEncoder()
    }

    @Bean
    AuthenticationManager authenticationManager(UserDetailsService userDetailsService,
                                                PasswordEncoder passwordEncoder) {

        DaoAuthenticationProvider provider = new DaoAuthenticationProvider()
        provider.setUserDetailsService(userDetailsService)
        provider.setPasswordEncoder(passwordEncoder)
        return new ProviderManager(provider)
    }

    @Bean
    JwtAuthenticationFilter authenticationTokenFilterBean(UserDetailsService userDetailsService,
                                                          JwtTokenUtil jwtTokenUtil,
                                                          JwtProperties jwtProperties) {

        return new JwtAuthenticationFilter(userDetailsService, jwtTokenUtil, jwtProperties)
    }

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http, JwtAuthenticationFilter authenticationTokenFilter)
            throws Exception {

        http.cors(Customizer.withDefaults())
                .csrf { csrf -> csrf.disable() }
                .authorizeHttpRequests { auth ->
                    auth.requestMatchers("/tokens/generate-token", "/profiles/registration").permitAll()
                            .anyRequest().authenticated()
                }
                .exceptionHandling { exception ->
                    exception.authenticationEntryPoint(unauthorizedHandler)
                }
                .sessionManagement { session ->
                    session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                }
                .addFilterBefore(authenticationTokenFilter, UsernamePasswordAuthenticationFilter)

        return http.build()
    }

    @Override
    void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
                .allowedOrigins("http://localhost:8085")
                .allowedMethods(
                        "GET",
                        "POST",
                        "PUT",
                        "PATCH",
                        "DELETE",
                        "OPTIONS"
                )
                .allowedHeaders("*")
                .allowCredentials(true)
                .maxAge(3600)
    }
}
