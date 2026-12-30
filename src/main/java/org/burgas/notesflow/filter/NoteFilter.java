package org.burgas.notesflow.filter;

import lombok.RequiredArgsConstructor;
import org.burgas.notesflow.dto.note.NoteRequest;
import org.burgas.notesflow.filter.contract.OwnershipFilter;
import org.burgas.notesflow.repository.NoteRepository;
import org.jspecify.annotations.NonNull;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.function.HandlerFunction;
import org.springframework.web.servlet.function.ServerRequest;
import org.springframework.web.servlet.function.ServerResponse;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public final class NoteFilter implements OwnershipFilter {

    private final NoteRepository noteRepository;

    @Override
    public @NonNull ServerResponse filter(@NonNull ServerRequest request, @NonNull HandlerFunction<ServerResponse> next) throws Exception {
        return switch (request.path()) {

            case "/api/v1/notes/by-id", "/api/v1/notes/delete", "/api/v1/notes/upload-image", "/api/v1/notes/remove-image",
                 "/api/v1/notes/upload-file", "/api/v1/notes/remove-file" -> {

                UUID noteId = UUID.fromString(
                        request.param("noteId").orElseThrow(() -> new IllegalArgumentException("noteId is null"))
                );
                UUID ownerId = noteRepository.findOwnerIdByNoteId(noteId)
                        .orElseThrow(() -> new IllegalArgumentException("Note or owner not found"));

                verifyOwnership(request, ownerId);
                yield next.handle(request);
            }

            case "/api/v1/notes/create" -> {

                NoteRequest noteRequest = request.body(NoteRequest.class);
                UUID identityId = noteRequest.identityId();

                if (identityId == null) {
                    throw new IllegalArgumentException("identityId is null");
                }
                verifyOwnership(request, identityId);

                request.attributes().put("noteRequest", noteRequest);
                yield next.handle(request);
            }

            case "/api/v1/notes/update" -> {

                NoteRequest noteRequest = request.body(NoteRequest.class);

                if (noteRequest.id() == null) {
                    throw new IllegalArgumentException("noteId is null");
                }
                UUID ownerId = noteRepository.findOwnerIdByNoteId(noteRequest.id())
                        .orElseThrow(() -> new IllegalArgumentException("Note or owner not found"));

                verifyOwnership(request, ownerId);
                if (noteRequest.identityId() != null) {
                    verifyOwnership(request, noteRequest.identityId());
                }

                request.attributes().put("noteRequest", noteRequest);
                yield next.handle(request);
            }

            default -> next.handle(request);
        };
    }
}
