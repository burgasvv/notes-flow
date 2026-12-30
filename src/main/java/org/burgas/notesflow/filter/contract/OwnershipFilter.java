package org.burgas.notesflow.filter.contract;

import org.burgas.notesflow.dao.identity.IdentityDetails;
import org.springframework.security.core.Authentication;
import org.springframework.web.servlet.function.HandlerFilterFunction;
import org.springframework.web.servlet.function.ServerRequest;
import org.springframework.web.servlet.function.ServerResponse;

import java.util.UUID;

public interface OwnershipFilter extends HandlerFilterFunction<ServerResponse, ServerResponse> {

    default IdentityDetails extractIdentityDetails(ServerRequest request) {
        return request.principal()
                .map(Authentication.class::cast)
                .map(Authentication::getPrincipal)
                .map(IdentityDetails.class::cast)
                .orElseThrow(() -> new SecurityException("Not authenticated"));
    }

    default void verifyOwnership(ServerRequest request, UUID ownerId) {
        IdentityDetails identityDetails = extractIdentityDetails(request);
        if (!identityDetails.getId().equals(ownerId)) {
            throw new SecurityException("Not authorized");
        }
    }
}
