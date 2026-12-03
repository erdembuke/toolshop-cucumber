@api @users
  Feature: Users API

    @smoke @API-USR-01
      Scenario: Register a new customer
        When a new customer is registered through the API
        Then the response status should be 201
        And the response should contain the registered email
        And the response should not contain a password