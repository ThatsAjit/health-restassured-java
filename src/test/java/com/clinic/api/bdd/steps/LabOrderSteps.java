package com.clinic.api.bdd.steps;

import com.clinic.api.bdd.support.ScenarioContext;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.restassured.response.Response;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

/** Lab orders placed against an appointment, their results and the per-patient list. */
public class LabOrderSteps {

    private final ScenarioContext ctx;

    public LabOrderSteps(ScenarioContext ctx) {
        this.ctx = ctx;
    }

    @When("I order lab tests for appointment {string}:")
    public void iOrderLabTestsForAppointment(String appointmentId, List<String> tests) {
        ctx.lastResponse(ctx.api().orderLabTests(appointmentId, tests));
    }

    @When("I order no lab tests for appointment {string}")
    public void iOrderNoLabTestsForAppointment(String appointmentId) {
        ctx.lastResponse(ctx.api().orderLabTests(appointmentId, List.of()));
    }

    @When("I fetch lab order {string}")
    public void iFetchLabOrder(String labOrderId) {
        ctx.lastResponse(ctx.api().labOrder(labOrderId));
    }

    @When("I fetch the results of lab order {string}")
    public void iFetchTheResultsOfLabOrder(String labOrderId) {
        ctx.lastResponse(ctx.api().labResults(labOrderId));
    }

    @When("I list the lab orders of patient {string}")
    public void iListTheLabOrdersOfPatient(String patientId) {
        ctx.lastResponse(ctx.api().labOrdersOf(patientId));
    }

    @Then("the lab order has {int} tests")
    public void theLabOrderHasTests(int count) {
        List<Object> tests = ctx.lastResponse().path("tests");
        assertEquals(tests.size(), count, "tests.size in " + ctx.lastResponse().asString());
    }

    @Then("the results are expected {int} days after the order")
    public void theResultsAreExpectedDaysAfterTheOrder(int days) {
        Response r = ctx.lastResponse();
        LocalDate ordered = LocalDate.parse(r.path("orderedOn"));
        LocalDate expected = LocalDate.parse(r.path("resultsExpectedOn"));
        assertEquals(expected, ordered.plusDays(days), "resultsExpectedOn for orderedOn " + ordered);
    }

    /** The value is written as "<value> <unit>", e.g. "6.8 mmol/L". */
    @Then("the result for {string} is {string} flagged {string}")
    public void theResultForIsFlagged(String test, String valueWithUnit, String flag) {
        List<Map<String, String>> results = ctx.lastResponse().path("results");
        Map<String, String> result = results.stream().filter(x -> test.equals(x.get("test"))).findFirst()
                .orElseThrow(() -> new AssertionError("No result for " + test + " in " + results));
        assertEquals(result.get("value") + " " + result.get("unit"), valueWithUnit, "Result of " + test);
        assertEquals(result.get("flag"), flag, "Flag of " + test);
        assertTrue(result.get("referenceRange") != null && !result.get("referenceRange").isBlank(), "Reference range of " + test);
    }

    @Then("the lab order list has {int} orders")
    public void theLabOrderListHasOrders(int count) {
        List<Object> orders = ctx.lastResponse().path("labOrders");
        assertEquals(orders.size(), count, "labOrders.size");
    }

    @Then("every listed lab order belongs to patient {string}")
    public void everyListedLabOrderBelongsToPatient(String patientId) {
        List<String> owners = ctx.lastResponse().path("labOrders.patientId");
        assertEquals(owners.stream().distinct().toList(), List.of(patientId), "labOrders.patientId");
    }
}
