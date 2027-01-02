package org.burgas.notesflow.integration;

import jakarta.servlet.ServletException;
import org.burgas.notesflow.dao.identity.Authority;
import org.burgas.notesflow.dto.note.NoteRequest;
import org.burgas.notesflow.dto.note.NoteResponse;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MvcResult;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class NoteRouterIntegrationTest extends IntegrationTestBase {

    @Test
    void noteCrudAndOwnershipFilterChecks() throws Exception {
        TestUser owner = registerAndLogin(Authority.USER);
        TestUser stranger = registerAndLogin(Authority.USER);
        TestUser admin = registerAndLogin(Authority.ADMIN);

        LocalDateTime dueTime = LocalDateTime.now().plusDays(1);

        // 1. Создание заметки владельцем
        NoteRequest createReq = new NoteRequest(null, "Рабочая заметка", "Описание", dueTime, owner.identity().id());
        MvcResult createRes = mockMvc.perform(post("/api/v1/notes/create")
                        .session(owner.session())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createReq)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Рабочая заметка"))
                .andReturn();

        NoteResponse note = objectMapper.readValue(createRes.getResponse().getContentAsString(), NoteResponse.class);
        trackedNoteIds.add(note.id());

        // 2. Попытка создать заметку от имени другого пользователя блокируется NoteFilter
        ServletException createEx = assertThrows(ServletException.class, () ->
                mockMvc.perform(post("/api/v1/notes/create")
                        .session(stranger.session())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createReq)))
        );
        assertInstanceOf(SecurityException.class, createEx.getCause());

        // 3. Чужой пользователь не может читать, обновлять или удалять чужую заметку
        assertThrows(ServletException.class, () ->
                mockMvc.perform(get("/api/v1/notes/by-id")
                        .session(stranger.session())
                        .param("noteId", note.id().toString()))
        );

        NoteRequest updateReq = new NoteRequest(note.id(), "Новый заголовок", "Новое описание", dueTime, owner.identity().id());
        assertThrows(ServletException.class, () ->
                mockMvc.perform(put("/api/v1/notes/update")
                        .session(stranger.session())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateReq)))
        );

        assertThrows(ServletException.class, () ->
                mockMvc.perform(delete("/api/v1/notes/delete")
                        .session(stranger.session())
                        .param("noteId", note.id().toString()))
        );

        // 4. Обновление заметки владельцем -> 200 OK
        mockMvc.perform(put("/api/v1/notes/update")
                        .session(owner.session())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateReq)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Новый заголовок"));

        // 5. Админ видит все заметки -> 200 OK
        mockMvc.perform(get("/api/v1/notes").session(admin.session()))
                .andExpect(status().isOk());

        // 6. Удаление заметки владельцем -> 204 No Content
        mockMvc.perform(delete("/api/v1/notes/delete")
                        .session(owner.session())
                        .param("noteId", note.id().toString()))
                .andExpect(status().isNoContent());
        trackedNoteIds.remove(note.id());
    }
}
