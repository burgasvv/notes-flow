package org.burgas.notesflow.service.contract;

import org.burgas.notesflow.dto.contract.Request;
import org.burgas.notesflow.dto.contract.Response;

public interface CreateOps<Req extends Request, Res extends Response> {

    Res create(Req request);
}
