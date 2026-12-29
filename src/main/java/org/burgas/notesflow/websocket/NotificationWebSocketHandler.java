package org.burgas.notesflow.websocket;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.burgas.notesflow.dto.notification.NotificationResponse;
import org.burgas.notesflow.service.NotificationService;
import org.jspecify.annotations.NonNull;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;
import org.springframework.web.util.UriComponentsBuilder;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.net.URI;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Component
@RequiredArgsConstructor
public class NotificationWebSocketHandler extends TextWebSocketHandler {

    private final ObjectMapper objectMapper;
    private final NotificationService notificationService;
    private final Map<UUID, Set<WebSocketSession>> userSessions = new ConcurrentHashMap<>();

    @Override
    public void afterConnectionEstablished(@NonNull WebSocketSession session) throws Exception {
        UUID identityId = extractIdentityId(session);
        if (identityId == null) {
            session.close(CloseStatus.BAD_DATA.withReason("Missing or invalid identityId query parameter"));
            return;
        }
        userSessions.computeIfAbsent(identityId, _ -> ConcurrentHashMap.newKeySet()).add(session);
        log.info("WebSocket connected: identityId={}, sessionId={}", identityId, session.getId());

        sendExistingNotifications(session, identityId);
    }

    @Override
    public void afterConnectionClosed(@NonNull WebSocketSession session, @NonNull CloseStatus status) {
        UUID identityId = extractIdentityId(session);
        if (identityId != null) {
            Set<WebSocketSession> sessions = userSessions.get(identityId);
            if (sessions != null) {
                sessions.remove(session);
                if (sessions.isEmpty()) {
                    userSessions.remove(identityId);
                }
            }
        }
        log.info("WebSocket disconnected: sessionId={}, status={}", session.getId(), status);
    }

    private void sendExistingNotifications(WebSocketSession session, UUID identityId) {
        List<NotificationResponse> existingNotifications = notificationService.findAllByIdentityId(identityId);
        for (NotificationResponse notification : existingNotifications) {
            sendToSession(session, notification);
        }
    }

    public void sendNotificationToUser(UUID identityId, NotificationResponse notification) {
        Set<WebSocketSession> sessions = userSessions.get(identityId);
        if (sessions == null || sessions.isEmpty()) {
            return;
        }

        for (WebSocketSession session : sessions) {
            sendToSession(session, notification);
        }
    }

    private void sendToSession(WebSocketSession session, NotificationResponse notification) {
        if (!session.isOpen()) {
            return;
        }
        try {
            String payload = objectMapper.writeValueAsString(notification);
            TextMessage message = new TextMessage(payload);
            //noinspection SynchronizationOnLocalVariableOrMethodParameter
            synchronized (session) {
                session.sendMessage(message);
            }
        } catch (IOException e) {
            log.error("Failed to send WebSocket notification to sessionId={}", session.getId(), e);
        }
    }

    private UUID extractIdentityId(WebSocketSession session) {
        URI uri = session.getUri();
        if (uri == null) return null;

        String identityIdParam = UriComponentsBuilder.fromUri(uri)
                .build()
                .getQueryParams()
                .getFirst("identityId");

        if (identityIdParam == null || identityIdParam.isBlank()) {
            return null;
        }

        try {
            return UUID.fromString(identityIdParam);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
}
