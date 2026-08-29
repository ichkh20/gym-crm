@gymcrm @registration
Feature: Trainee registration

  @positive
  Scenario: register a new trainee
    When a trainee "John" "Doe" registers
    Then the response status is 201
    And registration returns a username and password

  @negative
  Scenario: reject registration with a blank first name
    When a trainee registers with a blank first name
    Then the response status is 400
