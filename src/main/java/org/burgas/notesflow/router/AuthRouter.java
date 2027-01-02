package org.burgas.notesflow.router;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import org.burgas.notesflow.dto.auth.AuthRequest;
import org.burgas.notesflow.dto.auth.AuthResponse;
import org.burgas.notesflow.handler.AuthHandler;
import org.burgas.notesflow.handler.ExceptionHandler;
import org.springdoc.core.annotations.RouterOperation;
import org.springdoc.core.annotations.RouterOperations;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.servlet.function.RouterFunction;
import org.springframework.web.servlet.function.RouterFunctions;
import org.springframework.web.servlet.function.ServerResponse;

@Configuration
public class AuthRouter {

    @Bean
    @RouterOperations({
            @RouterOperation(
                    path = "/api/v1/auth/login",
                    method = RequestMethod.POST,
                    consumes = MediaType.APPLICATION_JSON_VALUE,
                    produces = MediaType.APPLICATION_JSON_VALUE,
                    beanClass = AuthHandler.class,
                    beanMethod = "login",
                    operation = @Operation(
                            operationId = "login",
                            summary = "Вход в систему и сохранение JWT в сессии",
                            tags = {"Auth"},
                            requestBody = @RequestBody(
                                    required = true,
                                    content = @Content(schema = @Schema(implementation = AuthRequest.class))
                            ),
                            responses = @ApiResponse(
                                    responseCode = "200",
                                    description = "Успешная аутентификация",
                                    content = @Content(schema = @Schema(implementation = AuthResponse.class))
                            )
                    )
            ),
            @RouterOperation(
                    path = "/api/v1/auth/logout",
                    method = RequestMethod.POST,
                    beanClass = AuthHandler.class,
                    beanMethod = "logout",
                    operation = @Operation(
                            operationId = "logout",
                            summary = "Выход из системы, отзыв JWT и очистка сессии",
                            tags = {"Auth"},
                            responses = @ApiResponse(responseCode = "200", description = "Успешный выход")
                    )
            )
    })
    public RouterFunction<ServerResponse> authRoutes(AuthHandler authHandler, ExceptionHandler exceptionHandler) {
        return RouterFunctions.route().path(
                "/api/v1/auth", builder -> builder
                        .POST("/login", authHandler::login)
                        .POST("/logout", authHandler::logout)
                        .onError(Throwable.class, exceptionHandler::throwException)
                        .build()
        ).build();
    }
}
