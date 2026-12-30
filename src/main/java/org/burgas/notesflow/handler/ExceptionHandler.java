package org.burgas.notesflow.handler;

import org.burgas.notesflow.dto.exception.ExceptionResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.function.ServerRequest;
import org.springframework.web.servlet.function.ServerResponse;

@Component
public final class ExceptionHandler {

    public ServerResponse throwException(Throwable throwable, ServerRequest ignoreServerRequest) {
        HttpStatus status = resolveHttpStatus(throwable);

        var exceptionResponse = new ExceptionResponse();
        exceptionResponse.setStatus(status.name());
        exceptionResponse.setCode(status.value());
        exceptionResponse.setMessage(throwable.getLocalizedMessage());

        return ServerResponse
                .status(status)
                .contentType(MediaType.APPLICATION_JSON)
                .body(exceptionResponse);
    }

    private HttpStatus resolveHttpStatus(Throwable throwable) {
        if (throwable instanceof SecurityException) {
            if ("Not authenticated".equals(throwable.getMessage())) {
                return HttpStatus.UNAUTHORIZED;
            }
            return HttpStatus.FORBIDDEN;
        }
        return HttpStatus.BAD_REQUEST;
    }
}
