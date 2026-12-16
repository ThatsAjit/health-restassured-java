@prescriptions
Feature: Prescriptions
  A doctor prescribes medication against a booked appointment; patients can list their prescriptions
  and refill one until its refills are used up.

  Scenario: Prescribing for a booked appointment issues an active prescription valid for 30 days
    When I prescribe for appointment "APT-500":
      | medication | Amoxicillin        |
      | dosage     | 500 mg three times |
      | refills    | 2                  |
    Then the response status is 201
    And the response matches the schema "prescription.json"
    And the "prescriptionId" starts with "RX-"
    And the response contains the fields:
      | appointmentId    | APT-500            |
      | medication       | Amoxicillin        |
      | dosage           | 500 mg three times |
      | refillsRemaining | 2                  |
      | status           | ACTIVE             |
    And the prescription expires 30 days after it was issued

  Scenario: Prescribing for a cancelled appointment is refused
    When I prescribe for appointment "APT-501":
      | medication | Amoxicillin        |
      | dosage     | 500 mg three times |
    Then the response status is 409
    And the error code is "APPOINTMENT_CANCELLED"

  Scenario: Prescribing without a dosage is rejected
    When I prescribe for appointment "APT-500":
      | medication | Amoxicillin |
    Then the response status is 400
    And the error code is "VALIDATION_ERROR"
    And the response contains the fields:
      | error.fields[0] | dosage |

  Scenario: A patient's prescriptions are listed with their status
    When I list the prescriptions of patient "PAT-100"
    Then the response status is 200
    And the prescription list has 2 prescriptions
    And every listed prescription belongs to patient "PAT-100"
    And the response contains the fields:
      | prescriptions[0].medication | Atorvastatin |
      | prescriptions[0].status     | ACTIVE       |
      | prescriptions[1].status     | EXPIRED      |

  Scenario: The last refill uses the prescription up
    When I refill prescription "RX-700"
    Then the response status is 201
    And the response contains the fields:
      | refillsRemaining | 0 |
    When I refill prescription "RX-700"
    Then the response status is 409
    And the error code is "NO_REFILLS_LEFT"
    When I fetch prescription "RX-700"
    Then the response status is 200
    And the response contains the fields:
      | refillsRemaining | 0 |

  Scenario: An unknown prescription returns 404
    When I fetch prescription "RX-1"
    Then the response status is 404
    And the error code is "PRESCRIPTION_NOT_FOUND"
    And the error message is "Prescription RX-1 not found"

  Scenario: Prescriptions of an unknown patient return 404
    When I list the prescriptions of patient "PAT-999"
    Then the response status is 404
    And the error code is "PATIENT_NOT_FOUND"
