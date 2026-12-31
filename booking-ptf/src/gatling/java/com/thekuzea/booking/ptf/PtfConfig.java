package com.thekuzea.booking.ptf;

import java.io.IOException;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import io.gatling.javaapi.http.HttpProtocolBuilder;

import static io.gatling.javaapi.http.HttpDsl.http;

final class PtfConfig {

  private static final String BOOKING_FIXTURES_HEADER = "tripId,profileId,column,row";

  private PtfConfig() {
  }

  static HttpProtocolBuilder httpProtocol() {
    return http.baseUrl(requiredBaseUrl()).acceptHeader("application/json");
  }

  static String authToken() {
    String token = requiredEnv("PTF_AUTH_TOKEN");
    if (token.regionMatches(true, 0, "Bearer ", 0, "Bearer ".length())) {
      throw new IllegalArgumentException("PTF_AUTH_TOKEN must contain the raw token without the 'Bearer ' prefix.");
    }
    return token;
  }

  static int users() {
    return positiveIntEnv("PTF_USERS", 1);
  }

  static int rampDurationSeconds() {
    return positiveIntEnv("PTF_RAMP_SECONDS", 1);
  }

  static List<Map<String, Object>> bookingFixtures() {
    Path fixturePath = Path.of(requiredEnv("PTF_BOOKING_FIXTURES"));
    List<String> lines;
    try {
      lines = Files.readAllLines(fixturePath, StandardCharsets.UTF_8);
    } catch (IOException exception) {
      throw new IllegalStateException("Unable to read PTF_BOOKING_FIXTURES at " + fixturePath, exception);
    }

    if (lines.size() < 2 || !BOOKING_FIXTURES_HEADER.equals(lines.get(0))) {
      throw new IllegalArgumentException(
        "PTF_BOOKING_FIXTURES must start with the header: " + BOOKING_FIXTURES_HEADER);
    }

    List<Map<String, Object>> fixtures = new ArrayList<>();
    Set<String> seats = new HashSet<>();
    Set<String> profilesPerTrip = new HashSet<>();
    for (int lineNumber = 2; lineNumber <= lines.size(); lineNumber++) {
      String[] fields = lines.get(lineNumber - 1).split(",", -1);
      if (fields.length != 4) {
        throw new IllegalArgumentException("PTF_BOOKING_FIXTURES line " + lineNumber + " must have 4 columns.");
      }

      String tripId = fields[0].trim();
      String profileId = fields[1].trim();
      String column = fields[2].trim();
      String rowValue = fields[3].trim();
      if (tripId.isEmpty() || profileId.isEmpty() || column.length() != 1) {
        throw new IllegalArgumentException("PTF_BOOKING_FIXTURES line " + lineNumber + " contains an invalid value.");
      }

      int row;
      try {
        row = Integer.parseInt(rowValue);
      } catch (NumberFormatException exception) {
        throw new IllegalArgumentException("PTF_BOOKING_FIXTURES line " + lineNumber + " has an invalid row.", exception);
      }
      if (row <= 0) {
        throw new IllegalArgumentException("PTF_BOOKING_FIXTURES line " + lineNumber + " row must be positive.");
      }

      String seatKey = tripId + ":" + column + ":" + row;
      String profileKey = tripId + ":" + profileId;
      if (!seats.add(seatKey) || !profilesPerTrip.add(profileKey)) {
        throw new IllegalArgumentException(
          "PTF_BOOKING_FIXTURES must use a unique seat and profile for each trip (line " + lineNumber + ").");
      }

      fixtures.add(Map.of(
        "tripId", tripId,
        "profileId", profileId,
        "column", column,
        "row", row));
    }
    return List.copyOf(fixtures);
  }

  private static String requiredBaseUrl() {
    String baseUrl = requiredEnv("PTF_BASE_URL");
    URI uri = URI.create(baseUrl);
    if (!("http".equals(uri.getScheme()) || "https".equals(uri.getScheme())) || uri.getHost() == null) {
      throw new IllegalArgumentException("PTF_BASE_URL must use http:// or https://.");
    }
    return baseUrl;
  }

  private static String requiredEnv(String name) {
    String value = System.getenv(name);
    if (value == null || value.isBlank()) {
      throw new IllegalStateException(name + " must be set to run a booking-ptf simulation.");
    }
    return value.trim();
  }

  private static int positiveIntEnv(String name, int defaultValue) {
    String value = System.getenv(name);
    if (value == null || value.isBlank()) {
      return defaultValue;
    }
    int parsed;
    try {
      parsed = Integer.parseInt(value);
    } catch (NumberFormatException exception) {
      throw new IllegalArgumentException(name + " must be a positive integer.", exception);
    }
    if (parsed <= 0) {
      throw new IllegalArgumentException(name + " must be a positive integer.");
    }
    return parsed;
  }
}
