package com.bankwise.integration.repository;

import com.bankwise.entity.Conversation;
import com.bankwise.entity.ConversationStatus;
import com.bankwise.repository.ConversationRepository;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.repository.support.MongoRepositoryFactory;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.mongodb.MongoDBContainer;
import org.testcontainers.utility.DockerImageName;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@Testcontainers(disabledWithoutDocker = true)
class ConversationRepositoryIntegrationTest {

    @Container
    static MongoDBContainer mongo = new MongoDBContainer(DockerImageName.parse("mongo:7.0"));

    private static MongoClient mongoClient;
    private static ConversationRepository conversationRepository;

    @BeforeAll
    static void init() {
        mongoClient = MongoClients.create(mongo.getConnectionString());
        MongoTemplate mongoTemplate = new MongoTemplate(mongoClient, "bankwise_test");
        conversationRepository = new MongoRepositoryFactory(mongoTemplate)
                .getRepository(ConversationRepository.class);
    }

    @AfterAll
    static void tearDown() {
        if (mongoClient != null) {
            mongoClient.close();
        }
    }

    @BeforeEach
    void cleanDb() {
        conversationRepository.deleteAll();
    }

    @Test
    void filtersActiveConversationsAndValidatesOwnership() {
        UUID userId = UUID.randomUUID();
        UUID otherUser = UUID.randomUUID();

        Conversation older = Conversation.builder()
                .userId(userId).title("Older").status(ConversationStatus.ACTIVE)
                .lastMessageAt(Instant.now().minusSeconds(60)).build();
        Conversation newer = Conversation.builder()
                .userId(userId).title("Newer").status(ConversationStatus.ACTIVE)
                .lastMessageAt(Instant.now()).build();
        Conversation archived = Conversation.builder()
                .userId(userId).title("Archived").status(ConversationStatus.ARCHIVED)
                .lastMessageAt(Instant.now()).build();

        conversationRepository.saveAll(List.of(older, newer, archived));

        List<Conversation> active = conversationRepository
                .findAllByUserIdAndStatusOrderByLastMessageAtDesc(userId, ConversationStatus.ACTIVE);

        assertEquals(2, active.size());
        assertEquals("Newer", active.get(0).getTitle());
        assertEquals("Older", active.get(1).getTitle());
        assertTrue(conversationRepository.findByIdAndUserId(newer.getId(), userId).isPresent());
        assertTrue(conversationRepository.findByIdAndUserId(newer.getId(), otherUser).isEmpty());
    }
}
