package com.thekuzea.booking.ptf;

import io.gatling.javaapi.core.ScenarioBuilder;
import io.gatling.javaapi.core.Simulation;
import io.gatling.javaapi.http.HttpProtocolBuilder;

import java.util.List;
import java.util.Map;

import static io.gatling.javaapi.core.CoreDsl.StringBody;
import static io.gatling.javaapi.core.CoreDsl.rampUsers;
import static io.gatling.javaapi.core.CoreDsl.scenario;
import static io.gatling.javaapi.http.HttpDsl.http;
import static io.gatling.javaapi.http.HttpDsl.status;

public class BookingWriteSimulation extends Simulation {

  private final String authToken = PtfConfig.authToken();

  private final HttpProtocolBuilder httpProtocol = PtfConfig.httpProtocol();

  private final int users = PtfConfig.users();

  private final int rampDurationSeconds = PtfConfig.rampDurationSeconds();

  private final List<Map<String, Object>> bookingFixtures = PtfConfig.bookingFixtures();

  {
    if (users > bookingFixtures.size()) {
      throw new IllegalArgumentException(
        "PTF_USERS cannot exceed the number of rows in PTF_BOOKING_FIXTURES.");
    }

    ScenarioBuilder bookingScenario = scenario("Book a pre-provisioned seat once")
      .feed(bookingFixtures.iterator())
      .exec(http("Book seat")
        .post("/trips/book-for-profile")
        .header("Authorization", "Bearer " + authToken)
        .header("Content-Type", "application/json")
        .body(StringBody(
          "{\"tripId\":\"#{tripId}\",\"profileId\":\"#{profileId}\","
            + "\"column\":\"#{column}\",\"row\":#{row}}"))
        .check(status().is(202)));

    setUp(bookingScenario.injectOpen(rampUsers(users).during(rampDurationSeconds)))
      .protocols(httpProtocol);
  }
}
