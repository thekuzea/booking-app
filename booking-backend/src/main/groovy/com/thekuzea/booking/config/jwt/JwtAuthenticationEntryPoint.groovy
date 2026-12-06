package com.thekuzea.booking.config.jwt

import org.springframework.security.core.AuthenticationException
import org.springframework.security.web.AuthenticationEntryPoint
import org.springframework.stereotype.Component

import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse

@Component
class JwtAuthenticationEntryPoint implements AuthenticationEntryPoint, Serializable {

  @Override
  void commence(final HttpServletRequest request,
                final HttpServletResponse response,
                final AuthenticationException authException) throws IOException {

    response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Unauthorized")
  }
}
