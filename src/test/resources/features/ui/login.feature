@ui @auth
Feature: Login page

  Background:
    Given the user is on the login page

  @negative @UI-AUTH-04
  Scenario: Login with an unregistered email
    When the user logs in with an unregistered email
    Then the login error should be "Invalid email or password"

  @smoke @UI-AUTH-01
  Scenario: Customer logs in with valid credentials
    Given a registered customer
    When the customer logs in
    Then the account page should be displayed

  @negative @UI-AUTH-03
  Scenario: Login with a wrong password
    Given a registered customer
    When the customer logs in with a wrong password
    Then the login error should be "Invalid email or password"

