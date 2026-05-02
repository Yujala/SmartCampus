package com.yujala.exception;

import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.ext.ExceptionMapper;
import javax.ws.rs.ext.Provider;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Part 5.4 - Global Safety Net.
 * Catches ANY uncaught Throwable (NullPointerException, etc.) and returns
 * a safe HTTP 500 response. No stack traces or internal details are ever
 * sent to the client — they are logged server-side only.
 *
 * @author Yujala Shakya
 */
@Provider
public class GlobalExceptionMapper implements ExceptionMapper<Throwable> {

    private static final Logger LOGGER = Logger.getLogger(GlobalExceptionMapper.class.getName());

    @Override
    public Response toResponse(Throwable ex) {
        // Log full details server-side ONLY — never expose to client
        LOGGER.log(Level.SEVERE, "Unhandled exception intercepted by GlobalExceptionMapper: "
                + ex.getClass().getName(), ex);

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("status", 500);
        body.put("error", "Internal Server Error");
        body.put("message", "An unexpected error occurred on the server. "
                + "Please contact the system administrator if the problem persists.");

        return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                .type(MediaType.APPLICATION_JSON)
                .entity(body)
                .build();
    }
}
