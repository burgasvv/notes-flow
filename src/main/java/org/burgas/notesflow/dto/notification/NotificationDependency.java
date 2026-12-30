package org.burgas.notesflow.dto.notification;

import org.burgas.notesflow.dto.contract.Dependency;

import java.time.LocalDateTime;
import java.util.UUID;

public record NotificationDependency(
        UUID id,
        String description,
        LocalDateTime createdAt,
        Boolean isRead
) implements Dependency {
}
