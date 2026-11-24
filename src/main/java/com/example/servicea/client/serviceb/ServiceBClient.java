package com.example.servicea.client.serviceb;

import org.eclipse.microprofile.rest.client.annotation.RegisterClientHeaders;
import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

import com.example.servicea.client.CorrelationClientHeadersFactory;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

@RegisterRestClient(configKey = "service-b")
@RegisterClientHeaders(CorrelationClientHeadersFactory.class)
@Path("/api/v1/info")
public interface ServiceBClient {

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    ServiceBInfoResponse getInfo();
}
