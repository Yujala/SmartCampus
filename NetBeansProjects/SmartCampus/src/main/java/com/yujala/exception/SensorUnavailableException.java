/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.yujala.exception;

/**
 *Part 5.3-Thrown when a POST reading is attempted on a MAINTENACE sensor.
 * Mapped to HTTP 403 Forbidden by SensorUnavailableExceptionMapper.
 * @author Yujala Shakya
 */
public class SensorUnavailableException extends RuntimeException{
    private final String sensorId;
    
    public SensorUnavailableException(String sensorId){
        super("Sensor '" + sensorId + "' is currently under MAINTENANCE "
              + "and is physically disconnected. It cannot accept new readings.");
        this.sensorId=sensorId;
    }
    
    public String getSensorId(){return sensorId;}
    
}
