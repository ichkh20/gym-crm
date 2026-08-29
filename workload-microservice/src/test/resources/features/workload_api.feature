@workload @summary
Feature: Trainer workload summary API

  @positive
  Scenario: returns a trainer's monthly summary
    Given a recorded workload of 90 minutes for trainer "Anna.Smith" in 2026-8
    And a valid token for "Anna.Smith"
    When the summary for "Anna.Smith" is requested
    Then the response status is 200
    And the summary reports 90 minutes for 2026-8

  @negative @security
  Scenario: rejects an unauthenticated request
    Given no authentication token
    When the summary for "Anna.Smith" is requested
    Then the response status is 401

  @negative
  Scenario: returns 404 for an unknown trainer
    Given a valid token for "Ghost.User"
    When the summary for "Ghost.User" is requested
    Then the response status is 404
