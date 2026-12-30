package org.burgas.notesflow.repository;

import org.burgas.notesflow.dao.note.Note;
import org.jspecify.annotations.NonNull;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface NoteRepository extends JpaRepository<Note, UUID> {

    @Override
    @EntityGraph(value = "note-entity-graph")
    @NonNull Optional<Note> findById(@NonNull UUID uuid);

    @Override
    @EntityGraph(value = "note-entity-graph")
    @NonNull List<Note> findAll();

    @EntityGraph(value = "note-entity-graph")
    List<Note> findAllByTimeLessThanEqualAndNotificationIsNull(LocalDateTime time);

    @Query("select n.identity.id from Note n where n.id = :noteId")
    Optional<UUID> findOwnerIdByNoteId(@Param("noteId") UUID noteId);
}
