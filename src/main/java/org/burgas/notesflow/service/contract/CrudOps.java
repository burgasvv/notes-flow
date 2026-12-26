package org.burgas.notesflow.service.contract;

import org.burgas.notesflow.dao.contract.Dao;
import org.burgas.notesflow.dto.contract.Request;
import org.burgas.notesflow.dto.contract.Response;

public interface CrudOps<E extends Dao, Req extends Request, Res extends Response>
        extends CollectionOps<Res>, EntityOps<E>, ReadOps<Res>, CreateOps<Req, Res>, UpdateOps<Req, Res>, DeleteOps {
}
