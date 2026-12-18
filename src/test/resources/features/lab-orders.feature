@laborders
Feature: Lab orders
  A doctor orders lab tests against a booked appointment; the lab publishes the results with their
  reference ranges, and patients can list every order made for them.

  Scenario: Ordering tests for a booked appointment creates a lab order
    When I order lab tests for appointment "APT-500":
      | Full blood count |
      | Fasting glucose  |
      | Lipid profile    |
    Then the response status is 201
    And the response matches the schema "lab-order.json"
    And the "labOrderId" starts with "LAB-"
    And the response contains the fields:
      | appointmentId | APT-500 |
      | patientId     | PAT-100 |
      | status        | ORDERED |
    And the lab order has 3 tests
    And the results are expected 3 days after the order

  Scenario: Ordering tests for a cancelled appointment is refused
    When I order lab tests for appointment "APT-501":
      | Full blood count |
    Then the response status is 409
    And the error code is "APPOINTMENT_CANCELLED"

  Scenario: Ordering without any test is rejected
    When I order no lab tests for appointment "APT-500"
    Then the response status is 400
    And the error code is "VALIDATION_ERROR"
    And the response contains the fields:
      | error.fields[0] | tests |

  Scenario: A completed lab order carries its results with reference ranges
    When I fetch lab order "LAB-7000"
    Then the response status is 200
    And the response matches the schema "lab-order.json"
    And the response contains the fields:
      | status      | COMPLETED  |
      | completedOn | 2026-12-12 |
    And the lab order has 3 tests
    And the result for "Fasting glucose" is "6.8 mmol/L" flagged "HIGH"
    And the result for "Haemoglobin" is "14.2 g/dL" flagged "NORMAL"

  Scenario: Results of an order still being processed are not available yet
    When I fetch the results of lab order "LAB-7001"
    Then the response status is 409
    And the error code is "RESULTS_PENDING"
    And the error message is "Lab order LAB-7001 is still being processed"

  Scenario: A patient's lab orders are listed
    When I list the lab orders of patient "PAT-100"
    Then the response status is 200
    And the lab order list has 2 orders
    And every listed lab order belongs to patient "PAT-100"

  Scenario: An unknown lab order returns 404
    When I fetch lab order "LAB-0000"
    Then the response status is 404
    And the error code is "LAB_ORDER_NOT_FOUND"
    And the error message is "Lab order LAB-0000 not found"
