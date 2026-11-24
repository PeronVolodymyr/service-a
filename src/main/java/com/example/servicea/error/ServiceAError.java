package com.example.servicea.error;

import jakarta.ws.rs.core.Response;

/**
 * Catalog of API errors for Service A. Prefer adding constants here instead of
 * ad-hoc status/message pairs in resources.
 */
public enum ServiceAError {

    SERVICE_B_UNAVAILABLE(
            "Service B did not respond successfully",
            Response.Status.SERVICE_UNAVAILABLE
    );

    private final String messageFormat;
    private final Response.Status status;

    ServiceAError(String messageFormat, Response.Status status) {
        this.messageFormat = messageFormat;
        this.status = status;
    }

    public String messageFormat() {
        return messageFormat;
    }

    public Response.Status status() {
        return status;
    }

    public String formatMessage(Object... args) {
        if (args == null || args.length == 0) {
            return messageFormat;
        }
        return messageFormat.formatted(args);
    }
}
