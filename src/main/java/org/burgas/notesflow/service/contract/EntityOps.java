package org.burgas.notesflow.service.contract;

import org.burgas.notesflow.dao.contract.Dao;

import java.util.UUID;

public interface EntityOps<E extends Dao> {

    E findEntity(UUID id);
}
