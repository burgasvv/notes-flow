package org.burgas.notesflow.service;

import jakarta.servlet.http.Part;
import lombok.RequiredArgsConstructor;
import org.burgas.notesflow.dao.file.File;
import org.burgas.notesflow.dao.note.Note;
import org.burgas.notesflow.dto.identity.IdentityDependency;
import org.burgas.notesflow.dto.identity.IdentityResponse;
import org.burgas.notesflow.dto.note.NoteRequest;
import org.burgas.notesflow.dto.note.NoteResponse;
import org.burgas.notesflow.mapper.NoteMapper;
import org.burgas.notesflow.redis.CacheHandler;
import org.burgas.notesflow.redis.RedisKeys;
import org.burgas.notesflow.repository.NoteRepository;
import org.burgas.notesflow.service.contract.CrudOps;
import org.burgas.notesflow.service.contract.FileOps;
import org.burgas.notesflow.service.contract.ImageOps;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.time.Duration;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(propagation = Propagation.NOT_SUPPORTED, readOnly = true)
public class NoteService implements CacheHandler<NoteResponse>, CrudOps<Note, NoteRequest, NoteResponse>, FileOps, ImageOps {

    private static final Duration CACHE_TTL = Duration.ofMinutes(15);

    private final NoteRepository noteRepository;
    private final NoteMapper noteMapper;
    private final ImageService imageService;
    private final FileService fileService;

    private final RedisTemplate<String, IdentityResponse> identityResponseRedisTemplate;
    private final RedisTemplate<String, NoteResponse> noteResponseRedisTemplate;

    @Override
    public void handleCache(NoteResponse response) {
        Runnable evictAction = () -> {
            String noteKey = String.format(RedisKeys.noteKey, response.id());
            noteResponseRedisTemplate.delete(noteKey);

            IdentityDependency identity = response.identity();
            if (identity != null) {
                String identityKey = String.format(RedisKeys.identityKey, identity.id());
                identityResponseRedisTemplate.delete(identityKey);
            }
        };

        if (TransactionSynchronizationManager.isActualTransactionActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    evictAction.run();
                }
            });
        } else {
            evictAction.run();
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<NoteResponse> findAll() {
        return noteRepository.findAll()
                .stream()
                .map(noteMapper::toResponse)
                .toList();
    }

    @Override
    public Note findEntity(UUID id) {
        return noteRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Note not found"));
    }

    @Override
    @Transactional(readOnly = true)
    public NoteResponse findById(UUID id) {
        String noteKey = String.format(RedisKeys.noteKey, id);
        NoteResponse cached = noteResponseRedisTemplate.opsForValue().get(noteKey);
        if (cached != null) return cached;

        NoteResponse response = noteMapper.toResponse(findEntity(id));
        noteResponseRedisTemplate.opsForValue().set(noteKey, response, CACHE_TTL);
        return response;
    }

    @Override
    @Transactional(
            isolation = Isolation.READ_COMMITTED,
            propagation = Propagation.REQUIRED,
            rollbackFor = Throwable.class
    )
    public NoteResponse create(NoteRequest request) {
        Note note = noteRepository.save(noteMapper.toEntity(request));
        NoteResponse noteResponse = noteMapper.toResponse(note);
        handleCache(noteResponse);
        return noteResponse;
    }

    @Override
    @Transactional(
            isolation = Isolation.READ_COMMITTED,
            propagation = Propagation.REQUIRED,
            rollbackFor = Throwable.class
    )
    public NoteResponse update(NoteRequest request) {
        if (request.id() == null) throw new IllegalArgumentException("Note request id is null");
        Note note = noteRepository.save(noteMapper.toEntity(request));
        NoteResponse noteResponse = noteMapper.toResponse(note);
        handleCache(noteResponse);
        return noteResponse;
    }

    @Override
    @Transactional(
            isolation = Isolation.READ_COMMITTED,
            propagation = Propagation.REQUIRED,
            rollbackFor = Throwable.class
    )
    public void delete(UUID id) {
        Note note = findEntity(id);
        NoteResponse noteResponse = noteMapper.toResponse(note);

        Set<File> files = note.getFiles();
        List<UUID> fileIds = files != null
                ? files.stream().map(File::getId).toList()
                : List.of();

        if (files != null) {
            files.clear();
        }

        noteRepository.delete(note);
        noteRepository.flush();

        fileIds.forEach(fileService::delete);
        handleCache(noteResponse);
    }

    @Override
    @Transactional(
            isolation = Isolation.READ_COMMITTED,
            propagation = Propagation.REQUIRED,
            rollbackFor = Throwable.class
    )
    public void uploadImage(UUID entityId, Part part) {
        Note note = findEntity(entityId);
        if (note.getImage() != null) throw new IllegalArgumentException("Note image already set");

        note.setImage(imageService.upload(part));
        NoteResponse noteResponse = noteMapper.toResponse(note);
        handleCache(noteResponse);
    }

    @Override
    @Transactional(
            isolation = Isolation.READ_COMMITTED,
            propagation = Propagation.REQUIRED,
            rollbackFor = Throwable.class
    )
    public void removeImage(UUID entityId) {
        Note note = findEntity(entityId);
        if (note.getImage() == null) throw new IllegalArgumentException("Note image is not set");

        UUID imageId = note.getImage().getId();
        note.setImage(null);
        noteRepository.flush();

        imageService.delete(imageId);
        NoteResponse noteResponse = noteMapper.toResponse(note);
        handleCache(noteResponse);
    }

    @Override
    @Transactional(
            isolation = Isolation.READ_COMMITTED,
            propagation = Propagation.REQUIRED,
            rollbackFor = Throwable.class
    )
    public void uploadFile(UUID entityId, Part part) {
        Note note = findEntity(entityId);
        note.addFile(fileService.upload(part));
        NoteResponse noteResponse = noteMapper.toResponse(note);
        handleCache(noteResponse);
    }

    @Override
    @Transactional(
            isolation = Isolation.READ_COMMITTED,
            propagation = Propagation.REQUIRED,
            rollbackFor = Throwable.class
    )
    public void removeFile(UUID entityId, UUID fileId) {
        Note note = findEntity(entityId);
        File file = fileService.findEntity(fileId);
        if (!note.getFiles().contains(file))
            throw new IllegalArgumentException("File does not belong to this note");
        note.removeFile(file);
        noteRepository.flush();

        fileService.delete(fileId);
        NoteResponse noteResponse = noteMapper.toResponse(note);
        handleCache(noteResponse);
    }
}
