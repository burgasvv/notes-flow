package org.burgas.notesflow.dto.notification;

import org.burgas.notesflow.dto.contract.Request;

import java.util.UUID;

public record NotificationRequest(
        UUID id,
        UUID noteId,
        String description,
        Boolean isRead
) implements Request {
}
