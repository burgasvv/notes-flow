package org.burgas.notesflow.service.contract;

import org.burgas.notesflow.dao.contract.Part;

public interface PartOps<P extends Part> {

    P upload(jakarta.servlet.http.Part part);
}
