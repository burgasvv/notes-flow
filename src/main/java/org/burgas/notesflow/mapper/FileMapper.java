package org.burgas.notesflow.mapper;

import jakarta.servlet.http.Part;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import org.burgas.notesflow.dao.file.File;
import org.burgas.notesflow.dto.file.FileDependency;
import org.burgas.notesflow.mapper.contract.DependencyMapper;
import org.burgas.notesflow.mapper.contract.PartMapper;
import org.burgas.notesflow.repository.FileRepository;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
@RequiredArgsConstructor
public class FileMapper implements PartMapper<File>, DependencyMapper<File, FileDependency> {

    final FileRepository fileRepository;

    @SneakyThrows
    @Override
    public File toEntity(Part part) {
        var file = new File();
        file.setName(part.getSubmittedFileName());
        file.setContentType(part.getContentType());
        file.setCreatedAt(LocalDateTime.now());
        file.setData(part.getInputStream().readAllBytes());
        return file;
    }

    @Override
    public FileDependency toDependency(File entity) {
        if (entity == null) return null;
        return new FileDependency(entity.getId(), entity.getName(), entity.getContentType(), entity.getCreatedAt());
    }
}
