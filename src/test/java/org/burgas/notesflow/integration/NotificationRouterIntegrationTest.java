package org.burgas.notesflow.integration;

import jakarta.servlet.ServletException;
import org.burgas.notesflow.dao.identity.Authority;
import org.burgas.notesflow.dto.note.NoteRequest;
import org.burgas.notesflow.dto.note.NoteResponse;
import org.burgas.notesflow.dto.notification.NotificationRequest;
import org.burgas.notesflow.dto.notification.NotificationResponse;
import org.burgas.notesflow.service.NotificationService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MvcResult;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class NotificationRouterIntegrationTest extends IntegrationTestBase {

    @Autowired
    private NotificationService notificationService;

    @Test
    void notificationEndpointsAndOwnershipChecks() throws Exception {
        TestUser owner = registerAndLogin(Authority.USER);
        TestUser stranger = registerAndLogin(Authority.USER);
        TestUser admin = registerAndLogin(Authority.ADMIN);

        LocalDateTime dueTime = LocalDateTime.now().plusHours(2);

        NoteResponse note1 = createNote(owner, "Заметка 1", dueTime);
        NoteResponse note2 = createNote(owner, "Заметка 2", dueTime);

        NotificationResponse notif1 = notificationService.create(
                new NotificationRequest(null, note1.id(), "Напоминание 1", false)
        );
        NotificationResponse notif2 = notificationService.create(
                new NotificationRequest(null, note2.id(), "Напоминание 2", false)
        );

        // 1. Получение уведомления владельцем
        mockMvc.perform(get("/api/v1/notifications/by-id")
                        .session(owner.session())
                        .param("notificationId", notif1.id().toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.isRead").value(false));

        // 2. Чужой пользователь блокируется в NotificationFilter
        assertThrows(ServletException.class, () ->
                mockMvc.perform(get("/api/v1/notifications/by-id")
                        .session(stranger.session())
                        .param("notificationId", notif1.id().toString()))
        );
        assertThrows(ServletException.class, () ->
                mockMvc.perform(put("/api/v1/notifications/read")
                        .session(stranger.session())
                        .param("notificationId", notif1.id().toString()))
        );
        assertThrows(ServletException.class, () ->
                mockMvc.perform(put("/api/v1/notifications/read-all")
                        .session(stranger.session())
                        .param("identityId", owner.identity().id().toString()))
        );

        // 3. Пометка одного уведомления прочитанным (PUT /read)
        mockMvc.perform(put("/api/v1/notifications/read")
                        .session(owner.session())
                        .param("notificationId", notif1.id().toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.isRead").value(true));

        // Повторный вызов PUT /read -> 400 Bad Request
        mockMvc.perform(put("/api/v1/notifications/read")
                        .session(owner.session())
                        .param("notificationId", notif1.id().toString()))
                .andExpect(status().isBadRequest());

        // 4. Пометка всех оставшихся уведомлений прочитанными (PUT /read-all)
        mockMvc.perform(put("/api/v1/notifications/read-all")
                        .session(owner.session())
                        .param("identityId", owner.identity().id().toString()))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/v1/notifications/by-id")
                        .session(owner.session())
                        .param("notificationId", notif2.id().toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.isRead").value(true));

        // 5. Админский эндпоинт списка всех уведомлений
        mockMvc.perform(get("/api/v1/notifications").session(admin.session()))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/v1/notifications").session(owner.session()))
                .andExpect(status().isForbidden());
    }

    private NoteResponse createNote(TestUser owner, String title, LocalDateTime dueTime) throws Exception {
        NoteRequest req = new NoteRequest(null, title, "Описание", dueTime, owner.identity().id());
        MvcResult res = mockMvc.perform(post("/api/v1/notes/create")
                        .session(owner.session())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andReturn();
        assertEquals(200, res.getResponse().getStatus(), "Create note failed: " + res.getResponse().getContentAsString());
        NoteResponse note = objectMapper.readValue(res.getResponse().getContentAsString(), NoteResponse.class);
        trackedNoteIds.add(note.id());
        return note;
    }
}
