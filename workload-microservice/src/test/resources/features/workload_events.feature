@workload @messaging
Feature: Trainer workload event processing

  @positive
  Scenario: a valid event updates the trainer summary
    When a workload ADD event of 60 minutes for trainer "Anna.Smith" on "2026-08-01" is published
    Then trainer "Anna.Smith" eventually has 60 minutes for 2026-8

  @negative
  Scenario: an invalid event is routed to the dead-letter queue
    When an invalid workload event with no username is published
    Then a message is routed to the dead-letter queue
    And no trainer workload is persisted

  @integration
  Scenario: a training event from gym-crm flows through to the REST summary
    Given a valid token for "Anna.Smith"
    When a workload ADD event of 90 minutes for trainer "Anna.Smith" on "2026-08-01" is published
    Then trainer "Anna.Smith" eventually has 90 minutes for 2026-8
    When the summary for "Anna.Smith" is requested
    Then the response status is 200
    And the summary reports 90 minutes for 2026-8
