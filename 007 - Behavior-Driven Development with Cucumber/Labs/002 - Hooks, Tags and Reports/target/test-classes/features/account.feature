Feature: Account
  As a signed-in shopper
  I want to sign out
  So that nobody else can use my account on this computer

  Scenario: Signing out
    Given I have signed in as "tester" with password "secret123"
    When I sign out
    Then I am back on the sign-in page
