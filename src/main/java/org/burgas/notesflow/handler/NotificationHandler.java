package org.burgas.notesflow.handler;

import lombok.RequiredArgsConstructor;
import org.burgas.notesflow.dao.identity.IdentityDetails;
import org.burgas.notesflow.service.NotificationService;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.function.ServerRequest;
import org.springframework.web.servlet.function.ServerResponse;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public final class NotificationHandler {

    private final NotificationService notificationService;

    public ServerResponse getNotifications(ServerRequest ignoredServerRequest) {
        return ServerResponse
                .status(HttpStatus.OK)
                .contentType(MediaType.APPLICATION_JSON)
                .body(notificationService.findAll());
    }

    public ServerResponse getNotificationById(ServerRequest serverRequest) {
        var notificationId = UUID.fromString(serverRequest.param("notificationId").orElseThrow());
        return ServerResponse
                .status(HttpStatus.OK)
                .contentType(MediaType.APPLICATION_JSON)
                .body(notificationService.findById(notificationId));
    }

    public ServerResponse markAsRead(ServerRequest serverRequest) {
        var notificationId = UUID.fromString(serverRequest.param("notificationId").orElseThrow());
        return ServerResponse
                .status(HttpStatus.OK)
                .contentType(MediaType.APPLICATION_JSON)
                .body(notificationService.markAsRead(notificationId));
    }

    public ServerResponse markAllAsRead(ServerRequest ignoredServerRequest) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof IdentityDetails identityDetails) {
            notificationService.markAllAsRead(identityDetails.getId());
            return ServerResponse.ok().build();
        }
        throw new IllegalStateException("User is not authenticated");
    }
}
