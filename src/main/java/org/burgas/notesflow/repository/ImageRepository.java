package org.burgas.notesflow.repository;

import org.burgas.notesflow.dao.image.Image;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface ImageRepository extends JpaRepository<Image, UUID> {

    @Query("""
            select coalesce(i.id, n.identity.id)
            from Image img
            left join Identity i on i.image.id = img.id
            left join Note n on n.image.id = img.id
            where img.id = :imageId
            """)
    Optional<UUID> findOwnerIdByImageId(@Param("imageId") UUID imageId);
}
