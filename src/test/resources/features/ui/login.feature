@ui @auth
Feature: Login page

  Background:
    Given the user is on the login page

  @negative @UI-AUTH-04
  Scenario: Login with an unregistered email
    When the user logs in with an unregistered email
    Then the login error should be "Invalid email or password"


