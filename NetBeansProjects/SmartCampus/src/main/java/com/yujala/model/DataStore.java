package com.yujala.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Singleton in-memory data store using thread-safe ConcurrentHashMap.
 *
 * JAX-RS creates a new resource class instance per request by default,
 * so all shared state lives here as instance fields of a singleton.
 * ConcurrentHashMap prevents race conditions when multiple request threads
 * read and write simultaneously.
 *
 * @author Yujala Shakya
 */
public class DataStore {

    private static final DataStore INSTANCE = new DataStore();

    // roomId -> Room
    private final Map<String, Room> rooms = new ConcurrentHashMap<>();

    // sensorId -> Sensor
    private final Map<String, Sensor> sensors = new ConcurrentHashMap<>();

    // sensorId -> List of SensorReadings
    private final Map<String, List<SensorReading>> sensorReadings = new ConcurrentHashMap<>();

    private DataStore() {
        seedData();
    }

    public static DataStore getInstance() {
        return INSTANCE;
    }

    /**
     * Pre-populates the store with sample data so the API is immediately
     * testable without manual setup.
     */
    private void seedData() {
        // Seed rooms
        Room r1 = new Room("LIB-301", "Library Quiet Study", 50);
        Room r2 = new Room("LAB-102", "Computer Lab A", 30);
        Room r3 = new Room("HALL-01", "Main Hall", 200);
        rooms.put(r1.getId(), r1);
        rooms.put(r2.getId(), r2);
        rooms.put(r3.getId(), r3);

        // Seed sensors (status values must be exact: ACTIVE / MAINTENANCE / OFFLINE)
        Sensor s1 = new Sensor("TEMP-001", "Temperature", "ACTIVE",     22.5,  "LIB-301");
        Sensor s2 = new Sensor("CO2-001",  "CO2",         "ACTIVE",     450.0, "LIB-301");
        Sensor s3 = new Sensor("OCC-001",  "Occupancy",   "MAINTENANCE", 15.0, "LAB-102");
        Sensor s4 = new Sensor("TEMP-002", "Temperature", "OFFLINE",    18.0,  "HALL-01");
        sensors.put(s1.getId(), s1);
        sensors.put(s2.getId(), s2);
        sensors.put(s3.getId(), s3);
        sensors.put(s4.getId(), s4);

        // Link sensors to their rooms (keep sensorIds lists in sync)
        r1.getSensorIds().add(s1.getId());
        r1.getSensorIds().add(s2.getId());
        r2.getSensorIds().add(s3.getId());
        r3.getSensorIds().add(s4.getId());

        // Initialise empty reading lists for every sensor
        sensorReadings.put(s1.getId(), new ArrayList<>());
        sensorReadings.put(s2.getId(), new ArrayList<>());
        sensorReadings.put(s3.getId(), new ArrayList<>());
        sensorReadings.put(s4.getId(), new ArrayList<>());
    }

    public Map<String, Room> getRooms() { return rooms; }
    public Map<String, Sensor> getSensors() { return sensors; }
    public Map<String, List<SensorReading>> getSensorReadings() { return sensorReadings; }
}
