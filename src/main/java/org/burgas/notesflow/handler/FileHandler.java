package org.burgas.notesflow.handler;

import lombok.RequiredArgsConstructor;
import org.burgas.notesflow.dao.file.File;
import org.burgas.notesflow.service.FileService;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.function.ServerRequest;
import org.springframework.web.servlet.function.ServerResponse;

import java.io.ByteArrayInputStream;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public final class FileHandler {

    private final FileService fileService;

    public ServerResponse getFileById(ServerRequest serverRequest) {
        var fileId = UUID.fromString(serverRequest.param("fileId").orElseThrow(
                () -> new IllegalArgumentException("fileId is null")
        ));
        File file = fileService.findEntity(fileId);
        return ServerResponse
                .status(HttpStatus.OK)
                .contentType(MediaType.parseMediaType(file.getContentType()))
                .body(new InputStreamResource(new ByteArrayInputStream(file.getData())));
    }
}
