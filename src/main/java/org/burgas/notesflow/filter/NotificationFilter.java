package org.burgas.notesflow.filter;

import lombok.RequiredArgsConstructor;
import org.burgas.notesflow.filter.contract.OwnershipFilter;
import org.burgas.notesflow.repository.NotificationRepository;
import org.jspecify.annotations.NonNull;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.function.HandlerFunction;
import org.springframework.web.servlet.function.ServerRequest;
import org.springframework.web.servlet.function.ServerResponse;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public final class NotificationFilter implements OwnershipFilter {

    private final NotificationRepository notificationRepository;

    @Override
    public @NonNull ServerResponse filter(@NonNull ServerRequest request, @NonNull HandlerFunction<ServerResponse> next) throws Exception {
        return switch (request.path()) {

            case "/api/v1/notifications/by-id", "/api/v1/notifications/read" -> {

                UUID notificationId = UUID.fromString(request.param("notificationId").orElseThrow(
                        () -> new IllegalArgumentException("notificationId is null")
                ));
                UUID ownerId = notificationRepository.findOwnerIdByNotificationId(notificationId)
                        .orElseThrow(() -> new IllegalArgumentException("Notification or owner not found"));

                verifyOwnership(request, ownerId);
                yield next.handle(request);
            }

            case "/api/v1/notifications/read-all" -> {

                UUID identityId = UUID.fromString(request.param("identityId").orElseThrow(
                        () -> new IllegalArgumentException("identityId is null")
                ));
                verifyOwnership(request, identityId);
                yield next.handle(request);
            }

            default -> next.handle(request);
        };
    }
}
