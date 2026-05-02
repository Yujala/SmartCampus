/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.yujala.smartcampus;

import javax.ws.rs.ApplicationPath;
import javax.ws.rs.core.Application;

/**
 * Part 1.1 - JAX-RS Application entry point.
 *
 * @ApplicationPath("/api/v1") sets the versioned base path for every resource.
 *
 * Default lifecycle: JAX-RS creates a NEW resource class instance per request
 * (per-request scope). Shared mutable state must therefore live in a separate
 * singleton — DataStore — not in resource instance fields.
 *
 * Jersey automatically scans all @Path, @Provider, and filter classes that are
 * on the classpath (via the WAR's WEB-INF/classes). No manual registration needed.
 *
 * @author Yujala Shakya
 */
@ApplicationPath("/api/v1")
public class SmartCampus extends Application {
    // Empty body: Jersey discovers all resources and providers automatically.
}

