package org.burgas.notesflow.service;

import jakarta.servlet.http.Part;
import lombok.RequiredArgsConstructor;
import org.burgas.notesflow.dao.image.Image;
import org.burgas.notesflow.mapper.ImageMapper;
import org.burgas.notesflow.repository.ImageRepository;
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
public class ImageService implements EntityOps<Image>, PartOps<Image>, DeleteOps {

    private final ImageMapper imageMapper;
    private final ImageRepository imageRepository;

    @Override
    public Image findEntity(UUID id) {
        return imageRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Image not found"));
    }

    @Override
    @Transactional(
            isolation = Isolation.READ_COMMITTED,
            propagation = Propagation.REQUIRED,
            rollbackFor = Throwable.class
    )
    public Image upload(Part part) {
        return imageRepository.save(imageMapper.toEntity(part));
    }

    @Override
    @Transactional(
            isolation = Isolation.READ_COMMITTED,
            propagation = Propagation.REQUIRED,
            rollbackFor = {Throwable.class, RuntimeException.class}
    )
    public void delete(UUID id) {
        imageRepository.delete(findEntity(id));
    }
}
