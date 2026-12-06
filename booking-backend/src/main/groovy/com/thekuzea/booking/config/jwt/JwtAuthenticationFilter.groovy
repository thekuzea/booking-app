package com.thekuzea.booking.config.jwt

import groovy.transform.TupleConstructor
import groovy.util.logging.Slf4j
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

@Slf4j
@TupleConstructor(includeFields = true, defaults = false)

class JwtAuthenticationFilter extends OncePerRequestFilter {

  private final UserDetailsService userDetailsService

  private final JwtTokenUtil jwtTokenUtil

  private final JwtProperties jwtProperties

  @Override
  protected void doFilterInternal(final HttpServletRequest req, final HttpServletResponse res, final FilterChain chain)
      throws IOException, ServletException {

    String header = req.getHeader(jwtProperties.getHeader())
    String username = null
    String authToken = null

    if (header != null && header.startsWith(jwtProperties.getTokenPrefix())) {
      authToken = header.substring(jwtProperties.getTokenPrefix().length())

      try {
        username = jwtTokenUtil.getUsernameFromToken(authToken)
      } catch (JwtException | IllegalArgumentException e) {
        log.warn("JWT authentication failed", e)
      }
    }

    if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
      final UserDetails userDetails = userDetailsService.loadUserByUsername(username)

      if (jwtTokenUtil.validateToken(authToken, userDetails)) {
        final UsernamePasswordAuthenticationToken authentication =
            new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities())

        authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(req))
        log.info("Authenticated user " + username + ", setting security context")

        SecurityContextHolder.getContext().setAuthentication(authentication)
      }
    }

    chain.doFilter(req, res)
  }
}
