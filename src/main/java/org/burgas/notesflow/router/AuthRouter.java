package org.burgas.notesflow.router;

import org.burgas.notesflow.handler.AuthHandler;
import org.burgas.notesflow.handler.ExceptionHandler;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.function.RouterFunction;
import org.springframework.web.servlet.function.RouterFunctions;
import org.springframework.web.servlet.function.ServerResponse;

@Configuration
public class AuthRouter {

    @Bean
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
