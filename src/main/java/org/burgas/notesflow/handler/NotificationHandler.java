package org.burgas.notesflow.handler;

import lombok.RequiredArgsConstructor;
import org.burgas.notesflow.service.NotificationService;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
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
        var notificationId = UUID.fromString(serverRequest.param("notificationId").orElseThrow(
                () -> new IllegalArgumentException("notificationId is null")
        ));
        return ServerResponse
                .status(HttpStatus.OK)
                .contentType(MediaType.APPLICATION_JSON)
                .body(notificationService.findById(notificationId));
    }

    public ServerResponse markAsRead(ServerRequest serverRequest) {
        var notificationId = UUID.fromString(serverRequest.param("notificationId").orElseThrow(
                () -> new IllegalArgumentException("notificationId is null")
        ));
        return ServerResponse
                .status(HttpStatus.OK)
                .contentType(MediaType.APPLICATION_JSON)
                .body(notificationService.markAsRead(notificationId));
    }

    public ServerResponse markAllAsRead(ServerRequest serverRequest) {
        UUID identityId = UUID.fromString(serverRequest.param("identityId").orElseThrow(
                () -> new IllegalArgumentException("identityId is null")
        ));
        notificationService.markAllAsRead(identityId);
        return ServerResponse.ok().build();
    }
}
