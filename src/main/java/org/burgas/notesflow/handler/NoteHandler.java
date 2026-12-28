package org.burgas.notesflow.handler;

import jakarta.servlet.http.Part;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import org.burgas.notesflow.dto.note.NoteRequest;
import org.burgas.notesflow.service.NoteService;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.function.ServerRequest;
import org.springframework.web.servlet.function.ServerResponse;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public final class NoteHandler {

    private final NoteService noteService;

    public ServerResponse getNotes(ServerRequest ignoredServerRequest) {
        return ServerResponse
                .status(HttpStatus.OK)
                .contentType(MediaType.APPLICATION_JSON)
                .body(noteService.findAll());
    }

    public ServerResponse getNoteById(ServerRequest serverRequest) {
        var noteId = UUID.fromString(serverRequest.param("noteId").orElseThrow());
        return ServerResponse
                .status(HttpStatus.OK)
                .contentType(MediaType.APPLICATION_JSON)
                .body(noteService.findById(noteId));
    }

    @SneakyThrows
    public ServerResponse createNote(ServerRequest serverRequest) {
        var note = noteService.create(serverRequest.body(NoteRequest.class));
        return ServerResponse
                .status(HttpStatus.OK)
                .contentType(MediaType.APPLICATION_JSON)
                .body(note);
    }

    @SneakyThrows
    public ServerResponse updateNote(ServerRequest serverRequest) {
        var note = noteService.update(serverRequest.body(NoteRequest.class));
        return ServerResponse
                .status(HttpStatus.OK)
                .contentType(MediaType.APPLICATION_JSON)
                .body(note);
    }

    public ServerResponse deleteNote(ServerRequest serverRequest) {
        var noteId = UUID.fromString(serverRequest.param("noteId").orElseThrow());
        noteService.delete(noteId);
        return ServerResponse.noContent().build();
    }

    @SneakyThrows
    public ServerResponse uploadNoteImage(ServerRequest serverRequest) {
        var noteId = UUID.fromString(serverRequest.param("noteId").orElseThrow());
        Part image = serverRequest.multipartData().getFirst("image");
        noteService.uploadImage(noteId, image);
        return ServerResponse.ok().build();
    }

    public ServerResponse removeNoteImage(ServerRequest serverRequest) {
        var noteId = UUID.fromString(serverRequest.param("noteId").orElseThrow());
        noteService.removeImage(noteId);
        return ServerResponse.ok().build();
    }

    @SneakyThrows
    public ServerResponse uploadNoteFile(ServerRequest serverRequest) {
        var noteId = UUID.fromString(serverRequest.param("noteId").orElseThrow());
        Part file = serverRequest.multipartData().getFirst("file");
        noteService.uploadFile(noteId, file);
        return ServerResponse.ok().build();
    }

    public ServerResponse removeNoteFile(ServerRequest serverRequest) {
        var noteId = UUID.fromString(serverRequest.param("noteId").orElseThrow());
        var fileId = UUID.fromString(serverRequest.param("fileId").orElseThrow());
        noteService.removeFile(noteId, fileId);
        return ServerResponse.ok().build();
    }
}
