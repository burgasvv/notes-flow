package org.burgas.notesflow.service;

import jakarta.servlet.http.Part;
import lombok.RequiredArgsConstructor;
import org.burgas.notesflow.dao.file.File;
import org.burgas.notesflow.mapper.FileMapper;
import org.burgas.notesflow.repository.FileRepository;
import org.burgas.notesflow.service.contract.DeleteOps;
import org.burgas.notesflow.service.contract.EntityOps;
import org.burgas.notesflow.service.contract.PartOps;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(propagation = Propagation.NOT_SUPPORTED, readOnly = true)
public class FileService implements EntityOps<File>, PartOps<File>, DeleteOps {

    private final FileMapper fileMapper;
    private final FileRepository fileRepository;

    @Override
    public File findEntity(UUID id) {
        return fileRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("File not found"));
    }

    @Override
    @Transactional(
            isolation = Isolation.READ_COMMITTED,
            propagation = Propagation.REQUIRED,
            rollbackFor = Throwable.class
    )
    public File upload(Part part) {
        return fileRepository.save(fileMapper.toEntity(part));
    }

    @Override
    @Transactional(
            isolation = Isolation.READ_COMMITTED,
            propagation = Propagation.REQUIRED,
            rollbackFor = Throwable.class
    )
    public void delete(UUID id) {
        fileRepository.delete(findEntity(id));
    }
}
