package org.burgas.notesflow.mapper.contract;

import org.burgas.notesflow.dao.contract.Dao;
import org.burgas.notesflow.dto.contract.Response;

public interface ResponseMapper<E extends Dao, R extends Response> {

    R toResponse(E entity);
}
