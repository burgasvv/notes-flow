package org.burgas.notesflow.dao.notification;

import jakarta.persistence.*;
import lombok.Data;
import org.burgas.notesflow.dao.contract.Dao;
import org.burgas.notesflow.dao.note.Note;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Entity
@NamedEntityGraph(
        name = "notification-entity-graph",
        attributeNodes = {
                @NamedAttributeNode(value = "note", subgraph = "note-subgraph")
        },
        subgraphs = {
                @NamedSubgraph(
                        name = "note-subgraph",
                        attributeNodes = {
                                @NamedAttributeNode(value = "identity", subgraph = "identity-subgraph"),
                                @NamedAttributeNode(value = "image"),
                                @NamedAttributeNode(value = "files")
                        }
                ),
                @NamedSubgraph(
                        name = "identity-subgraph",
                        attributeNodes = {
                                @NamedAttributeNode(value = "image")
                        }
                )
        }
)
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

    @Column(name = "is_read")
    private Boolean isRead = false;
}
