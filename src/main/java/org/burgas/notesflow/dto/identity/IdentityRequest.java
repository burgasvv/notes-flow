package org.burgas.notesflow.dto.identity;

import org.burgas.notesflow.dao.identity.Authority;
import org.burgas.notesflow.dto.contract.Request;

import java.util.UUID;

public record IdentityRequest(
        UUID id,
        Authority authority,
        String email,
        String password,
        String phone,
        Boolean status,
        String firstname,
        String lastname,
        String patronymic
) implements Request {
}
