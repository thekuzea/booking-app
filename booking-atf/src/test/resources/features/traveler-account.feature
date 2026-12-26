Feature: Traveler account access

  Scenario: A traveler can register and sign in
    Given a traveler opens the registration page
    When the traveler registers a new account
    Then the new account is accepted by the backend
    When the traveler signs in with the new account
    Then the authenticated trip search page is shown

  Scenario: Protected pages require authentication
    Given a traveler opens a protected trip page directly
    Then the traveler is redirected to sign in

  Scenario: A traveler cannot sign in with invalid credentials
    Given a traveler opens the sign in page
    When the traveler signs in with an unknown username and password
    Then a sign-in error is shown

  Scenario: Registration rejects mismatched passwords
    Given a traveler opens the registration page
    When the traveler enters mismatched registration passwords
    Then registration remains unavailable

  Scenario: A traveler can sign out
    Given a traveler opens the sign in page
    And a traveler account exists
    When the traveler signs in with the account
    And the traveler signs out
    Then the sign in link is shown

  Scenario: Traveler and admin manage trips, bookings, and roles
    Given a traveler account registration page is open
    When the traveler completes traveler registration
    And the traveler signs in with the new account
    And the traveler signs out
    And an administrator signs in
    And the administrator adds a unique plane
    And the administrator creates a unique trip
    And the administrator signs out
    And the traveler signs in with the new account
    And the traveler searches for the unique trip
    And the traveler books the first available seat
    And the traveler signs out
    And an administrator signs in
    And the administrator promotes the traveler
    And the administrator removes the traveler admin role
    Then the role management changes are confirmed
