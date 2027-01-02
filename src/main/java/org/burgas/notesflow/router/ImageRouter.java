package org.burgas.notesflow.router;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import org.burgas.notesflow.filter.ImageFilter;
import org.burgas.notesflow.handler.ExceptionHandler;
import org.burgas.notesflow.handler.ImageHandler;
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
public class ImageRouter {

    @Bean
    @RouterOperations({
            @RouterOperation(
                    path = "/api/v1/images/by-id",
                    method = RequestMethod.GET,
                    produces = MediaType.APPLICATION_OCTET_STREAM_VALUE,
                    beanClass = ImageHandler.class,
                    beanMethod = "getImageById",
                    operation = @Operation(
                            operationId = "getImageById",
                            summary = "Скачать изображение по ID",
                            tags = {"Media"},
                            parameters = @Parameter(name = "imageId", in = ParameterIn.QUERY, required = true, schema = @Schema(type = "string", format = "uuid")),
                            responses = @ApiResponse(
                                    responseCode = "200",
                                    description = "Бинарный поток изображения",
                                    content = @Content(schema = @Schema(type = "string", format = "binary"))
                            )
                    )
            )
    })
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
