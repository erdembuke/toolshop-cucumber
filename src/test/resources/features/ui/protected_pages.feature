@ui @auth
Feature: Protected pages

  @UI-AUTH-09
  Scenario: Guest opening the account page is sent to the login page
    When a guest opens the account page
    Then the login page should be displayed