package org.burgas.notesflow.integration;

import jakarta.persistence.EntityManager;
import org.burgas.notesflow.dao.identity.Authority;
import org.burgas.notesflow.dto.auth.AuthRequest;
import org.burgas.notesflow.dto.auth.AuthResponse;
import org.burgas.notesflow.dto.identity.IdentityRequest;
import org.burgas.notesflow.dto.identity.IdentityResponse;
import org.burgas.notesflow.dto.note.NoteResponse;
import org.burgas.notesflow.redis.RedisKeys;
import org.junit.jupiter.api.AfterEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.support.TransactionTemplate;
import tools.jackson.databind.ObjectMapper;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
public abstract class IntegrationTestBase {

    @Autowired
    protected MockMvc mockMvc;

    @Autowired
    protected ObjectMapper objectMapper;

    @Autowired
    protected EntityManager entityManager;

    @Autowired
    protected TransactionTemplate transactionTemplate;

    @Autowired
    protected RedisTemplate<String, IdentityResponse> identityRedisTemplate;

    @Autowired
    protected RedisTemplate<String, NoteResponse> noteRedisTemplate;

    @Autowired
    protected StringRedisTemplate stringRedisTemplate;

    protected final Set<UUID> trackedIdentityIds = new HashSet<>();
    protected final Set<UUID> trackedNoteIds = new HashSet<>();
    protected final Set<UUID> trackedImageIds = new HashSet<>();
    protected final Set<UUID> trackedFileIds = new HashSet<>();
    protected final Set<String> trackedTokens = new HashSet<>();

    protected record TestUser(IdentityResponse identity, String password, MockHttpSession session, String token) {
    }

    @AfterEach
    void cleanupTestEntities() {
        transactionTemplate.executeWithoutResult(_ -> {
            if (!trackedIdentityIds.isEmpty()) {
                @SuppressWarnings("unchecked")
                List<UUID> dbNoteIds = entityManager.createNativeQuery(
                                "select id from note where identity_id in (:ids)", UUID.class)
                        .setParameter("ids", trackedIdentityIds)
                        .getResultList();
                trackedNoteIds.addAll(dbNoteIds);

                @SuppressWarnings("unchecked")
                List<UUID> identityImgIds = entityManager.createNativeQuery(
                                "select image_id from identity where id in (:ids) and image_id is not null", UUID.class)
                        .setParameter("ids", trackedIdentityIds)
                        .getResultList();
                trackedImageIds.addAll(identityImgIds);
            }

            if (!trackedNoteIds.isEmpty()) {
                @SuppressWarnings("unchecked")
                List<UUID> noteImgIds = entityManager.createNativeQuery(
                                "select image_id from note where id in (:ids) and image_id is not null", UUID.class)
                        .setParameter("ids", trackedNoteIds)
                        .getResultList();
                trackedImageIds.addAll(noteImgIds);

                @SuppressWarnings("unchecked")
                List<UUID> noteFileIds = entityManager.createNativeQuery(
                                "select file_id from note_file where note_id in (:ids)", UUID.class)
                        .setParameter("ids", trackedNoteIds)
                        .getResultList();
                trackedFileIds.addAll(noteFileIds);

                entityManager.createNativeQuery("delete from notification where note_id in (:ids)")
                        .setParameter("ids", trackedNoteIds)
                        .executeUpdate();
                entityManager.createNativeQuery("delete from note_file where note_id in (:ids)")
                        .setParameter("ids", trackedNoteIds)
                        .executeUpdate();
                entityManager.createNativeQuery("delete from note where id in (:ids)")
                        .setParameter("ids", trackedNoteIds)
                        .executeUpdate();
            }

            if (!trackedIdentityIds.isEmpty()) {
                entityManager.createNativeQuery("delete from identity where id in (:ids)")
                        .setParameter("ids", trackedIdentityIds)
                        .executeUpdate();
            }

            if (!trackedImageIds.isEmpty()) {
                entityManager.createNativeQuery("delete from image where id in (:ids)")
                        .setParameter("ids", trackedImageIds)
                        .executeUpdate();
            }
            if (!trackedFileIds.isEmpty()) {
                entityManager.createNativeQuery("delete from file where id in (:ids)")
                        .setParameter("ids", trackedFileIds)
                        .executeUpdate();
            }
        });

        trackedIdentityIds.forEach(id -> identityRedisTemplate.delete(String.format(RedisKeys.identityKey, id)));
        trackedNoteIds.forEach(id -> noteRedisTemplate.delete(String.format(RedisKeys.noteKey, id)));
        trackedTokens.forEach(token -> stringRedisTemplate.delete(String.format(RedisKeys.jwtBlacklistKey, token)));

        trackedIdentityIds.clear();
        trackedNoteIds.clear();
        trackedImageIds.clear();
        trackedFileIds.clear();
        trackedTokens.clear();
    }

    protected TestUser registerAndLogin(Authority authority) throws Exception {
        String suffix = UUID.randomUUID().toString().substring(0, 8);
        String email = "test_" + suffix + "@gmail.com";
        String password = "Password123";
        String phone = "+7913" + ThreadLocalRandom.current().nextInt(1000000, 9999999);

        IdentityRequest createRequest = new IdentityRequest(
                null, authority, email, password, phone, true,
                "Тест", "Тестов", "Тестович"
        );

        MvcResult createResult = mockMvc.perform(post("/api/v1/identities/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createRequest)))
                .andExpect(status().isOk())
                .andReturn();

        IdentityResponse created = objectMapper.readValue(
                createResult.getResponse().getContentAsString(),
                IdentityResponse.class
        );
        trackedIdentityIds.add(created.id());

        MockHttpSession session = new MockHttpSession();
        AuthRequest authRequest = new AuthRequest(email, password);

        MvcResult loginResult = mockMvc.perform(post("/api/v1/auth/login")
                        .session(session)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(authRequest)))
                .andExpect(status().isOk())
                .andReturn();

        AuthResponse authResponse = objectMapper.readValue(
                loginResult.getResponse().getContentAsString(),
                AuthResponse.class
        );
        trackedTokens.add(authResponse.token());

        return new TestUser(created, password, session, authResponse.token());
    }
}
