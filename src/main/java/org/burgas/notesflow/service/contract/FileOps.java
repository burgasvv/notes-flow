package org.burgas.notesflow.service.contract;

import jakarta.servlet.http.Part;

import java.util.UUID;

public interface FileOps {

    void uploadFile(UUID entityId, Part part);

    void removeFile(UUID entityId, UUID fileId);
}
