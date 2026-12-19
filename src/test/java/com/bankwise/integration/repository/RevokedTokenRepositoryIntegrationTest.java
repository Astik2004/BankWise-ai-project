package com.bankwise.integration.repository;

import com.bankwise.entity.RevokedToken;
import com.bankwise.repository.RevokedTokenRepository;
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

import static org.junit.jupiter.api.Assertions.*;

@Testcontainers(disabledWithoutDocker = true)
class RevokedTokenRepositoryIntegrationTest {

    @Container
    static MongoDBContainer mongo = new MongoDBContainer(DockerImageName.parse("mongo:7.0"));

    private static MongoClient mongoClient;
    private static RevokedTokenRepository revokedTokenRepository;

    @BeforeAll
    static void init() {
        mongoClient = MongoClients.create(mongo.getConnectionString());
        MongoTemplate mongoTemplate = new MongoTemplate(mongoClient, "bankwise_test");
        revokedTokenRepository = new MongoRepositoryFactory(mongoTemplate)
                .getRepository(RevokedTokenRepository.class);
    }

    @AfterAll
    static void tearDown() {
        if (mongoClient != null) {
            mongoClient.close();
        }
    }

    @BeforeEach
    void cleanDb() {
        revokedTokenRepository.deleteAll();
    }

    @Test
    void persistsAndChecksRevokedTokenByTokenId() {
        RevokedToken token = new RevokedToken();
        token.setTokenId("jti-integration-1");
        token.setRevokedAt(Instant.now());
        token.setExpiresAt(Instant.now().plusSeconds(3600));
        revokedTokenRepository.save(token);

        assertTrue(revokedTokenRepository.existsByTokenId("jti-integration-1"));
        assertFalse(revokedTokenRepository.existsByTokenId("jti-unknown"));
    }
}
