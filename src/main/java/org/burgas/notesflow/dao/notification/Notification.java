package org.burgas.notesflow.dao.notification;

import jakarta.persistence.*;
import lombok.Data;
import org.burgas.notesflow.dao.contract.Dao;
import org.burgas.notesflow.dao.note.Note;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Entity
public class Notification implements Dao {

    @Id
    @Column(name = "id")
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @OneToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "note_id", referencedColumnName = "id")
    private Note note;

    @Column(name = "description")
    private String description;

    @Column(name = "created_at")
    private LocalDateTime createdAt;
}
