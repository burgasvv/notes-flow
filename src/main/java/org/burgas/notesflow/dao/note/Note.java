package org.burgas.notesflow.dao.note;

import jakarta.persistence.*;
import lombok.Data;
import org.burgas.notesflow.dao.contract.Dao;
import org.burgas.notesflow.dao.file.File;
import org.burgas.notesflow.dao.identity.Identity;
import org.burgas.notesflow.dao.image.Image;
import org.burgas.notesflow.dao.notification.Notification;

import java.time.LocalDateTime;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.UUID;

@Data
@Entity
@NamedEntityGraph(
        name = "note-entity-graph",
        attributeNodes = {
                @NamedAttributeNode(value = "identity", subgraph = "identity-subgraph"),
                @NamedAttributeNode(value = "image"),
                @NamedAttributeNode(value = "files"),
                @NamedAttributeNode(value = "notification")
        },
        subgraphs = {
                @NamedSubgraph(
                        name = "identity-subgraph",
                        attributeNodes = {
                                @NamedAttributeNode(value = "image")
                        }
                )
        }
)
public class Note implements Dao {

    @Id
    @Column(name = "id")
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "title")
    private String title;

    @Column(name = "description")
    private String description;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "time")
    private LocalDateTime time;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "identity_id", referencedColumnName = "id")
    private Identity identity;

    @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    @JoinColumn(name = "image_id", referencedColumnName = "id")
    private Image image;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "note_file",
            joinColumns = @JoinColumn(name = "note_id", referencedColumnName = "id"),
            inverseJoinColumns = @JoinColumn(name = "file_id", referencedColumnName = "id")
    )
    private Set<File> files = new LinkedHashSet<>();

    public void addFile(File file) {
        if (this.files == null) {
            this.files = new LinkedHashSet<>();
        }
        if (file != null) {
            this.files.add(file);
        }
    }

    public void removeFile(File file) {
        if (this.files != null && file != null) {
            this.files.remove(file);
        }
    }

    @OneToOne(mappedBy = "note", cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    private Notification notification;
}
