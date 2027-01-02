package org.burgas.notesflow.router;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import org.burgas.notesflow.filter.FileFilter;
import org.burgas.notesflow.handler.ExceptionHandler;
import org.burgas.notesflow.handler.FileHandler;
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
public class FileRouter {

    @Bean
    @RouterOperations({
            @RouterOperation(
                    path = "/api/v1/files/by-id",
                    method = RequestMethod.GET,
                    produces = MediaType.APPLICATION_OCTET_STREAM_VALUE,
                    beanClass = FileHandler.class,
                    beanMethod = "getFileById",
                    operation = @Operation(
                            operationId = "getFileById",
                            summary = "Скачать файл по ID",
                            tags = {"Media"},
                            parameters = @Parameter(name = "fileId", in = ParameterIn.QUERY, required = true, schema = @Schema(type = "string", format = "uuid")),
                            responses = @ApiResponse(
                                    responseCode = "200",
                                    description = "Бинарный поток файла",
                                    content = @Content(schema = @Schema(type = "string", format = "binary"))
                            )
                    )
            )
    })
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
