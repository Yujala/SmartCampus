/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemSystem/Templates/Classes/Class.java to edit this template
 */
package com.yujala.resource;

import com.yujala.exception.RoomNotEmptyException;
import com.yujala.model.DataStore;
import com.yujala.model.Room;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.*;

/**
 * Part 2 - Room Management
 * Handles /api/v1/rooms
 */
@Path("/rooms")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class RoomResource {

    private final DataStore store = DataStore.getInstance();

    /**
     * GET /api/v1/rooms
     * Returns a comprehensive list of all rooms with HATEOAS links.
     */
    @GET
    public Response getAllRooms() {
        List<Map<String, Object>> result = new ArrayList<>();

        for (Room room : store.getRooms().values()) {
            result.add(buildRoomResponse(room));
        }

        return Response.ok(result).build();
    }

    /**
     * POST /api/v1/rooms
     * Creates a new room. Returns 201 Created with location info.
     */
    @POST
    public Response createRoom(Room room) {

        // Validate required fields
        if (room == null) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(buildError(400, "Bad Request", "Request body is required."))
                    .build();
        }

        if (room.getId() == null || room.getId().trim().isEmpty()) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(buildError(400, "Bad Request", "Field 'id' is required."))
                    .build();
        }

        if (room.getName() == null || room.getName().trim().isEmpty()) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(buildError(400, "Bad Request", "Field 'name' is required."))
                    .build();
        }

        // Check for duplicate
        if (store.getRooms().containsKey(room.getId())) {
            return Response.status(Response.Status.CONFLICT)
                    .entity(buildError(409, "Conflict",
                            "Room with id '" + room.getId() + "' already exists."))
                    .build();
        }

        // Ensure sensorIds list is initialised
        if (room.getSensorIds() == null) {
            room.setSensorIds(new ArrayList<>());
        }

        store.getRooms().put(room.getId(), room);

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("message", "Room created successfully.");
        response.put("room", buildRoomResponse(room));

        return Response.status(Response.Status.CREATED)
                .header("Location", "/api/v1/rooms/" + room.getId())
                .entity(response)
                .build();
    }

    /**
     * GET /api/v1/rooms/{roomId}
     * Returns detailed metadata for a specific room.
     */
    @GET
    @Path("/{roomId}")
    public Response getRoom(@PathParam("roomId") String roomId) {
        Room room = store.getRooms().get(roomId);

        if (room == null) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity(buildError(404, "Not Found",
                            "Room '" + roomId + "' does not exist."))
                    .build();
        }

        return Response.ok(buildRoomResponse(room)).build();
    }

    /**
     * PUT /api/v1/rooms/{roomId}
     * Updates room details (FULL CRUD support).
     */
    @PUT
    @Path("/{roomId}")
    public Response updateRoom(@PathParam("roomId") String roomId, Room updatedRoom) {

        Room existing = store.getRooms().get(roomId);

        if (existing == null) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity(buildError(404, "Not Found",
                            "Room '" + roomId + "' does not exist."))
                    .build();
        }

        if (updatedRoom == null) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(buildError(400, "Bad Request", "Request body is required."))
                    .build();
        }

        // Update fields
        if (updatedRoom.getName() != null && !updatedRoom.getName().trim().isEmpty()) {
            existing.setName(updatedRoom.getName());
        }

        existing.setCapacity(updatedRoom.getCapacity());

        return Response.ok(buildRoomResponse(existing)).build();
    }

    /**
     * DELETE /api/v1/rooms/{roomId}
     * Deletes a room. Blocked if room still has sensors assigned.
     * This operation is IDEMPOTENT: deleting a non-existent room returns 204.
     */
    @DELETE
    @Path("/{roomId}")
    public Response deleteRoom(@PathParam("roomId") String roomId) {
        Room room = store.getRooms().get(roomId);

        // Idempotent: if room doesn't exist, return 204
        if (room == null) {
            return Response.noContent().build();
        }

        // Business rule: cannot delete a room that still has sensors
        if (room.getSensorIds() != null && !room.getSensorIds().isEmpty()) {
            throw new RoomNotEmptyException(roomId, room.getSensorIds().size());
        }

        store.getRooms().remove(roomId);
        return Response.noContent().build();
    }

    // -----------------------------------------------------------------------
    // Helper methods
    // -----------------------------------------------------------------------

    private Map<String, Object> buildRoomResponse(Room room) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", room.getId());
        map.put("name", room.getName());
        map.put("capacity", room.getCapacity());
        map.put("sensorIds", room.getSensorIds());

        Map<String, String> links = new LinkedHashMap<>();
        links.put("self", "/api/v1/rooms/" + room.getId());
        links.put("sensors", "/api/v1/sensors");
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