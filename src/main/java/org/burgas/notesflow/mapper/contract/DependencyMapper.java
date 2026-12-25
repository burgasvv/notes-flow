package org.burgas.notesflow.mapper.contract;

import org.burgas.notesflow.dao.contract.Dao;
import org.burgas.notesflow.dto.contract.Dependency;

public interface DependencyMapper<E extends Dao, D extends Dependency> {

    D toDependency(E entity);
}
