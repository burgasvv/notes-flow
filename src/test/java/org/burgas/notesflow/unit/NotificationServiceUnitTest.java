package org.burgas.notesflow.unit;

import org.burgas.notesflow.dao.identity.Authority;
import org.burgas.notesflow.dao.identity.Identity;
import org.burgas.notesflow.dao.note.Note;
import org.burgas.notesflow.dao.notification.Notification;
import org.burgas.notesflow.dto.identity.IdentityDependency;
import org.burgas.notesflow.dto.note.NoteDependency;
import org.burgas.notesflow.dto.notification.NotificationRequest;
import org.burgas.notesflow.dto.notification.NotificationResponse;
import org.burgas.notesflow.mapper.NotificationMapper;
import org.burgas.notesflow.repository.NotificationRepository;
import org.burgas.notesflow.service.NotificationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class NotificationServiceUnitTest {

    @Mock
    private NotificationRepository notificationRepository;

    @Mock
    private NotificationMapper notificationMapper;

    @InjectMocks
    private NotificationService notificationService;

    private UUID identityId;
    private UUID noteId;
    private UUID notificationId;
    private Notification notification;

    @BeforeEach
    void setUp() {
        identityId = UUID.randomUUID();
        noteId = UUID.randomUUID();
        notificationId = UUID.randomUUID();

        Identity identity = new Identity();
        identity.setId(identityId);
        identity.setEmail("owner@gmail.com");
        identity.setAuthority(Authority.USER);

        Note note = new Note();
        note.setId(noteId);
        note.setTitle("Тестовая заметка");
        note.setIdentity(identity);

        notification = new Notification();
        notification.setId(notificationId);
        notification.setNote(note);
        notification.setDescription("Напоминание");
        notification.setCreatedAt(LocalDateTime.now());
        notification.setIsRead(false);
    }

    @Test
    void markAsReadUpdatesFlagAndReturnsResponse() {
        NotificationResponse expectedResponse = sampleResponse(true);

        when(notificationRepository.findById(notificationId)).thenReturn(Optional.of(notification));
        when(notificationMapper.toResponse(notification)).thenReturn(expectedResponse);

        NotificationResponse actual = notificationService.markAsRead(notificationId);

        assertTrue(notification.getIsRead());
        assertTrue(actual.isRead());
        verify(notificationRepository).findById(notificationId);
    }

    @Test
    void markAsReadThrowsIllegalArgumentWhenAlreadyRead() {
        notification.setIsRead(true);
        when(notificationRepository.findById(notificationId)).thenReturn(Optional.of(notification));

        assertThrows(IllegalArgumentException.class, () -> notificationService.markAsRead(notificationId));
        verify(notificationMapper, never()).toResponse(any());
    }

    @Test
    void findEntityThrowsIllegalArgumentWhenMissing() {
        when(notificationRepository.findById(notificationId)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> notificationService.findEntity(notificationId));
    }

    @Test
    void markAllAsReadQueriesUnreadNotificationsForIdentity() {
        when(notificationRepository.findAllByNoteIdentityIdAndIsReadFalseOrderByCreatedAtAsc(identityId))
                .thenReturn(List.of(notification));

        notificationService.markAllAsRead(identityId);

        verify(notificationRepository).findAllByNoteIdentityIdAndIsReadFalseOrderByCreatedAtAsc(identityId);
    }

    @Test
    void createSavesAndReturnsNotificationResponse() {
        NotificationRequest request = new NotificationRequest(null, noteId, "Новое оповещение", false);
        NotificationResponse response = sampleResponse(false);

        when(notificationMapper.toEntity(request)).thenReturn(notification);
        when(notificationRepository.save(notification)).thenReturn(notification);
        when(notificationMapper.toResponse(notification)).thenReturn(response);

        NotificationResponse created = notificationService.create(request);

        assertEquals(response, created);
        verify(notificationRepository).save(notification);
    }

    private NotificationResponse sampleResponse(boolean isRead) {
        LocalDateTime now = LocalDateTime.now();
        IdentityDependency identityDep = new IdentityDependency(
                identityId, Authority.USER, "owner@gmail.com", "+79130000000",
                true, "Иван", "Иванов", "Иванович", null
        );
        NoteDependency noteDep = new NoteDependency(
                noteId, "Тестовая заметка", "Описание", now, now, null, List.of(), identityDep
        );
        return new NotificationResponse(notificationId, noteDep, "Напоминание", now, isRead);
    }
}
