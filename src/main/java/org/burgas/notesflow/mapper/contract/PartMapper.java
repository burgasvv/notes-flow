package org.burgas.notesflow.mapper.contract;

import org.burgas.notesflow.dao.contract.Part;

public interface PartMapper<E extends Part> {

    E toEntity(jakarta.servlet.http.Part part);
}
