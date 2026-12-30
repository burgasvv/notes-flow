package org.burgas.notesflow.router;

import org.burgas.notesflow.filter.ImageFilter;
import org.burgas.notesflow.handler.ExceptionHandler;
import org.burgas.notesflow.handler.ImageHandler;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.function.RouterFunction;
import org.springframework.web.servlet.function.RouterFunctions;
import org.springframework.web.servlet.function.ServerResponse;

@Configuration
public class ImageRouter {

    @Bean
    public RouterFunction<ServerResponse> imageRoutes(ImageHandler imageHandler, ExceptionHandler exceptionHandler, ImageFilter imageFilter) {
        return RouterFunctions.route().path(
                "/api/v1/images", builder -> builder
                        .filter(imageFilter)
                        .GET("/by-id", imageHandler::getImageById)
                        .onError(Throwable.class, exceptionHandler::throwException)
                        .build()
        ).build();
    }
}
