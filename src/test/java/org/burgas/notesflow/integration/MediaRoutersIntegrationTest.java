package org.burgas.notesflow.integration;

import jakarta.servlet.ServletException;
import org.burgas.notesflow.dao.identity.Authority;
import org.burgas.notesflow.dto.identity.IdentityResponse;
import org.burgas.notesflow.dto.note.NoteRequest;
import org.burgas.notesflow.dto.note.NoteResponse;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockPart;
import org.springframework.test.web.servlet.MvcResult;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class MediaRoutersIntegrationTest extends IntegrationTestBase {

    @Test
    void imageAndFileUploadRetrievalAndOwnershipChecks() throws Exception {
        TestUser owner = registerAndLogin(Authority.USER);
        TestUser stranger = registerAndLogin(Authority.USER);

        byte[] pngBytes = new byte[]{(byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A};
        byte[] fileBytes = "Тестовое содержимое вложения".getBytes(StandardCharsets.UTF_8);

        // 1. Загрузка аватара профиля через MockPart (чтобы заполнялся request.getParts())
        MockPart avatarPart = new MockPart("image", "avatar.png", pngBytes);
        avatarPart.getHeaders().add(HttpHeaders.CONTENT_TYPE, MediaType.IMAGE_PNG_VALUE);

        MvcResult uploadAvatarRes = mockMvc.perform(multipart("/api/v1/identities/upload-image")
                        .part(avatarPart)
                        .session(owner.session())
                        .param("identityId", owner.identity().id().toString()))
                .andReturn();
        assertEquals(200, uploadAvatarRes.getResponse().getStatus(),
                "Upload avatar failed: " + uploadAvatarRes.getResponse().getContentAsString());

        MvcResult ownerRes = mockMvc.perform(get("/api/v1/identities/by-id")
                        .session(owner.session())
                        .param("identityId", owner.identity().id().toString()))
                .andExpect(status().isOk())
                .andReturn();
        IdentityResponse updatedOwner = objectMapper.readValue(
                ownerRes.getResponse().getContentAsString(),
                IdentityResponse.class
        );
        assertNotNull(updatedOwner.image());
        UUID avatarId = updatedOwner.image().id();
        trackedImageIds.add(avatarId);

        // 2. Получение аватара владельцем (200 OK) и запрет для чужого в ImageFilter
        mockMvc.perform(get("/api/v1/images/by-id")
                        .session(owner.session())
                        .param("imageId", avatarId.toString()))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.IMAGE_PNG))
                .andExpect(content().bytes(pngBytes));

        assertThrows(ServletException.class, () ->
                mockMvc.perform(get("/api/v1/images/by-id")
                        .session(stranger.session())
                        .param("imageId", avatarId.toString()))
        );

        // 3. Создаём заметку и загружаем к ней файл через MockPart
        NoteRequest noteReq = new NoteRequest(
                null, "Заметка с файлом", "Описание",
                LocalDateTime.now().plusHours(3), owner.identity().id()
        );
        MvcResult noteRes = mockMvc.perform(post("/api/v1/notes/create")
                        .session(owner.session())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(noteReq)))
                .andReturn();
        assertEquals(200, noteRes.getResponse().getStatus(),
                "Create note failed: " + noteRes.getResponse().getContentAsString());
        NoteResponse note = objectMapper.readValue(noteRes.getResponse().getContentAsString(), NoteResponse.class);
        trackedNoteIds.add(note.id());

        MockPart docPart = new MockPart("file", "report.txt", fileBytes);
        docPart.getHeaders().add(HttpHeaders.CONTENT_TYPE, MediaType.TEXT_PLAIN_VALUE);

        MvcResult uploadFileRes = mockMvc.perform(multipart("/api/v1/notes/upload-file")
                        .part(docPart)
                        .session(owner.session())
                        .param("noteId", note.id().toString()))
                .andReturn();
        assertEquals(200, uploadFileRes.getResponse().getStatus(),
                "Upload file failed: " + uploadFileRes.getResponse().getContentAsString());

        MvcResult updatedNoteRes = mockMvc.perform(get("/api/v1/notes/by-id")
                        .session(owner.session())
                        .param("noteId", note.id().toString()))
                .andExpect(status().isOk())
                .andReturn();
        NoteResponse updatedNote = objectMapper.readValue(
                updatedNoteRes.getResponse().getContentAsString(),
                NoteResponse.class
        );
        assertNotNull(updatedNote.files());
        UUID fileId = updatedNote.files().getFirst().id();
        trackedFileIds.add(fileId);

        // 4. Получение файла владельцем (200 OK) и запрет для чужого в FileFilter
        mockMvc.perform(get("/api/v1/files/by-id")
                        .session(owner.session())
                        .param("fileId", fileId.toString()))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.TEXT_PLAIN))
                .andExpect(content().bytes(fileBytes));

        assertThrows(ServletException.class, () ->
                mockMvc.perform(get("/api/v1/files/by-id")
                        .session(stranger.session())
                        .param("fileId", fileId.toString()))
        );

        // 5. Удаление аватара и файла
        mockMvc.perform(delete("/api/v1/identities/remove-image")
                        .session(owner.session())
                        .param("identityId", owner.identity().id().toString()))
                .andExpect(status().isOk());
        trackedImageIds.remove(avatarId);

        mockMvc.perform(delete("/api/v1/notes/remove-file")
                        .session(owner.session())
                        .param("noteId", note.id().toString())
                        .param("fileId", fileId.toString()))
                .andExpect(status().isOk());
        trackedFileIds.remove(fileId);

        MvcResult cleanedOwnerRes = mockMvc.perform(get("/api/v1/identities/by-id")
                        .session(owner.session())
                        .param("identityId", owner.identity().id().toString()))
                .andExpect(status().isOk())
                .andReturn();
        IdentityResponse cleanedOwner = objectMapper.readValue(
                cleanedOwnerRes.getResponse().getContentAsString(),
                IdentityResponse.class
        );
        assertNull(cleanedOwner.image());
    }
}
