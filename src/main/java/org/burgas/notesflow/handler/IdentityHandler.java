package org.burgas.notesflow.handler;

import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import org.burgas.notesflow.dto.identity.IdentityRequest;
import org.burgas.notesflow.service.IdentityService;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.function.ServerRequest;
import org.springframework.web.servlet.function.ServerResponse;
import tools.jackson.databind.ObjectMapper;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public final class IdentityHandler {

    private final IdentityService identityService;
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    public ServerResponse getIdentities(ServerRequest ignoreServerRequest) {
        var identities = identityService.findAll();
        return ServerResponse
                .status(HttpStatus.OK)
                .contentType(MediaType.APPLICATION_JSON)
                .body(identities);
    }

    public ServerResponse getIdentityById(ServerRequest serverRequest) {
        UUID identityId = UUID.fromString(serverRequest.param("identityId").orElseThrow(
                () -> new IllegalArgumentException("identityId is null")
        ));
        var identity = identityService.findById(identityId);
        return ServerResponse
                .status(HttpStatus.OK)
                .contentType(MediaType.APPLICATION_JSON)
                .body(identity);
    }

    @SneakyThrows
    public ServerResponse createIdentity(ServerRequest serverRequest) {
        var newIdentity = identityService.create(serverRequest.body(IdentityRequest.class));
        kafkaTemplate.send("identity-topic", "create-identity", objectMapper.writeValueAsString(newIdentity));
        return ServerResponse
                .status(HttpStatus.OK)
                .contentType(MediaType.APPLICATION_JSON)
                .body(newIdentity);
    }

    @SneakyThrows
    public ServerResponse updateIdentity(ServerRequest serverRequest) {
        IdentityRequest identityRequest = (IdentityRequest) serverRequest.attribute("identityRequest")
                .orElseThrow(() -> new IllegalArgumentException("IdentityRequest is null"));
        var identity = identityService.update(identityRequest);
        return ServerResponse
                .status(HttpStatus.OK)
                .contentType(MediaType.APPLICATION_JSON)
                .body(identity);
    }

    public ServerResponse deleteIdentity(ServerRequest serverRequest) {
        UUID identityId = UUID.fromString(serverRequest.param("identityId").orElseThrow(
                () -> new IllegalArgumentException("identityId is null")
        ));
        identityService.delete(identityId);
        return ServerResponse.noContent().build();
    }

    @SneakyThrows
    public ServerResponse changeIdentityPassword(ServerRequest serverRequest) {
        IdentityRequest identityRequest = (IdentityRequest) serverRequest.attribute("identityRequest")
                .orElseThrow(() -> new IllegalArgumentException("IdentityRequest is null"));
        identityService.changePassword(identityRequest);
        return ServerResponse.ok().build();
    }

    @SneakyThrows
    public ServerResponse changeIdentityStatus(ServerRequest serverRequest) {
        identityService.changeStatus(serverRequest.body(IdentityRequest.class));
        return ServerResponse.ok().build();
    }

    @SneakyThrows
    public ServerResponse uploadIdentityImage(ServerRequest serverRequest) {
        UUID identityId = UUID.fromString(serverRequest.param("identityId").orElseThrow(
                () -> new IllegalArgumentException("identityId is null")
        ));
        var imagePart = serverRequest.multipartData().getFirst("image");
        identityService.uploadImage(identityId, imagePart);
        return ServerResponse.ok().build();
    }

    public ServerResponse removeIdentityImage(ServerRequest serverRequest) {
        UUID identityId = UUID.fromString(serverRequest.param("identityId").orElseThrow(
                () -> new IllegalArgumentException("identityId is null")
        ));
        identityService.removeImage(identityId);
        return ServerResponse.ok().build();
    }
}
