package org.burgas.notesflow.router;

import org.burgas.notesflow.filter.NoteFilter;
import org.burgas.notesflow.handler.ExceptionHandler;
import org.burgas.notesflow.handler.NoteHandler;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.function.RouterFunction;
import org.springframework.web.servlet.function.RouterFunctions;
import org.springframework.web.servlet.function.ServerResponse;

@Configuration
public class NoteRouter {

    @Bean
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
}
