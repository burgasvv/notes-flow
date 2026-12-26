package org.burgas.notesflow.service.contract;

import jakarta.servlet.http.Part;

import java.util.UUID;

public interface ImageOps {

    void uploadImage(UUID entityId, Part part);

    void removeImage(UUID entityId);
}
