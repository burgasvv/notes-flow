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
public class NotificationHandler {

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
}
