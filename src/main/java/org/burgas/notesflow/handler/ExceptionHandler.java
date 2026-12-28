package org.burgas.notesflow.handler;

import org.burgas.notesflow.dto.exception.ExceptionResponse;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.function.ServerRequest;
import org.springframework.web.servlet.function.ServerResponse;

@Component
public final class ExceptionHandler {

    public ServerResponse throwException(Throwable throwable, ServerRequest ignoreServerRequest) {
        var exceptionResponse = new ExceptionResponse();
        exceptionResponse.setStatus(HttpStatus.BAD_REQUEST.name());
        exceptionResponse.setCode(HttpStatus.BAD_REQUEST.value());
        exceptionResponse.setMessage(throwable.getLocalizedMessage());
        return ServerResponse.badRequest().body(exceptionResponse);
    }
}
