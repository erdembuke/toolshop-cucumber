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

  @shared-account @UI-AUTH-02
  Scenario: Admin logs in with valid credentials
    When the admin logs in
    Then the admin dashboard should be displayed

  @negative @UI-AUTH-03
  Scenario: Login with a wrong password
    Given a registered customer
    When the customer logs in with a wrong password
    Then the login error should be "Invalid email or password"

  @negative
  Scenario Outline: Login form validation: <case>
    When the user logs in with email "<email>" and password "<password>"
    Then the <field> field error should be "<message>"

    @UI-AUTH-05
    Examples: Empty Fields
      | case                 | email            | password | field    | message              |
      | both empty, email    |                  |          | email    | Email is required    |
      | both empty, password |                  |          | password | Password is required |
      | empty email          |                  | abc123   | email    | Email is required    |
      | empty password       | test@example.com |          | password | Password is required |

    @UI-AUTH-06
    Examples: Malformed email
      | case             | email  | password | field | message                 |
      | no domain        | abc    | abc123   | email | Email format is invalid |
      | nothing after at | abc@   | abc123   | email | Email format is invalid |
      | no local part    | @x.com | abc123   | email | Email format is invalid |

    @UI-AUTH-23
    Examples: Too short password
      | case          | email            | password | field    | message                    |
      | one character | test@example.com | a        | password | Password length is invalid |

