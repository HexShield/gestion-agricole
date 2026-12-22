package com.agri.culture.event;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.core.KafkaAdmin;

/** Sujets Kafka utilises, crees au demarrage s'ils n'existent pas (3 partitions = 3 instances en parallele). */
@Configuration
public class SujetsKafka {

    @Bean
    public KafkaAdmin.NewTopics sujets() {
        return new KafkaAdmin.NewTopics(
                sujet("cultures"),
                sujet("parcelles"),
                sujet("recoltes"),
                sujet("annulations"));
    }

    private static NewTopic sujet(String nom) {
        return TopicBuilder.name(nom).partitions(3).replicas(1).build();
    }
}
