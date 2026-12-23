package org.burgas.notesflow.dto.identity;

import org.burgas.notesflow.dao.identity.Authority;
import org.burgas.notesflow.dto.contract.Dependency;
import org.burgas.notesflow.dto.image.ImageDependency;

import java.util.UUID;

public record IdentityDependency(
        UUID id,
        Authority authority,
        String email,
        String password,
        String phone,
        Boolean status,
        String firstname,
        String lastname,
        String patronymic,
        ImageDependency image
) implements Dependency {
}
