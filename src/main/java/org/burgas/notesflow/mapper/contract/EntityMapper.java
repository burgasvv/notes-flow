package org.burgas.notesflow.mapper.contract;

import org.burgas.notesflow.dao.contract.Dao;
import org.burgas.notesflow.dto.contract.Request;

public interface EntityMapper<R extends Request, E extends Dao> {

    E toEntity(R request);
}
