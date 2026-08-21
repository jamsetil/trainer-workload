@integration
Feature: Microservice integration via ActiveMQ
  As the gym-crm producer and trainer-workload consumer
  I want all messaging contracts verified
  So that cross-service workload sync is reliable

  @positive @jms-add
  Scenario: Gym-crm shaped ADD message updates MongoDB workload
    Given a gym-crm ADD workload message is published for username "int.add" firstName "Int" lastName "Add" duration 120 on date "2024-06-10"
    Then MongoDB should contain trainer "int.add" with duration 120 for year 2024 month 6

  @positive @jms-add
  Scenario: Repeated ADD messages accumulate monthly duration
    Given a gym-crm ADD workload message is published for username "int.acc" firstName "Int" lastName "Acc" duration 50 on date "2024-07-01"
    And a gym-crm ADD workload message is published for username "int.acc" firstName "Int" lastName "Acc" duration 25 on date "2024-07-15"
    Then MongoDB should contain trainer "int.acc" with duration 75 for year 2024 month 7

  @positive @jms-delete
  Scenario: Gym-crm shaped DELETE message decreases monthly duration
    Given a gym-crm ADD workload message is published for username "int.del" firstName "Int" lastName "Del" duration 100 on date "2024-08-01"
    Then MongoDB should contain trainer "int.del" with duration 100 for year 2024 month 8
    When a gym-crm DELETE workload message is published for username "int.del" firstName "Int" lastName "Del" duration 40 on date "2024-08-01"
    Then MongoDB should contain trainer "int.del" with duration 60 for year 2024 month 8

  @positive @jms-add
  Scenario: ADD for different months keeps separate summaries
    Given a gym-crm ADD workload message is published for username "int.months" firstName "Int" lastName "Months" duration 30 on date "2024-01-10"
    And a gym-crm ADD workload message is published for username "int.months" firstName "Int" lastName "Months" duration 45 on date "2024-02-10"
    Then MongoDB should contain trainer "int.months" with duration 30 for year 2024 month 1
    And MongoDB should contain trainer "int.months" with duration 45 for year 2024 month 2

  @negative @jms-dlq
  Scenario: Invalid workload message is routed to DLQ
    When an invalid gym-crm workload message is published for username "int.bad"
    Then a dead-letter message should be available for the invalid workload

  @negative @jms-dlq
  Scenario: Workload message without actionType is routed to DLQ
    When a gym-crm workload message without actionType is published for username "int.noaction"
    Then a dead-letter message should be available for the invalid workload

  @negative @jms-delete
  Scenario: DELETE for unknown trainer does not create a Mongo document
    When a gym-crm DELETE workload message is published for username "int.ghost" firstName "Ghost" lastName "User" duration 20 on date "2024-04-01"
    Then MongoDB should not contain trainer "int.ghost"
