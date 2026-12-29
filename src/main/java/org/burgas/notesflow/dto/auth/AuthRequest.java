package org.burgas.notesflow.dto.auth;

import org.burgas.notesflow.dto.contract.Request;

public record AuthRequest(String email, String password) implements Request {
}