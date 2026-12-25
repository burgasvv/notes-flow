package org.burgas.notesflow.mapper;

import lombok.RequiredArgsConstructor;
import org.burgas.notesflow.dao.notification.Notification;
import org.burgas.notesflow.dto.notification.NotificationDependency;
import org.burgas.notesflow.dto.notification.NotificationRequest;
import org.burgas.notesflow.dto.notification.NotificationResponse;
import org.burgas.notesflow.mapper.contract.DependencyMapper;
import org.burgas.notesflow.mapper.contract.EntityMapper;
import org.burgas.notesflow.mapper.contract.Mapper;
import org.burgas.notesflow.mapper.contract.ResponseMapper;
import org.burgas.notesflow.repository.NotificationRepository;
import org.springframework.beans.factory.ObjectFactory;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class NotificationMapper implements Mapper,
        EntityMapper<NotificationRequest, Notification>,
        DependencyMapper<Notification, NotificationDependency>,
        ResponseMapper<Notification, NotificationResponse> {

    final NotificationRepository notificationRepository;
    private final ObjectFactory<NoteMapper> noteMapperObjectFactory;

    private NoteMapper getNoteMapper() {
        return noteMapperObjectFactory.getObject();
    }

    @Override
    public Notification toEntity(NotificationRequest request) {
        var newNotification = new Notification();
        newNotification.setDescription(handleDataException(request.description(), "Description is null"));
        newNotification.setCreatedAt(LocalDateTime.now());
        var note = getNoteMapper().noteRepository
                .findById(handleData(request.noteId(), new UUID(0,0)))
                .orElse(null);
        newNotification.setNote(handleDataException(note, "Note is null"));
        return newNotification;
    }

    @Override
    public NotificationDependency toDependency(Notification entity) {
        if (entity == null) return null;
        return new NotificationDependency(entity.getId(), entity.getDescription(), entity.getCreatedAt());
    }

    @Override
    public NotificationResponse toResponse(Notification entity) {
        if (entity == null) return null;
        return new NotificationResponse(
                entity.getId(), getNoteMapper().toDependency(entity.getNote()), entity.getDescription(), entity.getCreatedAt());
    }
}
