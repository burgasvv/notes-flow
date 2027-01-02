package org.burgas.notesflow.integration;

import jakarta.servlet.ServletException;
import org.burgas.notesflow.dao.identity.Authority;
import org.burgas.notesflow.dto.auth.AuthRequest;
import org.burgas.notesflow.dto.auth.AuthResponse;
import org.burgas.notesflow.dto.identity.IdentityRequest;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MvcResult;

import java.util.concurrent.ThreadLocalRandom;

import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class IdentityRouterIntegrationTest extends IntegrationTestBase {

    @Test
    void identityCrudPasswordChangeAdminEndpointsAndOwnershipFilter() throws Exception {
        TestUser admin = registerAndLogin(Authority.ADMIN);
        TestUser user = registerAndLogin(Authority.USER);

        // 1. Админский список всех пользователей: ADMIN -> 200, USER -> 403
        mockMvc.perform(get("/api/v1/identities").session(admin.session()))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/v1/identities").session(user.session()))
                .andExpect(status().isForbidden());

        // 2. Чужой профиль блокируется в IdentityFilter через SecurityException
        ServletException ex = assertThrows(ServletException.class, () ->
                mockMvc.perform(get("/api/v1/identities/by-id")
                        .session(user.session())
                        .param("identityId", admin.identity().id().toString()))
        );
        assertInstanceOf(SecurityException.class, ex.getCause());

        // 3. Обновление своего телефона
        String newPhone = "+7916" + ThreadLocalRandom.current().nextInt(1000000, 9999999);
        IdentityRequest updateReq = new IdentityRequest(
                user.identity().id(), null, null, null, newPhone, null, null, null, null
        );
        mockMvc.perform(put("/api/v1/identities/update")
                        .session(user.session())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateReq)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.phone").value(newPhone));

        // 4. Смена пароля (старый токен попадает в jwt:blacklist, его мы уже сохранили в registerAndLogin)
        String newPassword = "NewStrongPassword999";
        IdentityRequest changePassReq = new IdentityRequest(
                user.identity().id(), null, null, newPassword, null, null, null, null, null
        );
        mockMvc.perform(put("/api/v1/identities/change-password")
                        .session(user.session())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(changePassReq)))
                .andExpect(status().isOk());

        MockHttpSession newSession = new MockHttpSession();
        AuthRequest authRequest = new AuthRequest(user.identity().email(), newPassword);
        MvcResult reloginRes = mockMvc.perform(post("/api/v1/auth/login")
                        .session(newSession)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(authRequest)))
                .andExpect(status().isOk())
                .andReturn();

        AuthResponse reloginAuth = objectMapper.readValue(
                reloginRes.getResponse().getContentAsString(),
                AuthResponse.class
        );
        trackedTokens.add(reloginAuth.token());

        // 5. Админ меняет статус пользователя на false
        IdentityRequest statusReq = new IdentityRequest(
                user.identity().id(), null, null, null, null, false, null, null, null
        );
        mockMvc.perform(put("/api/v1/identities/change-status")
                        .session(admin.session())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(statusReq)))
                .andExpect(status().isOk());

        // Проверяем, что статус обновился на false и новый вход заблокирован (DisabledException -> 400 Bad Request)
        mockMvc.perform(get("/api/v1/identities/by-id")
                        .session(newSession)
                        .param("identityId", user.identity().id().toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(false));

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(authRequest)))
                .andExpect(status().isBadRequest());

        // 6. Удаление своего аккаунта (204 No Content)
        mockMvc.perform(delete("/api/v1/identities/delete")
                        .session(admin.session())
                        .param("identityId", admin.identity().id().toString()))
                .andExpect(status().isNoContent());
        trackedIdentityIds.remove(admin.identity().id());
    }
}
