package org.burgas.notesflow.dao.file;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.burgas.notesflow.dao.contract.Dao;
import org.burgas.notesflow.dao.contract.Part;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Entity
public final class File implements Part, Dao {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id")
    private UUID id;

    @Column(name = "name")
    private String name;

    @Column(name = "content_type")
    private String contentType;

    @Column(name = "data")
    private byte[] data;

    @Column(name = "created_at")
    private LocalDateTime createdAt;
}
