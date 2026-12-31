package com.thekuzea.booking.ptf;

import io.gatling.javaapi.core.ScenarioBuilder;
import io.gatling.javaapi.core.Simulation;
import io.gatling.javaapi.http.HttpProtocolBuilder;

import static io.gatling.javaapi.core.CoreDsl.*;
import static io.gatling.javaapi.http.HttpDsl.*;

public class ReadOnlyApiSimulation extends Simulation {

  private final String authToken = PtfConfig.authToken();

  private final HttpProtocolBuilder httpProtocol = PtfConfig.httpProtocol();

  private final int users = PtfConfig.users();

  private final int rampDurationSeconds = PtfConfig.rampDurationSeconds();

  {
    ScenarioBuilder readOnlyScenario = scenario("Read-only booking API")
      .exec(http("List trips")
        .get("/trips?offset=0&size=25")
        .header("Authorization", "Bearer " + authToken)
        .check(status().is(200)))
      .pause(1)
      .exec(http("List locations")
        .get("/locations?offset=0&size=25")
        .header("Authorization", "Bearer " + authToken)
        .check(status().is(200)));

    setUp(readOnlyScenario.injectOpen(rampUsers(users).during(rampDurationSeconds)))
      .protocols(httpProtocol);
  }
}
