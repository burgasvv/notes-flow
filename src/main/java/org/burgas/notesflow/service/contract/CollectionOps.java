package org.burgas.notesflow.service.contract;

import org.burgas.notesflow.dto.contract.Response;

import java.util.List;

public interface CollectionOps<R extends Response> {

    List<R> findAll();
}
