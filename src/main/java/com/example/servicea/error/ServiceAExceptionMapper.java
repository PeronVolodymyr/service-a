package com.example.servicea.error;

import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

@Provider
public class ServiceAExceptionMapper implements ExceptionMapper<ServiceAException> {

    @Override
    public Response toResponse(ServiceAException exception) {
        ErrorResponse body = new ErrorResponse(exception.error().name(), exception.getMessage());
        return Response.status(exception.error().status())
                .type(MediaType.APPLICATION_JSON)
                .entity(body)
                .build();
    }
}
