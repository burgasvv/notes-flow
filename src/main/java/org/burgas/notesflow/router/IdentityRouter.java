package org.burgas.notesflow.router;

import org.burgas.notesflow.filter.IdentityFilter;
import org.burgas.notesflow.handler.ExceptionHandler;
import org.burgas.notesflow.handler.IdentityHandler;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.function.RouterFunction;
import org.springframework.web.servlet.function.RouterFunctions;
import org.springframework.web.servlet.function.ServerResponse;

@Configuration
public class IdentityRouter {

    @Bean
    public RouterFunction<ServerResponse> identityRoutes(
            IdentityHandler identityHandler, ExceptionHandler exceptionHandler, IdentityFilter identityFilter
    ) {
        return RouterFunctions.route().path(
                "/api/v1/identities", builder -> builder
                        .filter(identityFilter)
                        .GET("", identityHandler::getIdentities)
                        .GET("/by-id", identityHandler::getIdentityById)
                        .POST("/create", identityHandler::createIdentity)
                        .PUT("/update", identityHandler::updateIdentity)
                        .DELETE("/delete", identityHandler::deleteIdentity)
                        .PUT("/change-password", identityHandler::changeIdentityPassword)
                        .PUT("/change-status", identityHandler::changeIdentityStatus)
                        .POST("/upload-image", identityHandler::uploadIdentityImage)
                        .DELETE("/remove-image", identityHandler::removeIdentityImage)
                        .onError(Throwable.class, exceptionHandler::throwException)
                        .build()
        ).build();
    }
}
