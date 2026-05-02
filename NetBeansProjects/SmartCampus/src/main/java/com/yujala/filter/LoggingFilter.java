package com.yujala.filter;

import javax.ws.rs.container.ContainerRequestContext;
import javax.ws.rs.container.ContainerRequestFilter;
import javax.ws.rs.container.ContainerResponseContext;
import javax.ws.rs.container.ContainerResponseFilter;
import javax.ws.rs.ext.Provider;
import java.io.IOException;
import java.util.logging.Logger;

/**
 * Part 5.5 - API Request and Response Logging Filter.
 *
 * Implements both ContainerRequestFilter and ContainerResponseFilter in a
 * single @Provider class so that every request and response is logged
 * automatically without touching any resource method.
 *
 * Using a filter for cross-cutting concerns like logging follows the
 * Aspect-Oriented Programming (AOP) principle: the concern is defined once
 * and applied universally, keeping business logic classes clean.
 *
 * @author Yujala Shakya
 */
@Provider
public class LoggingFilter implements ContainerRequestFilter, ContainerResponseFilter {

    private static final Logger LOGGER = Logger.getLogger(LoggingFilter.class.getName());

    @Override
    public void filter(ContainerRequestContext requestContext) throws IOException {
        LOGGER.info(String.format(
                "[REQUEST]  --> Method: %-7s | URI: %s",
                requestContext.getMethod(),
                requestContext.getUriInfo().getRequestUri()));
    }

    @Override
    public void filter(ContainerRequestContext requestContext,
                       ContainerResponseContext responseContext) throws IOException {
        LOGGER.info(String.format(
                "[RESPONSE] <-- Method: %-7s | URI: %-50s | Status: %d %s",
                requestContext.getMethod(),
                requestContext.getUriInfo().getRequestUri().toString(),
                responseContext.getStatus(),
                responseContext.getStatusInfo().getReasonPhrase()));
    }
}
