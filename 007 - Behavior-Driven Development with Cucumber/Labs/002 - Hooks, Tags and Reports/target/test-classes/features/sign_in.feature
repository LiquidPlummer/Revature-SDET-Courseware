Feature: Sign in
  As a registered shopper
  I want to sign in
  So that I can see my account

  Background:
    Given I am on the sign-in page

  Scenario: Signing in with the correct password
    When I sign in as "tester" with password "secret123"
    Then I see my account page

  Scenario Outline: Signing in with missing or wrong details
    When I sign in as "<username>" with password "<password>"
    Then I see the error "<error>"

    Examples:
      | username | password  | error                          |
      | tester   | wrong     | Wrong username or password.    |
      | someone  | secret123 | Wrong username or password.    |
      |          | secret123 | Enter a username and password. |
      | tester   |           | Enter a username and password. |
