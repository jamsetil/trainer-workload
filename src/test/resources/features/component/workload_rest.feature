@component
Feature: Trainer workload REST API
  As a client of the trainer-workload microservice
  I want full REST workload coverage
  So that all happy and failure paths are verified

  Background:
    Given a valid JWT token for user "cucumber.user"

  @positive @workload-add @workload-get
  Scenario: Add workload and read monthly summary
    When I add trainer workload for username "comp.add" firstName "Comp" lastName "Add" duration 90 on date "2024-06-15"
    Then the response status should be 200
    When I get monthly workload for username "comp.add" year 2024 month 6
    Then the response status should be 200
    And the monthly training summary duration should be 90

  @positive @workload-add
  Scenario: Accumulate duration on repeated ADD for same month
    When I add trainer workload for username "comp.acc" firstName "Acc" lastName "User" duration 40 on date "2024-06-10"
    And I add trainer workload for username "comp.acc" firstName "Acc" lastName "User" duration 60 on date "2024-06-20"
    Then the response status should be 200
    When I get monthly workload for username "comp.acc" year 2024 month 6
    Then the monthly training summary duration should be 100

  @positive @workload-delete @workload-get
  Scenario: Delete workload decreases monthly duration
    When I add trainer workload for username "comp.del" firstName "Del" lastName "User" duration 120 on date "2024-05-01"
    And I delete trainer workload for username "comp.del" firstName "Del" lastName "User" duration 50 on date "2024-05-01"
    Then the response status should be 200
    When I get monthly workload for username "comp.del" year 2024 month 5
    Then the monthly training summary duration should be 70

  @positive @workload-get
  Scenario: Monthly workload returns zero when month has no trainings
    When I add trainer workload for username "comp.zero" firstName "Zero" lastName "User" duration 30 on date "2024-03-01"
    And I get monthly workload for username "comp.zero" year 2024 month 4
    Then the response status should be 200
    And the monthly training summary duration should be 0

  @positive @workload-search
  Scenario: Search trainer by name after add
    When I add trainer workload for username "comp.search" firstName "Search" lastName "Trainer" duration 45 on date "2024-07-01"
    Then the response status should be 200
    When I search trainers by firstName "Search" and lastName "Trainer"
    Then the response status should be 200
    And the search result should contain username "comp.search"

  @positive @workload-search
  Scenario: Search returns empty list when no trainer matches
    When I search trainers by firstName "Nobody" and lastName "Here"
    Then the response status should be 200
    And the search result should be empty

  @negative @workload-add
  Scenario: Reject add when request body is invalid
    When I add trainer workload with blank username
    Then the response status should be 400

  @negative @workload-add
  Scenario: Reject add when training duration is not positive
    When I add trainer workload for username "comp.bad" firstName "Bad" lastName "Dur" duration 0 on date "2024-06-15"
    Then the response status should be 400

  @negative @workload-get
  Scenario: Reject monthly workload for unknown trainer
    When I get monthly workload for username "missing.trainer" year 2024 month 6
    Then the response status should be 404

  @negative @workload-delete
  Scenario: Reject delete when trainer does not exist
    When I delete trainer workload for username "ghost.trainer" firstName "Ghost" lastName "Trainer" duration 30 on date "2024-06-15"
    Then the response status should be 404

  @negative @workload-delete
  Scenario: Reject delete when monthly duration is insufficient
    When I add trainer workload for username "comp.insuf" firstName "Insuf" lastName "User" duration 30 on date "2024-09-01"
    And I delete trainer workload for username "comp.insuf" firstName "Insuf" lastName "User" duration 90 on date "2024-09-01"
    Then the response status should be 400

  @negative @workload-get
  Scenario: Reject monthly workload when month is out of range
    When I get monthly workload for username "comp.add" year 2024 month 13
    Then the response status should be 400

  @negative @workload-search
  Scenario: Reject search when first name is blank
    When I search trainers by firstName " " and lastName "Trainer"
    Then the response status should be 400

  @negative @permissions @workload-get
  Scenario: Reject request without JWT
    When I get monthly workload for username "comp.add" year 2024 month 6 without authentication
    Then the response status should be 401

  @negative @permissions @workload-get
  Scenario: Reject request with invalid JWT
    When I get monthly workload for username "comp.add" year 2024 month 6 with bearer token "invalid.jwt.token"
    Then the response status should be 401
