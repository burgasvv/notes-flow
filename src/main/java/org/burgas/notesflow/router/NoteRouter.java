package org.burgas.notesflow.router;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import org.burgas.notesflow.dto.note.NoteRequest;
import org.burgas.notesflow.dto.note.NoteResponse;
import org.burgas.notesflow.filter.NoteFilter;
import org.burgas.notesflow.handler.ExceptionHandler;
import org.burgas.notesflow.handler.NoteHandler;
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
public class NoteRouter {

    @Bean
    @RouterOperations({
            @RouterOperation(
                    path = "/api/v1/notes",
                    method = RequestMethod.GET,
                    produces = MediaType.APPLICATION_JSON_VALUE,
                    beanClass = NoteHandler.class,
                    beanMethod = "getNotes",
                    operation = @Operation(
                            operationId = "getNotes",
                            summary = "Получить все заметки (ADMIN)",
                            tags = {"Notes"},
                            responses = @ApiResponse(
                                    responseCode = "200",
                                    content = @Content(array = @ArraySchema(schema = @Schema(implementation = NoteResponse.class)))
                            )
                    )
            ),
            @RouterOperation(
                    path = "/api/v1/notes/by-id",
                    method = RequestMethod.GET,
                    produces = MediaType.APPLICATION_JSON_VALUE,
                    beanClass = NoteHandler.class,
                    beanMethod = "getNoteById",
                    operation = @Operation(
                            operationId = "getNoteById",
                            summary = "Получить заметку по ID",
                            tags = {"Notes"},
                            parameters = @Parameter(name = "noteId", in = ParameterIn.QUERY, required = true, schema = @Schema(type = "string", format = "uuid")),
                            responses = @ApiResponse(
                                    responseCode = "200",
                                    content = @Content(schema = @Schema(implementation = NoteResponse.class))
                            )
                    )
            ),
            @RouterOperation(
                    path = "/api/v1/notes/create",
                    method = RequestMethod.POST,
                    consumes = MediaType.APPLICATION_JSON_VALUE,
                    produces = MediaType.APPLICATION_JSON_VALUE,
                    beanClass = NoteHandler.class,
                    beanMethod = "createNote",
                    operation = @Operation(
                            operationId = "createNote",
                            summary = "Создать новую заметку",
                            tags = {"Notes"},
                            requestBody = @RequestBody(required = true, content = @Content(schema = @Schema(implementation = NoteRequest.class))),
                            responses = @ApiResponse(
                                    responseCode = "200",
                                    content = @Content(schema = @Schema(implementation = NoteResponse.class))
                            )
                    )
            ),
            @RouterOperation(
                    path = "/api/v1/notes/update",
                    method = RequestMethod.PUT,
                    consumes = MediaType.APPLICATION_JSON_VALUE,
                    produces = MediaType.APPLICATION_JSON_VALUE,
                    beanClass = NoteHandler.class,
                    beanMethod = "updateNote",
                    operation = @Operation(
                            operationId = "updateNote",
                            summary = "Обновить заметку",
                            tags = {"Notes"},
                            requestBody = @RequestBody(required = true, content = @Content(schema = @Schema(implementation = NoteRequest.class))),
                            responses = @ApiResponse(
                                    responseCode = "200",
                                    content = @Content(schema = @Schema(implementation = NoteResponse.class))
                            )
                    )
            ),
            @RouterOperation(
                    path = "/api/v1/notes/delete",
                    method = RequestMethod.DELETE,
                    beanClass = NoteHandler.class,
                    beanMethod = "deleteNote",
                    operation = @Operation(
                            operationId = "deleteNote",
                            summary = "Удалить заметку по ID",
                            tags = {"Notes"},
                            parameters = @Parameter(name = "noteId", in = ParameterIn.QUERY, required = true, schema = @Schema(type = "string", format = "uuid")),
                            responses = @ApiResponse(responseCode = "204", description = "Заметка удалена")
                    )
            ),
            @RouterOperation(
                    path = "/api/v1/notes/upload-image",
                    method = RequestMethod.POST,
                    consumes = MediaType.MULTIPART_FORM_DATA_VALUE,
                    beanClass = NoteHandler.class,
                    beanMethod = "uploadNoteImage",
                    operation = @Operation(
                            operationId = "uploadNoteImage",
                            summary = "Прикрепить изображение к заметке",
                            tags = {"Notes"},
                            parameters = @Parameter(name = "noteId", in = ParameterIn.QUERY, required = true, schema = @Schema(type = "string", format = "uuid")),
                            requestBody = @RequestBody(
                                    required = true,
                                    content = @Content(
                                            mediaType = MediaType.MULTIPART_FORM_DATA_VALUE,
                                            schema = @Schema(implementation = NoteImageUploadSchema.class)
                                    )
                            ),
                            responses = @ApiResponse(responseCode = "200", description = "Изображение загружено")
                    )
            ),
            @RouterOperation(
                    path = "/api/v1/notes/remove-image",
                    method = RequestMethod.DELETE,
                    beanClass = NoteHandler.class,
                    beanMethod = "removeNoteImage",
                    operation = @Operation(
                            operationId = "removeNoteImage",
                            summary = "Удалить изображение из заметки",
                            tags = {"Notes"},
                            parameters = @Parameter(name = "noteId", in = ParameterIn.QUERY, required = true, schema = @Schema(type = "string", format = "uuid")),
                            responses = @ApiResponse(responseCode = "200", description = "Изображение удалено")
                    )
            ),
            @RouterOperation(
                    path = "/api/v1/notes/upload-file",
                    method = RequestMethod.POST,
                    consumes = MediaType.MULTIPART_FORM_DATA_VALUE,
                    beanClass = NoteHandler.class,
                    beanMethod = "uploadNoteFile",
                    operation = @Operation(
                            operationId = "uploadNoteFile",
                            summary = "Прикрепить файл к заметке",
                            tags = {"Notes"},
                            parameters = @Parameter(name = "noteId", in = ParameterIn.QUERY, required = true, schema = @Schema(type = "string", format = "uuid")),
                            requestBody = @RequestBody(
                                    required = true,
                                    content = @Content(
                                            mediaType = MediaType.MULTIPART_FORM_DATA_VALUE,
                                            schema = @Schema(implementation = NoteFileUploadSchema.class)
                                    )
                            ),
                            responses = @ApiResponse(responseCode = "200", description = "Файл загружен")
                    )
            ),
            @RouterOperation(
                    path = "/api/v1/notes/remove-file",
                    method = RequestMethod.DELETE,
                    beanClass = NoteHandler.class,
                    beanMethod = "removeNoteFile",
                    operation = @Operation(
                            operationId = "removeNoteFile",
                            summary = "Удалить файл из заметки",
                            tags = {"Notes"},
                            parameters = {
                                    @Parameter(name = "noteId", in = ParameterIn.QUERY, required = true, schema = @Schema(type = "string", format = "uuid")),
                                    @Parameter(name = "fileId", in = ParameterIn.QUERY, required = true, schema = @Schema(type = "string", format = "uuid"))
                            },
                            responses = @ApiResponse(responseCode = "200", description = "Файл удалён")
                    )
            )
    })
    public RouterFunction<ServerResponse> noteRoutes(NoteHandler noteHandler, ExceptionHandler exceptionHandler, NoteFilter noteFilter) {
        return RouterFunctions.route().path(
                "/api/v1/notes", builder -> builder
                        .filter(noteFilter)
                        .GET("", noteHandler::getNotes)
                        .GET("/by-id", noteHandler::getNoteById)
                        .POST("/create", noteHandler::createNote)
                        .PUT("/update", noteHandler::updateNote)
                        .DELETE("/delete", noteHandler::deleteNote)
                        .POST("/upload-image", noteHandler::uploadNoteImage)
                        .DELETE("/remove-image", noteHandler::removeNoteImage)
                        .POST("/upload-file", noteHandler::uploadNoteFile)
                        .DELETE("/remove-file", noteHandler::removeNoteFile)
                        .onError(Throwable.class, exceptionHandler::throwException)
                        .build()
        ).build();
    }

    private static class NoteImageUploadSchema {
        @Schema(type = "string", format = "binary", description = "Файл изображения")
        public Object image;
    }

    private static class NoteFileUploadSchema {
        @Schema(type = "string", format = "binary", description = "Прикрепляемый файл")
        public Object file;
    }
}
