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
public class LinkedResourceNotFoundExceptionMapper implements ExceptionMapper<LinkedResourceNotFoundException> {
    @Override
    public Response toResponse(LinkedResourceNotFoundException ex){
        Map<String,Object> body=new LinkedHashMap<>();
        body.put("status",          422);
        body.put("error",               "Unprocessable Entity");
        body.put("message",         ex.getMessage());
        body.put("resourceType", ex.getResourceType());
        body.put("resourceId",ex.getResourceId());
        body.put("hint", "Create the" + ex.getResourceType()
                            + " with id '" + ex.getResourceId()
                            + "'first , then retry this reuquest.");
        return Response.status(422)
                .type(MediaType.APPLICATION_JSON)
                .entity(body)
                .build();
    
    }
    
        
    
}
