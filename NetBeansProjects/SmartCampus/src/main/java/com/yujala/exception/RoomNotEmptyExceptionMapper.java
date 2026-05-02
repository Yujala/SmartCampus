/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.yujala.exception;

import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.ext.ExceptionMapper;
import javax.ws.rs.ext.Provider;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 *
 * @author Yujala Shakya
 */
@Provider
public class RoomNotEmptyExceptionMapper implements ExceptionMapper<RoomNotEmptyException> { 
    @Override
    public Response toResponse(RoomNotEmptyException ex){
    Map<String,Object> body=new LinkedHashMap<>();
    body.put("status",  409);
    body.put("error",   "Conflict");
    body.put("message", ex.getMessage());
    body.put("roomId",  ex.getRoomId());
    body.put("sensorCount", ex.getSensorCount());
    body.put("hint" ,   "Please delete or reassign all sensors in this room before removing it.");
    
    return Response.status(Response.Status.CONFLICT)
            .type(MediaType.APPLICATION_JSON)
            .entity(body)
            .build();
    }
}


