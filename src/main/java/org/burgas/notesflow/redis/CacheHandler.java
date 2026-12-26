package org.burgas.notesflow.redis;

import org.burgas.notesflow.dao.contract.Dao;

public interface CacheHandler<E extends Dao> {

    void handleCache(E entity);
}
