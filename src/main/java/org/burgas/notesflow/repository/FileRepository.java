package org.burgas.notesflow.repository;

import org.burgas.notesflow.dao.file.File;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface FileRepository extends JpaRepository<File, UUID> {

    @Query("""
            select n.identity.id
            from Note n
            join n.files f
            where f.id = :fileId
            """)
    Optional<UUID> findOwnerIdByFileId(@Param("fileId") UUID fileId);
}
