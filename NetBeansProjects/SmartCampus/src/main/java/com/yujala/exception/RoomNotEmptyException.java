/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.yujala.exception;

/**
 *Part 5.1-Thrown when a DELETE is attempted on a room that still has senors.
 *Mapped to Http 409 conflict by RoomNotEmptyExceptionMapper.
 * @author Yujala Shakya
 */
public class RoomNotEmptyException extends RuntimeException {
    private final String roomId;
    private final int sensorCount;
    
    public RoomNotEmptyException(String roomId,int sensorCount){
        super("Room '" + roomId + "' cannot be deleted. It still has "
              + sensorCount + " sensor(s) assigned to it.");
        this.roomId= roomId;
        this.sensorCount=sensorCount;
    }
    public String getRoomId(){return roomId;}
    public int getSensorCount(){return sensorCount;}
}
