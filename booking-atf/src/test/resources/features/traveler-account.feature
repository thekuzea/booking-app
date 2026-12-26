Feature: Traveler account access

  Scenario: A traveler can register and sign in
    Given a traveler opens the registration page
    When the traveler registers a new account
    Then the new account is accepted by the backend
    When the traveler signs in with the new account
    Then the authenticated trip search page is shown
