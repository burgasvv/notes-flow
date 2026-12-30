package org.burgas.notesflow.handler;

import lombok.RequiredArgsConstructor;
import org.burgas.notesflow.dao.image.Image;
import org.burgas.notesflow.service.ImageService;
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
public final class ImageHandler {

    private final ImageService imageService;

    public ServerResponse getImageById(ServerRequest serverRequest) {
        UUID imageId = UUID.fromString(serverRequest.param("imageId").orElseThrow(
                () -> new IllegalArgumentException("imageId is null")
        ));
        Image image = imageService.findEntity(imageId);
        return ServerResponse
                .status(HttpStatus.OK)
                .contentType(MediaType.parseMediaType(image.getContentType()))
                .body(new InputStreamResource(new ByteArrayInputStream(image.getData())));
    }
}
