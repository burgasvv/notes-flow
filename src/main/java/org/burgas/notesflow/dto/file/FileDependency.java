package org.burgas.notesflow.dto.file;

import org.burgas.notesflow.dto.contract.Dependency;

import java.time.LocalDateTime;
import java.util.UUID;

public record FileDependency(UUID id, String name, String contentType, LocalDateTime createdAt) implements Dependency {
}
