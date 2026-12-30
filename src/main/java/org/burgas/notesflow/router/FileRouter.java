package org.burgas.notesflow.router;

import org.burgas.notesflow.filter.FileFilter;
import org.burgas.notesflow.handler.ExceptionHandler;
import org.burgas.notesflow.handler.FileHandler;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.function.RouterFunction;
import org.springframework.web.servlet.function.RouterFunctions;
import org.springframework.web.servlet.function.ServerResponse;

@Configuration
public class FileRouter {

    @Bean
    public RouterFunction<ServerResponse> fileRoutes(FileHandler fileHandler, ExceptionHandler exceptionHandler, FileFilter fileFilter) {
        return RouterFunctions.route().path(
                "/api/v1/files", builder -> builder
                        .filter(fileFilter)
                        .GET("/by-id", fileHandler::getFileById)
                        .onError(Throwable.class, exceptionHandler::throwException)
                        .build()
        ).build();
    }
}
