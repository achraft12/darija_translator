package com.assignmentparadigms.darija.security;

import jakarta.annotation.security.DeclareRoles;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.security.enterprise.authentication.mechanism.http.BasicAuthenticationMechanismDefinition;

@ApplicationScoped
@DeclareRoles("USER")
@BasicAuthenticationMechanismDefinition(realmName = "DarijaTranslatorRealm")
public class SecurityConfig {
}

