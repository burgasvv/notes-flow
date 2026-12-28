package org.burgas.notesflow.mapper;

import lombok.RequiredArgsConstructor;
import org.burgas.notesflow.dao.identity.Identity;
import org.burgas.notesflow.dao.note.Note;
import org.burgas.notesflow.dto.note.NoteDependency;
import org.burgas.notesflow.dto.note.NoteRequest;
import org.burgas.notesflow.dto.note.NoteResponse;
import org.burgas.notesflow.mapper.contract.DependencyMapper;
import org.burgas.notesflow.mapper.contract.EntityMapper;
import org.burgas.notesflow.mapper.contract.Mapper;
import org.burgas.notesflow.mapper.contract.ResponseMapper;
import org.burgas.notesflow.repository.NoteRepository;
import org.springframework.beans.factory.ObjectFactory;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.LinkedHashSet;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public final class NoteMapper implements Mapper,
        EntityMapper<NoteRequest, Note>, DependencyMapper<Note, NoteDependency>, ResponseMapper<Note, NoteResponse> {

    final NoteRepository noteRepository;
    private final ObjectFactory<ImageMapper> imageMapperObjectFactory;
    private final ObjectFactory<FileMapper> fileMapperObjectFactory;
    private final ObjectFactory<IdentityMapper> identityMapperObjectFactory;
    private final ObjectFactory<NotificationMapper> notificationMapperObjectFactory;

    private ImageMapper getImageMapper() {
        return imageMapperObjectFactory.getObject();
    }

    private FileMapper getFileMapper() {
        return fileMapperObjectFactory.getObject();
    }

    private IdentityMapper getIdentityMapper() {
        return identityMapperObjectFactory.getObject();
    }

    private NotificationMapper getNotificationmapper() {
        return notificationMapperObjectFactory.getObject();
    }

    @Override
    public Note toEntity(NoteRequest request) {
        return noteRepository.findById(handleData(request.id(), new UUID(0, 0)))
                .map(note -> {
                    if (note.getNotification() != null)
                        throw new IllegalArgumentException("Note can't be updated, notification is not null");
                    note.setTitle(handleData(request.title(), note.getTitle()));
                    note.setDescription(handleData(request.description(), note.getDescription()));
                    note.setTime(handleData(request.time(), note.getTime()));
                    return note;
                })
                .orElseGet(() -> {
                    var newNote = new Note();
                    Identity identity = getIdentityMapper().identityRepository
                            .findById(handleData(request.identityId(), new UUID(0, 0)))
                            .orElse(null);
                    newNote.setTitle(handleDataException(request.title(), "Title is null"));
                    newNote.setDescription(handleDataException(request.description(), "Description is null"));
                    newNote.setCreatedAt(LocalDateTime.now());
                    newNote.setTime(handleDataException(request.time(), "Time is null"));
                    newNote.setIdentity(handleDataException(identity, "Identity is null"));
                    newNote.setFiles(new LinkedHashSet<>());
                    newNote.setImage(null);
                    newNote.setNotification(null);
                    return newNote;
                });
    }

    @Override
    public NoteDependency toDependency(Note entity) {
        if (entity == null) return null;
        return new NoteDependency(
                entity.getId(),
                entity.getTitle(),
                entity.getDescription(),
                entity.getCreatedAt(),
                entity.getTime(),
                getImageMapper().toDependency(entity.getImage()),
                entity.getFiles().parallelStream().map(file -> getFileMapper().toDependency(file)).toList(),
                getIdentityMapper().toDependency(entity.getIdentity())
        );
    }

    @Override
    public NoteResponse toResponse(Note entity) {
        if (entity == null) return null;
        return new NoteResponse(
                entity.getId(),
                entity.getTitle(),
                entity.getDescription(),
                entity.getCreatedAt(),
                entity.getTime(),
                getImageMapper().toDependency(entity.getImage()),
                entity.getFiles().parallelStream().map(file -> getFileMapper().toDependency(file)).toList(),
                getNotificationmapper().toDependency(entity.getNotification()),
                getIdentityMapper().toDependency(entity.getIdentity())
        );
    }
}
