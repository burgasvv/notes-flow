package org.burgas.notesflow.unit;

import org.burgas.notesflow.dao.identity.Authority;
import org.burgas.notesflow.dao.identity.Identity;
import org.burgas.notesflow.dao.note.Note;
import org.burgas.notesflow.dao.notification.Notification;
import org.burgas.notesflow.dto.identity.IdentityRequest;
import org.burgas.notesflow.dto.note.NoteRequest;
import org.burgas.notesflow.mapper.FileMapper;
import org.burgas.notesflow.mapper.IdentityMapper;
import org.burgas.notesflow.mapper.ImageMapper;
import org.burgas.notesflow.mapper.NoteMapper;
import org.burgas.notesflow.mapper.NotificationMapper;
import org.burgas.notesflow.repository.IdentityRepository;
import org.burgas.notesflow.repository.NoteRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.ObjectFactory;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class NoteAndIdentityMapperUnitTest {

    @Mock
    private IdentityRepository identityRepository;

    @Mock
    private NoteRepository noteRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private ObjectFactory<ImageMapper> imageMapperFactory;

    @Mock
    private ObjectFactory<FileMapper> fileMapperFactory;

    @Mock
    private ObjectFactory<IdentityMapper> identityMapperFactory;

    @Mock
    private ObjectFactory<NoteMapper> noteMapperFactory;

    @Mock
    private ObjectFactory<NotificationMapper> notificationMapperFactory;

    private IdentityMapper identityMapper;
    private NoteMapper noteMapper;

    @BeforeEach
    void setUp() {
        identityMapper = new IdentityMapper(
                identityRepository,
                imageMapperFactory,
                noteMapperFactory,
                notificationMapperFactory,
                passwordEncoder
        );
        noteMapper = new NoteMapper(
                noteRepository,
                imageMapperFactory,
                fileMapperFactory,
                identityMapperFactory,
                notificationMapperFactory
        );
        lenient().when(identityMapperFactory.getObject()).thenReturn(identityMapper);
    }

    @Test
    void identityMapperCreatesNewIdentityWithEncodedPassword() {
        when(passwordEncoder.encode("rawPass")).thenReturn("encodedPass");

        IdentityRequest request = new IdentityRequest(
                null, Authority.USER, "new@gmail.com", "rawPass",
                "+79131112233", null, "Петр", "Петров", "Петрович"
        );

        Identity result = identityMapper.toEntity(request);

        assertEquals("new@gmail.com", result.getEmail());
        assertEquals("encodedPass", result.getPassword());
        assertTrue(result.getStatus());
        assertEquals("Петр", result.getFirstname());
    }

    @Test
    void identityMapperThrowsWhenRequiredFieldIsBlankOnCreate() {
        IdentityRequest invalidRequest = new IdentityRequest(
                null, Authority.USER, "   ", "pass",
                "+79131112233", true, "Петр", "Петров", "Петрович"
        );

        assertThrows(IllegalArgumentException.class, () -> identityMapper.toEntity(invalidRequest));
    }

    @Test
    void noteMapperRejectsUpdateWhenNotificationAlreadyExists() {
        UUID noteId = UUID.randomUUID();
        Note existingNote = new Note();
        existingNote.setId(noteId);
        existingNote.setNotification(new Notification());

        when(noteRepository.findById(noteId)).thenReturn(Optional.of(existingNote));

        NoteRequest updateRequest = new NoteRequest(
                noteId, "Новый заголовок", "Новое описание", LocalDateTime.now().plusHours(1), null
        );

        assertThrows(IllegalArgumentException.class, () -> noteMapper.toEntity(updateRequest));
    }

    @Test
    void noteMapperUpdatesFieldsWhenNotificationIsNull() {
        UUID noteId = UUID.randomUUID();
        LocalDateTime oldTime = LocalDateTime.now().plusHours(1);
        LocalDateTime newTime = LocalDateTime.now().plusHours(5);

        Note existingNote = new Note();
        existingNote.setId(noteId);
        existingNote.setTitle("Старый заголовок");
        existingNote.setDescription("Старое описание");
        existingNote.setTime(oldTime);
        existingNote.setNotification(null);

        when(noteRepository.findById(noteId)).thenReturn(Optional.of(existingNote));

        NoteRequest updateRequest = new NoteRequest(noteId, "Обновлено", null, newTime, null);
        Note updated = noteMapper.toEntity(updateRequest);

        assertEquals("Обновлено", updated.getTitle());
        assertEquals("Старое описание", updated.getDescription());
        assertEquals(newTime, updated.getTime());
    }
}
