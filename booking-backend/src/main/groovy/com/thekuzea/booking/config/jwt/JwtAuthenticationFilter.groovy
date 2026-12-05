package com.thekuzea.booking.config.jwt

import io.jsonwebtoken.JwtException
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.security.core.userdetails.UserDetails
import org.springframework.security.core.userdetails.UserDetailsService
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource
import org.springframework.web.filter.OncePerRequestFilter

import jakarta.servlet.FilterChain
import jakarta.servlet.ServletException
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse

import com.thekuzea.booking.config.jwt.props.JwtProperties

class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final UserDetailsService userDetailsService
    private final JwtTokenUtil jwtTokenUtil
    private final JwtProperties jwtProperties

    JwtAuthenticationFilter(UserDetailsService userDetailsService, JwtTokenUtil jwtTokenUtil, JwtProperties jwtProperties) {
        this.userDetailsService = userDetailsService
        this.jwtTokenUtil = jwtTokenUtil
        this.jwtProperties = jwtProperties
    }

    @Override
    protected void doFilterInternal(HttpServletRequest req, HttpServletResponse res, FilterChain chain) throws IOException, ServletException {
        String header = req.getHeader(jwtProperties.header)
        String username = null
        String authToken = null

        if (header != null && header.startsWith(jwtProperties.tokenPrefix)) {
            authToken = header.substring(jwtProperties.tokenPrefix.length())

            try {
                username = jwtTokenUtil.getUsernameFromToken(authToken)
            } catch (JwtException | IllegalArgumentException e) {
                logger.warn("JWT authentication failed", e)
            }
        }
        if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {

            UserDetails userDetails = userDetailsService.loadUserByUsername(username)

            if (jwtTokenUtil.validateToken(authToken, userDetails)) {
                UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities())

                authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(req))
                logger.info("authenticated user " + username + ", setting security context")

                SecurityContextHolder.getContext().setAuthentication(authentication)
            }
        }

        chain.doFilter(req, res)
    }
}
