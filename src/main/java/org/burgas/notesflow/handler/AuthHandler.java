package org.burgas.notesflow.handler;

import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import org.burgas.notesflow.dto.auth.AuthRequest;
import org.burgas.notesflow.dto.auth.AuthResponse;
import org.burgas.notesflow.service.AuthService;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.function.ServerRequest;
import org.springframework.web.servlet.function.ServerResponse;

@Component
@RequiredArgsConstructor
public final class AuthHandler {

    private final AuthService authService;

    @SneakyThrows
    public ServerResponse login(ServerRequest serverRequest) {
        AuthResponse response = authService.login(
                serverRequest.body(AuthRequest.class),
                serverRequest.servletRequest()
        );
        return ServerResponse
                .status(HttpStatus.OK)
                .contentType(MediaType.APPLICATION_JSON)
                .body(response);
    }

    public ServerResponse logout(ServerRequest serverRequest) {
        authService.logout(serverRequest.servletRequest());
        return ServerResponse.ok().build();
    }
}
