package org.burgas.notesflow.dto.identity;

import org.burgas.notesflow.dao.identity.Authority;
import org.burgas.notesflow.dto.contract.Response;
import org.burgas.notesflow.dto.image.ImageDependency;
import org.burgas.notesflow.dto.note.NoteDependency;
import org.burgas.notesflow.dto.notification.NotificationDependency;

import java.util.List;
import java.util.UUID;

public record IdentityResponse(
        UUID id,
        Authority authority,
        String email,
        String phone,
        Boolean status,
        String firstname,
        String lastname,
        String patronymic,
        ImageDependency image,
        List<NoteDependency> notes,
        List<NotificationDependency> notifications
) implements Response {
}
