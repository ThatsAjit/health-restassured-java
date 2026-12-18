package com.clinic.api.services;

import com.clinic.api.client.ApiClient;
import io.restassured.response.Response;

import java.util.List;
import java.util.Map;

import static io.restassured.RestAssured.given;

/** Clinic API: doctors, patients and appointments. */
public class ClinicService {

    private final ApiClient client;

    public ClinicService(ApiClient client) {
        this.client = client;
    }

    public Response doctors(String specialty) {
        var spec = given().spec(client.spec());
        if (specialty != null) {
            spec.queryParam("specialty", specialty);
        }
        return spec.get("/api/doctors");
    }

    public Response patient(String patientId) {
        return given().spec(client.spec()).get("/api/patients/{id}", patientId);
    }

    public Response registerPatient(Map<String, Object> patient) {
        return given().spec(client.spec()).body(patient).post("/api/patients");
    }

    public Response book(String patientId, String doctorId, String slot) {
        return given().spec(client.spec())
                .body(Map.of("patientId", patientId, "doctorId", doctorId, "slot", slot))
                .post("/api/appointments");
    }

    public Response appointment(String appointmentId) {
        return given().spec(client.spec()).get("/api/appointments/{id}", appointmentId);
    }

    public Response cancel(String appointmentId) {
        return given().spec(client.spec()).delete("/api/appointments/{id}", appointmentId);
    }

    /** POST /api/prescriptions with appointmentId, medication, dosage and refills. */
    public Response prescribe(String appointmentId, Map<String, Object> prescription) {
        Map<String, Object> body = new java.util.LinkedHashMap<>();
        body.put("appointmentId", appointmentId);
        body.putAll(prescription);
        return given().spec(client.spec()).body(body).post("/api/prescriptions");
    }

    public Response prescription(String prescriptionId) {
        return given().spec(client.spec()).get("/api/prescriptions/{id}", prescriptionId);
    }

    public Response refill(String prescriptionId) {
        return given().spec(client.spec()).post("/api/prescriptions/{id}/refills", prescriptionId);
    }

    /** POST /api/appointments/{id}/lab-orders with the list of tests to run. */
    public Response orderLabTests(String appointmentId, List<String> tests) {
        return given().spec(client.spec()).body(Map.of("tests", tests)).post("/api/appointments/{id}/lab-orders", appointmentId);
    }

    public Response labOrder(String labOrderId) {
        return given().spec(client.spec()).get("/api/lab-orders/{id}", labOrderId);
    }

    public Response labResults(String labOrderId) {
        return given().spec(client.spec()).get("/api/lab-orders/{id}/results", labOrderId);
    }

    public Response labOrdersOf(String patientId) {
        return given().spec(client.spec()).get("/api/patients/{id}/lab-orders", patientId);
    }

    public Response prescriptionsOf(String patientId) {
        return given().spec(client.spec()).get("/api/patients/{id}/prescriptions", patientId);
    }
}
