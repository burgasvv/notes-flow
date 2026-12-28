package org.burgas.notesflow.handler;

import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import org.burgas.notesflow.dto.identity.IdentityRequest;
import org.burgas.notesflow.service.IdentityService;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.function.ServerRequest;
import org.springframework.web.servlet.function.ServerResponse;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public final class IdentityHandler {

    private final IdentityService identityService;

    public ServerResponse getIdentities(ServerRequest ignoreServerRequest) {
        var identities = identityService.findAll();
        return ServerResponse
                .status(HttpStatus.OK)
                .contentType(MediaType.APPLICATION_JSON)
                .body(identities);
    }

    public ServerResponse getIdentityById(ServerRequest serverRequest) {
        var identity = identityService.findById(UUID.fromString(serverRequest.param("identityId").orElseThrow()));
        return ServerResponse
                .status(HttpStatus.OK)
                .contentType(MediaType.APPLICATION_JSON)
                .body(identity);
    }

    @SneakyThrows
    public ServerResponse createIdentity(ServerRequest serverRequest) {
        var newIdentity = identityService.create(serverRequest.body(IdentityRequest.class));
        return ServerResponse
                .status(HttpStatus.OK)
                .contentType(MediaType.APPLICATION_JSON)
                .body(newIdentity);
    }

    @SneakyThrows
    public ServerResponse updateIdentity(ServerRequest serverRequest) {
        var identity = identityService.update(serverRequest.body(IdentityRequest.class));
        return ServerResponse
                .status(HttpStatus.OK)
                .contentType(MediaType.APPLICATION_JSON)
                .body(identity);
    }

    public ServerResponse deleteIdentity(ServerRequest serverRequest) {
        var identityId = UUID.fromString(serverRequest.param("identityId").orElseThrow());
        identityService.delete(identityId);
        return ServerResponse.noContent().build();
    }

    @SneakyThrows
    public ServerResponse changeIdentityPassword(ServerRequest serverRequest) {
        identityService.changePassword(serverRequest.body(IdentityRequest.class));
        return ServerResponse.ok().build();
    }

    @SneakyThrows
    public ServerResponse changeIdentityStatus(ServerRequest serverRequest) {
        identityService.changeStatus(serverRequest.body(IdentityRequest.class));
        return ServerResponse.ok().build();
    }

    @SneakyThrows
    public ServerResponse uploadIdentityImage(ServerRequest serverRequest) {
        var identityId = UUID.fromString(serverRequest.param("identityId").orElseThrow());
        var imagePart = serverRequest.multipartData().getFirst("image");
        identityService.uploadImage(identityId, imagePart);
        return ServerResponse.ok().build();
    }

    public ServerResponse removeIdentityImage(ServerRequest serverRequest) {
        var identityId = UUID.fromString(serverRequest.param("identityId").orElseThrow());
        identityService.removeImage(identityId);
        return ServerResponse.ok().build();
    }
}
