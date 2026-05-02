/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.yujala.resource;

import com.yujala.exception.SensorUnavailableException;
import com.yujala.model.DataStore;
import com.yujala.model.Sensor;
import com.yujala.model.SensorReading;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.*;

/**
 * Part 4 - Sub-Resource: Sensor Readings
 * Handles /api/v1/sensors/{sensorId}/readings
 *
 * Instantiated via sub-resource locator in SensorResource.
 * Receives sensorId as constructor argument (already validated).
 */
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class SensorReadingResource {

    private final String sensorId;
    private final DataStore store = DataStore.getInstance();

    public SensorReadingResource(String sensorId) {
        this.sensorId = sensorId;
    }

    /**
     * GET /api/v1/sensors/{sensorId}/readings
     * Returns the full reading history for this sensor.
     */
    @GET
    public Response getReadings() {

        // Validate sensor exists (extra safety)
        Sensor sensor = store.getSensors().get(sensorId);
        if (sensor == null) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity(buildError(404, "Not Found", "Sensor '" + sensorId + "' does not exist."))
                    .build();
        }

        List<SensorReading> readings = store.getSensorReadings()
                .getOrDefault(sensorId, new ArrayList<>());

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("sensorId", sensorId);
        response.put("count", readings.size());
        response.put("readings", readings);

        Map<String, String> links = new LinkedHashMap<>();
        links.put("self", "/api/v1/sensors/" + sensorId + "/readings");
        links.put("sensor", "/api/v1/sensors/" + sensorId);
        response.put("_links", links);

        return Response.ok(response).build();
    }

    /**
     * POST /api/v1/sensors/{sensorId}/readings
     * Appends a new reading for this sensor.
     *
     * Side effect: updates the parent sensor's currentValue field.
     * State constraint: sensors with status MAINTENANCE cannot accept readings (403).
     */
    @POST
    public Response addReading(SensorReading reading) {

        Sensor sensor = store.getSensors().get(sensorId);

        // Validate sensor exists
        if (sensor == null) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity(buildError(404, "Not Found", "Sensor '" + sensorId + "' does not exist."))
                    .build();
        }

        // Part 5.3 - State Constraint: block readings for MAINTENANCE sensors
        if ("MAINTENANCE".equalsIgnoreCase(sensor.getStatus())) {
            throw new SensorUnavailableException(sensorId);
        }

        // Validate body
        if (reading == null) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(buildError(400, "Bad Request", "Reading body with 'value' field is required."))
                    .build();
        }

        // Auto-generate id and timestamp if not provided
        if (reading.getId() == null || reading.getId().trim().isEmpty()) {
            reading.setId(UUID.randomUUID().toString());
        }
        if (reading.getTimestamp() == 0) {
            reading.setTimestamp(System.currentTimeMillis());
        }

        // Persist reading
        store.getSensorReadings()
                .computeIfAbsent(sensorId, k -> new ArrayList<>())
                .add(reading);

        // Part 4.2 - Side effect: update parent sensor's currentValue for data consistency
        sensor.setCurrentValue(reading.getValue());

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("message", "Reading recorded successfully.");
        response.put("reading", reading);
        response.put("sensorCurrentValue", sensor.getCurrentValue());

        Map<String, String> links = new LinkedHashMap<>();
        links.put("self", "/api/v1/sensors/" + sensorId + "/readings/" + reading.getId());
        links.put("all", "/api/v1/sensors/" + sensorId + "/readings");
        links.put("sensor", "/api/v1/sensors/" + sensorId);
        response.put("_links", links);

        return Response.status(Response.Status.CREATED)
                .header("Location", "/api/v1/sensors/" + sensorId + "/readings/" + reading.getId())
                .entity(response)
                .build();
    }

    /**
     * GET /api/v1/sensors/{sensorId}/readings/{readingId}
     * Returns a specific reading by ID.
     */
    @GET
    @Path("/{readingId}")
    public Response getReading(@PathParam("readingId") String readingId) {

        List<SensorReading> readings = store.getSensorReadings()
                .getOrDefault(sensorId, new ArrayList<>());

        return readings.stream()
                .filter(r -> readingId.equals(r.getId()))
                .findFirst()
                .map(r -> Response.ok(r).build())
                .orElse(Response.status(Response.Status.NOT_FOUND)
                        .entity(buildError(404, "Not Found",
                                "Reading '" + readingId + "' not found for sensor '" + sensorId + "'."))
                        .build());
    }

    // -----------------------------------------------------------------------
    // Helper
    // -----------------------------------------------------------------------

    private Map<String, Object> buildError(int status, String error, String message) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("status", status);
        map.put("error", error);
        map.put("message", message);
        return map;
    }
}