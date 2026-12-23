package org.burgas.notesflow.dto.note;

import org.burgas.notesflow.dto.contract.Request;

import java.time.LocalDateTime;
import java.util.UUID;

public record NoteRequest(
        UUID id,
        String title,
        String description,
        LocalDateTime time,
        UUID identityId
) implements Request {
}
