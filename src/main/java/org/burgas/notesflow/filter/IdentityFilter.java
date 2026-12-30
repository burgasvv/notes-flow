package org.burgas.notesflow.filter;

import org.burgas.notesflow.dto.identity.IdentityRequest;
import org.burgas.notesflow.filter.contract.OwnershipFilter;
import org.jspecify.annotations.NonNull;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.function.HandlerFunction;
import org.springframework.web.servlet.function.ServerRequest;
import org.springframework.web.servlet.function.ServerResponse;

import java.util.UUID;

@Component
public final class IdentityFilter implements OwnershipFilter {

    @Override
    public @NonNull ServerResponse filter(@NonNull ServerRequest request, @NonNull HandlerFunction<ServerResponse> next) throws Exception {
        return switch (request.path()) {

            case "/api/v1/identities/by-id", "/api/v1/identities/delete",
                 "/api/v1/identities/upload-image", "/api/v1/identities/remove-image" -> {

                UUID identityId = UUID.fromString(
                        request.param("identityId").orElseThrow(() -> new IllegalArgumentException("identityId is null"))
                );
                verifyOwnership(request, identityId);
                yield next.handle(request);
            }

            case "/api/v1/identities/update", "/api/v1/identities/change-password" -> {

                IdentityRequest identityRequest = request.body(IdentityRequest.class);
                UUID identityId = identityRequest.id();

                if (identityId == null) {
                    throw new IllegalArgumentException("identityId is null");
                }
                verifyOwnership(request, identityId);

                request.attributes().put("identityRequest", identityRequest);
                yield next.handle(request);
            }

            default -> next.handle(request);
        };
    }
}
