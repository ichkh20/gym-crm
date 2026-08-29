@gymcrm @auth
Feature: Authentication and permissions

  @positive @login
  Scenario: login with valid credentials returns a token
    Given a registered trainee "John" "Doe"
    When logging in with the generated credentials
    Then the response status is 200
    And a token is issued

  @negative @login
  Scenario: login with a wrong password is rejected
    Given a registered trainee "John" "Doe"
    When logging in with a wrong password
    Then the response status is 401

  @negative @security
  Scenario: a protected endpoint rejects an unauthenticated request
    Given a registered trainee "John" "Doe"
    When requesting the trainee profile without a token
    Then the response status is 401

  @positive @security
  Scenario: an authenticated user can access a protected endpoint
    Given a registered trainee "John" "Doe"
    When logging in with the generated credentials
    And requesting the trainee profile with the token
    Then the response status is 200
