package org.burgas.notesflow.dto.note;

import org.burgas.notesflow.dto.contract.Response;
import org.burgas.notesflow.dto.file.FileDependency;
import org.burgas.notesflow.dto.identity.IdentityDependency;
import org.burgas.notesflow.dto.image.ImageDependency;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record NoteResponse(
        UUID id,
        String title,
        String description,
        LocalDateTime createdAt,
        LocalDateTime time,
        ImageDependency image,
        List<FileDependency> files,
        NoteDependency note,
        IdentityDependency identity
) implements Response {
}
