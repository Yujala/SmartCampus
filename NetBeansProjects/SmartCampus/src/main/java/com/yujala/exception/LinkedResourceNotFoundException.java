/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.yujala.exception;

/**
 *Part 5.2 -Throw when a sensor is created referencing a roomId that does not exist.
 *Mapped tp HTTP 422 Unprocessable Entity by LinkedResourceNotFoundException
 * @author Yujala Shakya
 */
public class LinkedResourceNotFoundException extends RuntimeException{
    
    private final String resourceType;
    private final String resourceId;
    
    public LinkedResourceNotFoundException(String resourceType,String resourceId){
        super("Referenced " + resourceType + " with id '" + resourceId + "' does not exist in the system.");
        this.resourceType=resourceType;
        this.resourceId=resourceId;
    }
    
    public String getResourceType(){return resourceType;}
    public String getResourceId() {return resourceId;}
}
