package org.burgas.notesflow.service;

import lombok.RequiredArgsConstructor;
import org.burgas.notesflow.dao.notification.Notification;
import org.burgas.notesflow.dto.notification.NotificationRequest;
import org.burgas.notesflow.dto.notification.NotificationResponse;
import org.burgas.notesflow.mapper.NotificationMapper;
import org.burgas.notesflow.repository.NotificationRepository;
import org.burgas.notesflow.service.contract.CollectionOps;
import org.burgas.notesflow.service.contract.CreateOps;
import org.burgas.notesflow.service.contract.EntityOps;
import org.burgas.notesflow.service.contract.ReadOps;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(propagation = Propagation.NOT_SUPPORTED, readOnly = true)
public class NotificationService implements CollectionOps<NotificationResponse>, EntityOps<Notification>,
        ReadOps<NotificationResponse>, CreateOps<NotificationRequest, NotificationResponse> {

    private final NotificationRepository notificationRepository;
    private final NotificationMapper notificationMapper;

    public List<NotificationResponse> findUnreadByIdentityId(UUID identityId) {
        return notificationRepository.findAllByNoteIdentityIdAndIsReadFalseOrderByCreatedAtAsc(identityId)
                .stream()
                .map(notificationMapper::toResponse)
                .toList();
    }

    @Override
    public List<NotificationResponse> findAll() {
        return notificationRepository.findAll().stream().map(notificationMapper::toResponse).toList();
    }

    @Override
    public Notification findEntity(UUID id) {
        return notificationRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Notification not found"));
    }

    @Override
    public NotificationResponse findById(UUID id) {
        return notificationMapper.toResponse(findEntity(id));
    }

    @Override
    @Transactional(
            isolation = Isolation.READ_COMMITTED,
            propagation = Propagation.REQUIRED,
            rollbackFor = Throwable.class
    )
    public NotificationResponse create(NotificationRequest request) {
        Notification notification = notificationRepository.save(notificationMapper.toEntity(request));
        return notificationMapper.toResponse(notification);
    }

    @Transactional(
            isolation = Isolation.READ_COMMITTED,
            propagation = Propagation.REQUIRED,
            rollbackFor = Throwable.class
    )
    public NotificationResponse markAsRead(UUID notificationId) {
        Notification notification = findEntity(notificationId);
        if (Boolean.TRUE.equals(notification.getIsRead())) {
            throw new IllegalArgumentException("Notification is already marked as read");
        }
        notification.setIsRead(true);
        return notificationMapper.toResponse(notification);
    }

    @Transactional(
            isolation = Isolation.READ_COMMITTED,
            propagation = Propagation.REQUIRED,
            rollbackFor = Throwable.class
    )
    public void markAllAsRead(UUID identityId) {
        List<Notification> unread = notificationRepository
                .findAllByNoteIdentityIdAndIsReadFalseOrderByCreatedAtAsc(identityId);
        if (unread.isEmpty()) {
            return;
        }
        notificationRepository.markAllAsReadByIdentityId(identityId);
    }
}
