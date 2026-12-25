package org.burgas.notesflow.dao.image;

import jakarta.persistence.*;
import lombok.Data;
import org.burgas.notesflow.dao.contract.Dao;
import org.burgas.notesflow.dao.contract.Part;

import java.util.UUID;

@Data
@Entity
public final class Image implements Part, Dao {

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
}
