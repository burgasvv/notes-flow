package org.burgas.notesflow.repository;

import org.burgas.notesflow.dao.notification.Notification;
import org.jspecify.annotations.NonNull;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface NotificationRepository extends JpaRepository<Notification, UUID> {

    @Override
    @EntityGraph(value = "notification-entity-graph")
    @NonNull Optional<Notification> findById(@NonNull UUID uuid);

    @Override
    @EntityGraph(value = "notification-entity-graph")
    @NonNull List<Notification> findAll();

    @EntityGraph(value = "notification-entity-graph")
    List<Notification> findAllByNoteIdentityIdAndIsReadFalseOrderByCreatedAtAsc(UUID identityId);

    @Modifying
    @Query("update Notification n set n.isRead = true where n.note.identity.id = :identityId and n.isRead = false")
    void markAllAsReadByIdentityId(@Param("identityId") UUID identityId);

    @Query("select n.note.identity.id from Notification n where n.id = :notificationId")
    Optional<UUID> findOwnerIdByNotificationId(@Param("notificationId") UUID notificationId);
}
