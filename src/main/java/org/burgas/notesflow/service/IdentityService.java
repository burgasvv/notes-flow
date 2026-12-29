package org.burgas.notesflow.service;

import jakarta.servlet.http.Part;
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
import org.burgas.notesflow.service.contract.ImageOps;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.time.Duration;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(propagation = Propagation.NOT_SUPPORTED, readOnly = true)
public class IdentityService implements CacheHandler<IdentityResponse>, CrudOps<Identity, IdentityRequest, IdentityResponse>, ImageOps {

    private final IdentityMapper identityMapper;
    private final IdentityRepository identityRepository;
    private final ImageService imageService;
    private final PasswordEncoder passwordEncoder;

    private final RedisTemplate<String, IdentityResponse> identityRedisTemplate;
    private final RedisTemplate<String, NoteResponse> noteRedisTemplate;

    @Override
    public void handleCache(IdentityResponse identityResponse) {
        Runnable evictAction = () -> {
            String identityKey = String.format(RedisKeys.identityKey, identityResponse.id());
            identityRedisTemplate.delete(identityKey);
            if (identityResponse.notes() != null) {
                identityResponse.notes().forEach(note -> {
                    String noteKey = String.format(RedisKeys.noteKey, note.id());
                    noteRedisTemplate.delete(noteKey);
                });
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
    public List<IdentityResponse> findAll() {
        return identityRepository.findAll().stream()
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
        IdentityResponse cached = identityRedisTemplate.opsForValue().get(identityKey);
        if (cached != null) {
            return cached;
        }
        IdentityResponse identityResponse = identityMapper.toResponse(findEntity(id));
        identityRedisTemplate.opsForValue().set(identityKey, identityResponse, Duration.ofMinutes(15));
        return identityResponse;
    }

    @Override
    @Transactional(
            isolation = Isolation.READ_COMMITTED,
            propagation = Propagation.REQUIRED,
            rollbackFor = Throwable.class
    )
    public IdentityResponse create(IdentityRequest request) {
        Identity identity = identityRepository.save(identityMapper.toEntity(request));
        return identityMapper.toResponse(identity);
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
        IdentityResponse identityResponse = identityMapper.toResponse(identity);
        handleCache(identityResponse);
        return identityResponse;
    }

    @Override
    @Transactional(
            isolation = Isolation.READ_COMMITTED,
            propagation = Propagation.REQUIRED,
            rollbackFor = Throwable.class
    )
    public void delete(UUID id) {
        Identity identity = findEntity(id);
        IdentityResponse identityResponse = identityMapper.toResponse(identity);
        Image image = identity.getImage();
        if (image != null) imageService.delete(image.getId());
        identityRepository.delete(identity);
        handleCache(identityResponse);
    }

    @Transactional(
            isolation = Isolation.READ_COMMITTED,
            propagation = Propagation.REQUIRED,
            rollbackFor = Throwable.class
    )
    public void changePassword(IdentityRequest identityRequest) {
        if (identityRequest.id() == null) throw new IllegalArgumentException("Identity id is null");
        if (identityRequest.password() == null) throw new IllegalArgumentException("Identity new password is null");

        Identity identity = findEntity(identityRequest.id());
        if (passwordEncoder.matches(identityRequest.password(), identity.getPassword()))
            throw new IllegalArgumentException("Passwords matched");

        identity.setPassword(passwordEncoder.encode(identityRequest.password()));
        IdentityResponse identityResponse = identityMapper.toResponse(identity);
        handleCache(identityResponse);
    }

    @Transactional(
            isolation = Isolation.READ_COMMITTED,
            propagation = Propagation.REQUIRED,
            rollbackFor = Throwable.class
    )
    public void changeStatus(IdentityRequest identityRequest) {
        if (identityRequest.id() == null) throw new IllegalArgumentException("Identity id is null");
        if (identityRequest.status() == null) throw new IllegalArgumentException("Identity status is null");

        Identity identity = findEntity(identityRequest.id());
        if (identity.getStatus() == identityRequest.status())
            throw new IllegalArgumentException("Statuses matched");

        identity.setStatus(identityRequest.status());
        IdentityResponse identityResponse = identityMapper.toResponse(identity);
        handleCache(identityResponse);
    }

    @Override
    @Transactional(
            isolation = Isolation.READ_COMMITTED,
            propagation = Propagation.REQUIRED,
            rollbackFor = Throwable.class
    )
    public void uploadImage(UUID entityId, Part part) {
        Identity identity = findEntity(entityId);
        if (identity.getImage() != null) throw new IllegalArgumentException("Identity image already exists");
        identity.setImage(imageService.upload(part));

        IdentityResponse identityResponse = identityMapper.toResponse(identity);
        handleCache(identityResponse);
    }

    @Override
    @Transactional(
            isolation = Isolation.READ_COMMITTED,
            propagation = Propagation.REQUIRED,
            rollbackFor = Throwable.class
    )
    public void removeImage(UUID entityId) {
        Identity identity = findEntity(entityId);
        Image image = identity.getImage();
        if (image == null) throw new IllegalArgumentException("Identity image is already null");
        identity.setImage(null);
        imageService.delete(image.getId());

        IdentityResponse identityResponse = identityMapper.toResponse(identity);
        handleCache(identityResponse);
    }
}
