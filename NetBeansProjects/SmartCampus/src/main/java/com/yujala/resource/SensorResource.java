/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemSystem/Templates/Classes/Class.java to edit this template
 */
package com.yujala.resource;

import com.yujala.exception.LinkedResourceNotFoundException;
import com.yujala.model.DataStore;
import com.yujala.model.Sensor;
import com.yujala.model.Room;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Part 3 - Sensor Operations
 * Handles /api/v1/sensors
 */
@Path("/sensors")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class SensorResource {

    private final DataStore store = DataStore.getInstance();

    /**
     * GET /api/v1/sensors
     * GET /api/v1/sensors?type=CO2
     * Returns all sensors, optionally filtered by type query parameter.
     */
    @GET
    public Response getAllSensors(@QueryParam("type") String type) {
        Collection<Sensor> all = store.getSensors().values();

        List<Sensor> filtered;
        if (type != null && !type.trim().isEmpty()) {
            filtered = all.stream()
                    .filter(s -> s.getType().equalsIgnoreCase(type.trim()))
                    .collect(Collectors.toList());
        } else {
            filtered = new ArrayList<>(all);
        }

        List<Map<String, Object>> result = new ArrayList<>();
        for (Sensor s : filtered) {
            result.add(buildSensorResponse(s));
        }

        return Response.ok(result).build();
    }

    /**
     * POST /api/v1/sensors
     * Registers a new sensor. Validates that the referenced roomId exists.
     * Uses @Consumes(APPLICATION_JSON) - sending any other Content-Type returns 415.
     */
    @POST
    public Response createSensor(Sensor sensor) {

        // Validate body
        if (sensor == null) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(buildError(400, "Bad Request", "Request body is required."))
                    .build();
        }

        if (sensor.getId() == null || sensor.getId().trim().isEmpty()) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(buildError(400, "Bad Request", "Field 'id' is required."))
                    .build();
        }

        if (sensor.getRoomId() == null || sensor.getRoomId().trim().isEmpty()) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(buildError(400, "Bad Request", "Field 'roomId' is required."))
                    .build();
        }

        if (sensor.getType() == null || sensor.getType().trim().isEmpty()) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(buildError(400, "Bad Request", "Field 'type' is required."))
                    .build();
        }

        // Part 3.1 - Validate that the roomId actually exists
        if (!store.getRooms().containsKey(sensor.getRoomId())) {
            throw new LinkedResourceNotFoundException("Room", sensor.getRoomId());
        }

        // Duplicate check
        if (store.getSensors().containsKey(sensor.getId())) {
            return Response.status(Response.Status.CONFLICT)
                    .entity(buildError(409, "Conflict", "Sensor '" + sensor.getId() + "' already exists."))
                    .build();
        }

        // Default status to ACTIVE if not provided
        if (sensor.getStatus() == null || sensor.getStatus().trim().isEmpty()) {
            sensor.setStatus("ACTIVE");
        }

        // Validate status value
        String status = sensor.getStatus().toUpperCase();
        if (!status.equals("ACTIVE") && !status.equals("MAINTENANCE") && !status.equals("OFFLINE")) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(buildError(400, "Bad Request", "Status must be ACTIVE, MAINTENANCE, or OFFLINE."))
                    .build();
        }
        sensor.setStatus(status);

        // Persist sensor
        store.getSensors().put(sensor.getId(), sensor);

        // Link sensor to its room
        store.getRooms().get(sensor.getRoomId()).getSensorIds().add(sensor.getId());

        // Initialise readings list for this sensor
        store.getSensorReadings().put(sensor.getId(), new ArrayList<>());

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("message", "Sensor created successfully.");
        response.put("sensor", buildSensorResponse(sensor));

        return Response.status(Response.Status.CREATED)
                .header("Location", "/api/v1/sensors/" + sensor.getId())
                .entity(response)
                .build();
    }

    /**
     * GET /api/v1/sensors/{sensorId}
     * Returns a specific sensor by ID.
     */
    @GET
    @Path("/{sensorId}")
    public Response getSensor(@PathParam("sensorId") String sensorId) {
        Sensor sensor = store.getSensors().get(sensorId);

        if (sensor == null) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity(buildError(404, "Not Found", "Sensor '" + sensorId + "' does not exist."))
                    .build();
        }

        return Response.ok(buildSensorResponse(sensor)).build();
    }

    /**
     * DELETE /api/v1/sensors/{sensorId}
     * Removes a sensor and unlinks it from its room.
     */
    @DELETE
    @Path("/{sensorId}")
    public Response deleteSensor(@PathParam("sensorId") String sensorId) {
        Sensor sensor = store.getSensors().get(sensorId);

        if (sensor == null) {
            return Response.noContent().build(); // idempotent
        }

        // Unlink from room
        if (sensor.getRoomId() != null) {
            Room room = store.getRooms().get(sensor.getRoomId());
            if (room != null) {
                room.getSensorIds().remove(sensorId);
            }
        }

        store.getSensors().remove(sensorId);
        store.getSensorReadings().remove(sensorId);

        return Response.noContent().build();
    }

    /**
     * Part 4.1 - Sub-Resource Locator.
     *
     * @Path but NO HTTP verb annotation — JAX-RS delegates the remainder of the
     * path (/readings, /readings/{id}) to SensorReadingResource.
     *
     * This pattern keeps SensorResource focused on sensor CRUD while
     * SensorReadingResource handles reading history independently.
     * Each class has a single responsibility and can be tested in isolation.
     */
    @Path("/{sensorId}/readings")
    public SensorReadingResource getReadingsResource(@PathParam("sensorId") String sensorId) {
        return new SensorReadingResource(sensorId);
    }

    // -----------------------------------------------------------------------
    // Helper methods
    // -----------------------------------------------------------------------

    private Map<String, Object> buildSensorResponse(Sensor s) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", s.getId());
        map.put("type", s.getType());
        map.put("status", s.getStatus());
        map.put("currentValue", s.getCurrentValue());
        map.put("roomId", s.getRoomId());

        Map<String, String> links = new LinkedHashMap<>();
        links.put("self", "/api/v1/sensors/" + s.getId());
        links.put("readings", "/api/v1/sensors/" + s.getId() + "/readings");
        links.put("room", "/api/v1/rooms/" + s.getRoomId());
        map.put("_links", links);

        return map;
    }

    private Map<String, Object> buildError(int status, String error, String message) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("status", status);
        map.put("error", error);
        map.put("message", message);
        return map;
    }
}