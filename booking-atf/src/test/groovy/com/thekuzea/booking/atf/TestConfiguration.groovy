package com.thekuzea.booking.atf

final class TestConfiguration {
  private TestConfiguration() {
  }

  static String frontendBaseUrl() {
    baseUrl('booking.atf.frontend.url', 'ATF_FRONTEND_URL', 'http://localhost:8085')
  }

  static String backendBaseUrl() {
    baseUrl('booking.atf.backend.url', 'ATF_BACKEND_URL', 'http://localhost:8080')
  }

  static String adminUsername() {
    configuredValue('booking.atf.admin.username', 'ATF_ADMIN_USERNAME', 'admin')
  }

  static String adminPassword() {
    configuredValue('booking.atf.admin.password', 'ATF_ADMIN_PASSWORD', 'admin')
  }

  private static String configuredValue(String property, String environmentVariable, String defaultValue) {
    String value = System.getProperty(property)
    if (!value?.trim()) {
      value = System.getenv(environmentVariable)
    }
    value?.trim() ?: defaultValue
  }

  private static String baseUrl(String property, String environmentVariable, String defaultValue) {
    String value = System.getProperty(property)
    if (!value?.trim()) {
      value = System.getenv(environmentVariable)
    }
    if (!value?.trim()) {
      value = defaultValue
    }

    URI uri = URI.create(value)
    if (!uri.isAbsolute() || uri.getHost() == null
        || !(uri.getScheme() in ['http', 'https'])) {
      throw new IllegalArgumentException("${property} must be an absolute HTTP(S) URL.")
    }
    value.replaceAll('/+$', '')
  }
}
