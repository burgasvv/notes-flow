package org.burgas.notesflow.repository;

import org.burgas.notesflow.dao.file.File;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface FileRepository extends JpaRepository<File, UUID> {
}
