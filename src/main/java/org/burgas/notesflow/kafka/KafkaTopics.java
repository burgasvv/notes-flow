package org.burgas.notesflow.kafka;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaTopics {

    @Bean
    public NewTopic identityTopic() {
        return TopicBuilder.name("identity-topic").partitions(1).replicas(1).build();
    }

    @Bean
    public NewTopic noteTopic() {
        return TopicBuilder.name("note-topic").partitions(1).replicas(1).build();
    }

    @Bean
    public NewTopic notificationTopic() {
        return TopicBuilder.name("notification-topic").partitions(1).replicas(1).build();
    }
}
