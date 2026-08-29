@gymcrm @training
Feature: Training creation publishes to the report microservice

  @integration @positive
  Scenario: adding a training publishes a workload ADD event
    Given a training type "Cardio" exists
    And a registered trainer "Anna" "Smith" specializing in training type 1
    And a registered trainee "John" "Doe"
    When logging in with the generated credentials
    And a training "Morning" on "2026-08-01" for 60 minutes is added
    Then the response status is 200
    And a workload ADD event is published for the trainer
