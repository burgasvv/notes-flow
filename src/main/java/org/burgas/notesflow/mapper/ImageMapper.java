package org.burgas.notesflow.mapper;

import jakarta.servlet.http.Part;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import org.burgas.notesflow.dao.image.Image;
import org.burgas.notesflow.dto.image.ImageDependency;
import org.burgas.notesflow.mapper.contract.DependencyMapper;
import org.burgas.notesflow.mapper.contract.PartMapper;
import org.burgas.notesflow.repository.ImageRepository;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ImageMapper implements PartMapper<Image>, DependencyMapper<Image, ImageDependency> {

    final ImageRepository imageRepository;

    @SneakyThrows
    @Override
    public Image toEntity(Part part) {
        var image = new Image();
        image.setName(part.getSubmittedFileName());
        image.setContentType(part.getContentType());
        image.setData(part.getInputStream().readAllBytes());
        return image;
    }

    @Override
    public ImageDependency toDependency(Image entity) {
        if (entity == null) return null;
        return new ImageDependency(entity.getId(), entity.getName(), entity.getContentType());
    }
}
