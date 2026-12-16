package com.clinic.api.bdd.steps;

import com.clinic.api.bdd.support.ScenarioContext;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.restassured.response.Response;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.testng.Assert.assertEquals;

/** Prescriptions issued for an appointment, listed per patient and refilled until none are left. */
public class PrescriptionSteps {

    private final ScenarioContext ctx;

    public PrescriptionSteps(ScenarioContext ctx) {
        this.ctx = ctx;
    }

    /** Table keys: medication, dosage, refills (a number). */
    @When("I prescribe for appointment {string}:")
    public void iPrescribeForAppointment(String appointmentId, Map<String, String> fields) {
        Map<String, Object> body = new LinkedHashMap<>();
        fields.forEach((k, v) -> body.put(k, k.equals("refills") ? Integer.parseInt(v) : v));
        ctx.lastResponse(ctx.api().prescribe(appointmentId, body));
    }

    @When("I fetch prescription {string}")
    public void iFetchPrescription(String prescriptionId) {
        ctx.lastResponse(ctx.api().prescription(prescriptionId));
    }

    @When("I refill prescription {string}")
    public void iRefillPrescription(String prescriptionId) {
        ctx.lastResponse(ctx.api().refill(prescriptionId));
    }

    @When("I list the prescriptions of patient {string}")
    public void iListThePrescriptionsOfPatient(String patientId) {
        ctx.lastResponse(ctx.api().prescriptionsOf(patientId));
    }

    @Then("the prescription expires {int} days after it was issued")
    public void thePrescriptionExpiresDaysAfterItWasIssued(int days) {
        Response r = ctx.lastResponse();
        LocalDate issued = LocalDate.parse(r.path("issuedOn"));
        LocalDate expires = LocalDate.parse(r.path("expiresOn"));
        assertEquals(expires, issued.plusDays(days), "expiresOn for issuedOn " + issued);
    }

    @Then("the prescription list has {int} prescriptions")
    public void thePrescriptionListHasPrescriptions(int count) {
        List<Object> prescriptions = ctx.lastResponse().path("prescriptions");
        assertEquals(prescriptions.size(), count, "prescriptions.size");
    }

    @Then("every listed prescription belongs to patient {string}")
    public void everyListedPrescriptionBelongsToPatient(String patientId) {
        List<String> owners = ctx.lastResponse().path("prescriptions.patientId");
        assertEquals(owners.stream().distinct().toList(), List.of(patientId), "prescriptions.patientId");
    }
}
