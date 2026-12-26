package org.burgas.notesflow.service;

import lombok.RequiredArgsConstructor;
import org.burgas.notesflow.dao.identity.Identity;
import org.burgas.notesflow.dao.image.Image;
import org.burgas.notesflow.dto.identity.IdentityRequest;
import org.burgas.notesflow.dto.identity.IdentityResponse;
import org.burgas.notesflow.dto.note.NoteResponse;
import org.burgas.notesflow.mapper.IdentityMapper;
import org.burgas.notesflow.redis.CacheHandler;
import org.burgas.notesflow.redis.RedisKeys;
import org.burgas.notesflow.repository.IdentityRepository;
import org.burgas.notesflow.service.contract.CrudOps;
import org.jspecify.annotations.NonNull;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(propagation = Propagation.NOT_SUPPORTED, readOnly = true)
public class IdentityService implements CacheHandler<Identity>, CrudOps<Identity, IdentityRequest, IdentityResponse> {

    private final IdentityMapper identityMapper;
    private final IdentityRepository identityRepository;
    private final ImageService imageService;

    private final RedisTemplate<String, IdentityResponse> identityRedisTemplate;
    private final RedisTemplate<String, NoteResponse> noteRedisTemplate;

    @Override
    public void handleCache(Identity entity) {
        String identityKey = String.format(RedisKeys.identityKey, entity.getId());
        identityRedisTemplate.delete(identityKey);
        entity.getNotes().forEach(note -> {
            String noteKey = String.format(RedisKeys.noteKey, note.getId());
            noteRedisTemplate.delete(noteKey);
        });
    }

    private @NonNull IdentityResponse handleIdentityResponse(Identity identity) {
        String identityKey = String.format(RedisKeys.identityKey, identity.getId());
        IdentityResponse identityResponse = identityMapper.toResponse(identity);
        identityRedisTemplate.opsForValue().set(identityKey, identityResponse);
        return identityResponse;
    }

    @Override
    public List<IdentityResponse> findAll() {
        return identityRepository.findAll().parallelStream()
                .map(identityMapper::toResponse)
                .toList();
    }

    @Override
    public Identity findEntity(UUID id) {
        return identityRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Identity not found"));
    }

    @Override
    public IdentityResponse findById(UUID id) {
        String identityKey = String.format(RedisKeys.identityKey, id);
        if (identityRedisTemplate.hasKey(identityKey)) {
            return identityRedisTemplate.opsForValue().get(identityKey);
        } else {
            IdentityResponse identityResponse = identityMapper.toResponse(findEntity(id));
            identityRedisTemplate.opsForValue().set(identityKey, identityResponse);
            return identityResponse;
        }
    }

    @Override
    @Transactional(
            isolation = Isolation.READ_COMMITTED,
            propagation = Propagation.REQUIRED,
            rollbackFor = Throwable.class
    )
    public IdentityResponse create(IdentityRequest request) {
        Identity identity = identityRepository.save(identityMapper.toEntity(request));
        handleCache(identity);
        return handleIdentityResponse(identity);
    }

    @Override
    @Transactional(
            isolation = Isolation.READ_COMMITTED,
            propagation = Propagation.REQUIRED,
            rollbackFor = Throwable.class
    )
    public IdentityResponse update(IdentityRequest request) {
        if (request.id() == null) throw new IllegalArgumentException("Identity id is null");
        Identity identity = identityRepository.save(identityMapper.toEntity(request));
        handleCache(identity);
        return handleIdentityResponse(identity);
    }

    @Override
    @Transactional(
            isolation = Isolation.READ_COMMITTED,
            propagation = Propagation.REQUIRED,
            rollbackFor = Throwable.class
    )
    public void delete(UUID id) {
        Identity identity = findEntity(id);
        Image image = identity.getImage();
        if (image != null) imageService.delete(image.getId());
        identityRepository.delete(identity);
        handleCache(identity);
    }
}
