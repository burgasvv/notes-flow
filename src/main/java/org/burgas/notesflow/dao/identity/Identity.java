package org.burgas.notesflow.dao.identity;

import jakarta.persistence.*;
import lombok.Data;
import org.burgas.notesflow.dao.contract.Dao;
import org.burgas.notesflow.dao.image.Image;
import org.burgas.notesflow.dao.note.Note;

import java.util.LinkedHashSet;
import java.util.Set;
import java.util.UUID;

@Data
@Entity
@NamedEntityGraph(
        name = "identity-entity-graph",
        attributeNodes = {
                @NamedAttributeNode(value = "image"),
                @NamedAttributeNode(
                        value = "notes", subgraph = "notes-subgraph"
                )
        },
        subgraphs = {
                @NamedSubgraph(
                        name = "notes-subgraph",
                        attributeNodes = {
                                @NamedAttributeNode(value = "image"),
                                @NamedAttributeNode(value = "files"),
                                @NamedAttributeNode(value = "notification")
                        }
                )
        }
)
public class Identity implements Dao {

    @Id
    @Column(name = "id")
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "authority")
    @Enumerated(value = EnumType.STRING)
    private Authority authority;

    @Column(name = "email")
    private String email;

    @Column(name = "password")
    private String password;

    @Column(name = "phone")
    private String phone;

    @Column(name = "status")
    private Boolean status;

    @Column(name = "firstname")
    private String firstname;

    @Column(name = "lastname")
    private String lastname;

    @Column(name = "patronymic")
    private String patronymic;

    @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    @JoinColumn(name = "image_id", referencedColumnName = "id")
    private Image image;

    @OneToMany(mappedBy = "identity", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private Set<Note> notes = new LinkedHashSet<>();

    public void addNote(final Note note) {
        if (this.notes == null) {
            this.notes = new LinkedHashSet<>();
        }
        if (note != null) {
            this.notes.add(note);
            note.setIdentity(this);
        }
    }
}
