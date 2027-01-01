package org.burgas.notesflow.kafka;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.burgas.notesflow.dto.identity.IdentityResponse;
import org.burgas.notesflow.dto.note.NoteResponse;
import org.burgas.notesflow.dto.notification.NotificationResponse;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

@Slf4j
@Component
@RequiredArgsConstructor
public final class KafkaConsumerListener {

    private final ObjectMapper objectMapper;

    @KafkaListener(topics = "identity-topic", groupId = "notes-flow-consumer-group-id")
    public void consumeIdentity(
            @Payload String message,
            @Header(name = KafkaHeaders.RECEIVED_KEY, required = false) String key
    ) {
        IdentityResponse identity = objectMapper.readValue(message, IdentityResponse.class);
        log.info("Consumed from identity-topic [key={}]: {}", key, identity);
    }

    @KafkaListener(topics = "note-topic", groupId = "notes-flow-consumer-group-id")
    public void consumeNote(
            @Payload String message,
            @Header(name = KafkaHeaders.RECEIVED_KEY, required = false) String key
    ) {
        NoteResponse note = objectMapper.readValue(message, NoteResponse.class);
        log.info("Consumed from note-topic [key={}]: {}", key, note);
    }

    @KafkaListener(topics = "notification-topic", groupId = "notes-flow-consumer-group-id")
    public void consumeNotification(
            @Payload String message,
            @Header(name = KafkaHeaders.RECEIVED_KEY, required = false) String key
    ) {
        NotificationResponse notification = objectMapper.readValue(message, NotificationResponse.class);
        log.info("Consumed from notification-topic [key={}]: {}", key, notification);
    }
}
