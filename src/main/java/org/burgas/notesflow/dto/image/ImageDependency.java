package org.burgas.notesflow.dto.image;

import org.burgas.notesflow.dto.contract.Dependency;

import java.util.UUID;

public record ImageDependency(UUID id, String name, String contentType) implements Dependency {
}
