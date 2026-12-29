package org.burgas.notesflow.dto.auth;

import org.burgas.notesflow.dto.contract.Response;

import java.util.UUID;

public record AuthResponse(UUID identityId, String email, String token) implements Response {
}
