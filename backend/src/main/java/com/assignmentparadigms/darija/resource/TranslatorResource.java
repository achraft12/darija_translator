package com.assignmentparadigms.darija.resource;

import com.assignmentparadigms.darija.dto.TranslationRequest;
import com.assignmentparadigms.darija.dto.TranslationResponse;
import com.assignmentparadigms.darija.service.TranslationService;
import jakarta.annotation.security.PermitAll;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.OPTIONS;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/translate")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class TranslatorResource {

    @Inject
    private TranslationService translationService;

    @POST
    @RolesAllowed("USER")
    public TranslationResponse translate(TranslationRequest request) {
        return translationService.translate(request);
    }

    @OPTIONS
    @PermitAll
    public Response preflight() {
        return Response.ok().build();
    }
}

