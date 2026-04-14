package com.assignmentparadigms.darija.resource;

import com.assignmentparadigms.darija.config.AppConfig;
import com.assignmentparadigms.darija.dto.HealthResponse;
import jakarta.annotation.security.PermitAll;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

@Path("/health")
@Produces(MediaType.APPLICATION_JSON)
public class HealthResource {

    @Inject
    private AppConfig appConfig;

    @GET
    @PermitAll
    public HealthResponse health() {
        return new HealthResponse(true, "UP", "gemini", appConfig.getGeminiModel(), "basic");
    }
}

