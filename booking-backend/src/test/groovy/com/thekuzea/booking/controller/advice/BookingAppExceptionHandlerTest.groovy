package com.thekuzea.booking.controller.advice

import io.github.resilience4j.ratelimiter.RequestNotPermitted
import io.github.resilience4j.ratelimiter.RateLimiterConfig
import io.github.resilience4j.ratelimiter.RateLimiter
import org.junit.jupiter.api.Test
import org.springframework.http.HttpStatus

import com.thekuzea.booking.model.exception.PlaneAlreadyExistsException

import static org.junit.jupiter.api.Assertions.assertEquals

class BookingAppExceptionHandlerTest {

  @Test
  void handlesRateLimitedRequestsAsTooManyRequests() {
    final BookingAppExceptionHandler exceptionHandler = new BookingAppExceptionHandler()
    final RateLimiter rateLimiter = RateLimiter.of("test", RateLimiterConfig.custom()
        .limitForPeriod(1)
        .limitRefreshPeriod(java.time.Duration.ofSeconds(1))
        .timeoutDuration(java.time.Duration.ZERO)
        .build())
    rateLimiter.acquirePermission()

    final def response = exceptionHandler.handleRequestNotPermitted(
        RequestNotPermitted.createRequestNotPermitted(rateLimiter)
    )

    assertEquals(HttpStatus.TOO_MANY_REQUESTS, response.getStatusCode())
    assertEquals("TOO_MANY_REQUESTS", response.getBody().getDescription())
  }

  @Test
  void handlesExistingPlaneAsConflict() {
    final BookingAppExceptionHandler exceptionHandler = new BookingAppExceptionHandler()

    final def response = exceptionHandler.handlePlaneAlreadyExistsException(
        new PlaneAlreadyExistsException("Airbus A320")
    )

    assertEquals(HttpStatus.CONFLICT, response.getStatusCode())
    assertEquals("PLANE_ALREADY_EXISTS", response.getBody().getDescription())
  }
}
