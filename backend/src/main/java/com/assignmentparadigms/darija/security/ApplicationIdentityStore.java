package com.assignmentparadigms.darija.security;

import com.assignmentparadigms.darija.config.AppConfig;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.security.enterprise.credential.Credential;
import jakarta.security.enterprise.credential.UsernamePasswordCredential;
import jakarta.security.enterprise.identitystore.CredentialValidationResult;
import jakarta.security.enterprise.identitystore.IdentityStore;

import java.util.Set;

@ApplicationScoped
public class ApplicationIdentityStore implements IdentityStore {

    @Inject
    private AppConfig appConfig;

    @Override
    public CredentialValidationResult validate(Credential credential) {
        if (!(credential instanceof UsernamePasswordCredential usernamePasswordCredential)) {
            return CredentialValidationResult.NOT_VALIDATED_RESULT;
        }

        String configuredUsername = appConfig.getBasicAuthUsername();
        String configuredPassword = appConfig.getBasicAuthPassword();

        if (configuredUsername.equals(usernamePasswordCredential.getCaller())
                && configuredPassword.equals(usernamePasswordCredential.getPasswordAsString())) {
            return new CredentialValidationResult(configuredUsername, Set.of("USER"));
        }

        return CredentialValidationResult.INVALID_RESULT;
    }
}

