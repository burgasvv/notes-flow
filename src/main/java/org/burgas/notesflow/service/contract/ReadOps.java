package org.burgas.notesflow.service.contract;

import org.burgas.notesflow.dto.contract.Response;

import java.util.UUID;

public interface ReadOps<R extends Response> {

    R findById(UUID id);
}
