package org.burgas.notesflow.mapper;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.burgas.notesflow.dao.identity.Identity;
import org.burgas.notesflow.dao.note.Note;
import org.burgas.notesflow.dto.identity.IdentityDependency;
import org.burgas.notesflow.dto.identity.IdentityRequest;
import org.burgas.notesflow.dto.identity.IdentityResponse;
import org.burgas.notesflow.mapper.contract.DependencyMapper;
import org.burgas.notesflow.mapper.contract.EntityMapper;
import org.burgas.notesflow.mapper.contract.Mapper;
import org.burgas.notesflow.mapper.contract.ResponseMapper;
import org.burgas.notesflow.repository.IdentityRepository;
import org.springframework.beans.factory.ObjectFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;

@Component
@RequiredArgsConstructor
public final class IdentityMapper implements Mapper,
        EntityMapper<IdentityRequest, Identity>,
        DependencyMapper<Identity, IdentityDependency>,
        ResponseMapper<Identity, IdentityResponse> {

    final IdentityRepository identityRepository;
    private final ObjectFactory<ImageMapper> imageMapperObjectFactory;
    private final ObjectFactory<NoteMapper> noteMapperObjectFactory;
    private final ObjectFactory<NotificationMapper> notificationMapperObjectFactory;
    private final PasswordEncoder passwordEncoder;

    private ImageMapper getImageMapper() {
        return imageMapperObjectFactory.getObject();
    }

    private NoteMapper getNoteMapper() {
        return noteMapperObjectFactory.getObject();
    }

    private NotificationMapper getNotificationMapper() {
        return notificationMapperObjectFactory.getObject();
    }

    @Override
    public Identity toEntity(IdentityRequest request) {
        if (request == null) {
            return null;
        }

        if (request.id() != null) {
            return identityRepository.findById(request.id())
                    .map(identity -> {
                        identity.setAuthority(handleData(request.authority(), identity.getAuthority()));
                        identity.setEmail(handleData(request.email(), identity.getEmail()));
                        identity.setPhone(handleData(request.phone(), identity.getPhone()));
                        identity.setStatus(handleData(request.status(), identity.getStatus()));
                        identity.setFirstname(handleData(request.firstname(), identity.getFirstname()));
                        identity.setLastname(handleData(request.lastname(), identity.getLastname()));
                        identity.setPatronymic(handleData(request.patronymic(), identity.getPatronymic()));
                        return identity;
                    })
                    .orElseThrow(() -> new EntityNotFoundException("Identity not found with id: " + request.id()));
        }

        Identity newIdentity = new Identity();
        newIdentity.setAuthority(handleDataException(request.authority(), "Authority is null"));
        newIdentity.setEmail(handleDataException(request.email(), "Email is null"));
        newIdentity.setPassword(passwordEncoder.encode(
                handleDataException(request.password(), "Password is null")
        ));
        newIdentity.setPhone(handleDataException(request.phone(), "Phone is null"));
        newIdentity.setStatus(handleData(request.status(), true));
        newIdentity.setFirstname(handleDataException(request.firstname(), "Firstname is null"));
        newIdentity.setLastname(handleDataException(request.lastname(), "Lastname is null"));
        newIdentity.setPatronymic(handleDataException(request.patronymic(), "Patronymic is null"));
        newIdentity.setImage(null);
        newIdentity.setNotes(new LinkedHashSet<>());
        return newIdentity;
    }

    @Override
    public IdentityDependency toDependency(Identity entity) {
        if (entity == null) {
            return null;
        }
        return new IdentityDependency(
                entity.getId(),
                entity.getAuthority(),
                entity.getEmail(),
                entity.getPhone(),
                entity.getStatus(),
                entity.getFirstname(),
                entity.getLastname(),
                entity.getPatronymic(),
                getImageMapper().toDependency(entity.getImage())
        );
    }

    @Override
    public IdentityResponse toResponse(Identity entity) {
        if (entity == null) {
            return null;
        }
        Set<Note> notes = entity.getNotes() != null ? entity.getNotes() : Set.of();
        return new IdentityResponse(
                entity.getId(),
                entity.getAuthority(),
                entity.getEmail(),
                entity.getPhone(),
                entity.getStatus(),
                entity.getFirstname(),
                entity.getLastname(),
                entity.getPatronymic(),
                getImageMapper().toDependency(entity.getImage()),
                notes.stream()
                        .map(note -> getNoteMapper().toDependency(note))
                        .toList(),
                notes.stream()
                        .map(Note::getNotification)
                        .filter(Objects::nonNull)
                        .map(notification -> getNotificationMapper().toDependency(notification))
                        .toList()
        );
    }
}
