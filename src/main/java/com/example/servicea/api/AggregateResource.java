package com.example.servicea.api;

import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.jboss.logging.Logger;

import com.example.servicea.api.dto.AggregateResponse;
import com.example.servicea.client.serviceb.ServiceBInfoResponse;
import com.example.servicea.client.serviceb.ServiceBService;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

@Path("/api/v1/aggregate")
public class AggregateResource {

    private static final Logger LOG = Logger.getLogger(AggregateResource.class);

    private final String serviceName;
    private final ServiceBService serviceBService;

    public AggregateResource(
            @ConfigProperty(name = "quarkus.application.name") String serviceName,
            ServiceBService serviceBService) {
        this.serviceName = serviceName;
        this.serviceBService = serviceBService;
    }

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public AggregateResponse aggregate() {
        LOG.info("GET /api/v1/aggregate request received");
        ServiceBInfoResponse serviceBInfo = serviceBService.fetchInfo();
        AggregateResponse response = new AggregateResponse(serviceName, "Hello from Service A", serviceBInfo);
        LOG.infof("GET /api/v1/aggregate response: %s", response);
        return response;
    }
}
