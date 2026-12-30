package org.burgas.notesflow.dto.notification;

import org.burgas.notesflow.dto.contract.Response;
import org.burgas.notesflow.dto.note.NoteDependency;

import java.time.LocalDateTime;
import java.util.UUID;

public record NotificationResponse(
        UUID id,
        NoteDependency note,
        String description,
        LocalDateTime createdAt,
        Boolean isRead
) implements Response {
}
