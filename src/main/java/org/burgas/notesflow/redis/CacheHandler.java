package org.burgas.notesflow.redis;

import org.burgas.notesflow.dto.contract.Response;

public interface CacheHandler<R extends Response> {

    void handleCache(R response);
}
