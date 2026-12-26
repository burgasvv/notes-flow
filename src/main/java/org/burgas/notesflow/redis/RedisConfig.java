package org.burgas.notesflow.redis;

import org.burgas.notesflow.dto.identity.IdentityResponse;
import org.burgas.notesflow.dto.note.NoteResponse;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.JacksonJsonRedisSerializer;
import org.springframework.data.redis.serializer.StringRedisSerializer;

@Configuration
public class RedisConfig {

    @Bean
    public RedisTemplate<String, IdentityResponse> identityRedisTemplate(RedisConnectionFactory factory) {
        RedisTemplate<String, IdentityResponse> template = new RedisTemplate<>();
        template.setConnectionFactory(factory);
        template.setKeySerializer(new StringRedisSerializer());
        template.setValueSerializer(new JacksonJsonRedisSerializer<>(IdentityResponse.class));
        return template;
    }

    @Bean
    public RedisTemplate<String, NoteResponse> noteRedisTemplate(RedisConnectionFactory factory) {
        RedisTemplate<String, NoteResponse> template = new RedisTemplate<>();
        template.setConnectionFactory(factory);
        template.setKeySerializer(new StringRedisSerializer());
        template.setValueSerializer(new JacksonJsonRedisSerializer<>(NoteResponse.class));
        return template;
    }
}
