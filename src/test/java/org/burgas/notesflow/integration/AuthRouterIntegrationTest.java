package org.burgas.notesflow.integration;

import org.burgas.notesflow.dao.identity.Authority;
import org.burgas.notesflow.dto.auth.AuthRequest;
import org.burgas.notesflow.dto.auth.AuthResponse;
import org.burgas.notesflow.dto.identity.IdentityRequest;
import org.burgas.notesflow.dto.identity.IdentityResponse;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MvcResult;

import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class AuthRouterIntegrationTest extends IntegrationTestBase {

    @Test
    void loginRejectDuplicateLoginAndLogoutInvalidatesSession() throws Exception {
        String suffix = UUID.randomUUID().toString().substring(0, 8);
        String email = "auth_" + suffix + "@gmail.com";
        String password = "SecretPassword123";

        IdentityRequest createReq = new IdentityRequest(
                null, Authority.USER, email, password,
                "+7915" + ThreadLocalRandom.current().nextInt(1000000, 9999999),
                true, "Алексей", "Смирнов", "Олегович"
        );

        MvcResult createRes = mockMvc.perform(post("/api/v1/identities/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createReq)))
                .andExpect(status().isOk())
                .andReturn();

        IdentityResponse created = objectMapper.readValue(
                createRes.getResponse().getContentAsString(),
                IdentityResponse.class
        );
        trackedIdentityIds.add(created.id());

        MockHttpSession session = new MockHttpSession();
        AuthRequest authReq = new AuthRequest(email, password);

        // 1. Успешный вход и сохранение токена для последующей очистки из Redis
        MvcResult loginRes = mockMvc.perform(post("/api/v1/auth/login")
                        .session(session)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(authReq)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value(email))
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andReturn();

        AuthResponse authResponse = objectMapper.readValue(
                loginRes.getResponse().getContentAsString(),
                AuthResponse.class
        );
        trackedTokens.add(authResponse.token());

        // 2. Повторный логин с той же сессией отклоняется
        mockMvc.perform(post("/api/v1/auth/login")
                        .session(session)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(authReq)))
                .andExpect(status().isBadRequest());

        // 3. Выход из системы (заносит токен в jwt:blacklist)
        mockMvc.perform(post("/api/v1/auth/logout")
                        .session(session))
                .andExpect(status().isOk());

        // 4. Запрос после logout отклоняется (403 Forbidden)
        mockMvc.perform(get("/api/v1/identities/by-id")
                        .session(session)
                        .param("identityId", created.id().toString()))
                .andExpect(status().isForbidden());
    }
}
