package org.burgas.notesflow.filter;

import lombok.RequiredArgsConstructor;
import org.burgas.notesflow.filter.contract.OwnershipFilter;
import org.burgas.notesflow.repository.ImageRepository;
import org.jspecify.annotations.NonNull;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.function.HandlerFunction;
import org.springframework.web.servlet.function.ServerRequest;
import org.springframework.web.servlet.function.ServerResponse;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public final class ImageFilter implements OwnershipFilter {

    private final ImageRepository imageRepository;

    @Override
    public @NonNull ServerResponse filter(@NonNull ServerRequest request, @NonNull HandlerFunction<ServerResponse> next) throws Exception {
        //noinspection SwitchStatementWithTooFewBranches
        return switch (request.path()) {

            case "/api/v1/images/by-id" -> {

                UUID imageId = UUID.fromString(
                        request.param("imageId").orElseThrow(() -> new IllegalArgumentException("imageId is null"))
                );
                UUID ownerId = imageRepository.findOwnerIdByImageId(imageId)
                        .orElseThrow(() -> new IllegalArgumentException("Image or owner not found"));

                verifyOwnership(request, ownerId);
                yield next.handle(request);
            }

            default -> next.handle(request);
        };
    }
}
