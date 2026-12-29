package org.burgas.notesflow.repository;

import org.burgas.notesflow.dao.notification.Notification;
import org.jspecify.annotations.NonNull;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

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
    List<Notification> findAllByNoteIdentityIdOrderByCreatedAtAsc(UUID identityId);
}
