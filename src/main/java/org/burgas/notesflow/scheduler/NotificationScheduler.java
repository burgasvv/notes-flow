package org.burgas.notesflow.scheduler;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.burgas.notesflow.dao.note.Note;
import org.burgas.notesflow.dto.notification.NotificationRequest;
import org.burgas.notesflow.dto.notification.NotificationResponse;
import org.burgas.notesflow.repository.NoteRepository;
import org.burgas.notesflow.service.NotificationService;
import org.burgas.notesflow.websocket.NotificationWebSocketHandler;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
public class NotificationScheduler {

    private final NoteRepository noteRepository;
    private final NotificationService notificationService;
    private final NotificationWebSocketHandler webSocketHandler;
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    @Scheduled(fixedDelay = 1000)
    public void processDueNotes() {
        List<Note> dueNotes = noteRepository.findAllByTimeLessThanEqualAndNotificationIsNull(LocalDateTime.now());

        for (Note note : dueNotes) {
            try {
                NotificationRequest request = new NotificationRequest(
                        null,
                        note.getId(),
                        "Напоминание по заметке: " + note.getTitle(),
                        false
                );
                NotificationResponse response = notificationService.create(request);
                if (note.getIdentity() != null) {
                    kafkaTemplate.send("notification-topic", "create-notification", objectMapper.writeValueAsString(response));
                    UUID identityId = note.getIdentity().getId();
                    webSocketHandler.sendNotificationToUser(identityId, response);
                }
            } catch (Exception e) {
                log.error("Error processing notification for noteId={}", note.getId(), e);
            }
        }
    }
}
