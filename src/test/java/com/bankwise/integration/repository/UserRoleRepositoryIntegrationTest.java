package com.bankwise.integration.repository;

import com.bankwise.entity.AccountStatus;
import com.bankwise.entity.Role;
import com.bankwise.entity.User;
import com.bankwise.repository.RoleRepository;
import com.bankwise.repository.UserRepository;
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

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

@Testcontainers(disabledWithoutDocker = true)
class UserRoleRepositoryIntegrationTest {

    @Container
    static MongoDBContainer mongo = new MongoDBContainer(DockerImageName.parse("mongo:7.0"));

    private static MongoClient mongoClient;
    private static MongoTemplate mongoTemplate;
    private static UserRepository userRepository;
    private static RoleRepository roleRepository;

    @BeforeAll
    static void init() {
        mongoClient = MongoClients.create(mongo.getConnectionString());
        mongoTemplate = new MongoTemplate(mongoClient, "bankwise_test");
        MongoRepositoryFactory factory = new MongoRepositoryFactory(mongoTemplate);
        userRepository = factory.getRepository(UserRepository.class);
        roleRepository = factory.getRepository(RoleRepository.class);
    }

    @AfterAll
    static void tearDown() {
        if (mongoClient != null) {
            mongoClient.close();
        }
    }

    @BeforeEach
    void cleanDb() {
        userRepository.deleteAll();
        roleRepository.deleteAll();
    }

    @Test
    void persistsManyToManyUserAndRoleReferences() {
        Role userRole = roleRepository.save(new Role(Role.USER, "Standard user"));
        Role adminRole = roleRepository.save(new Role(Role.ADMIN, "Administrator"));

        User admin = new User();
        admin.setEmail("admin@bankwise.com");
        admin.setAccountStatus(AccountStatus.ACTIVE);
        admin.setEmailVerified(true);
        admin.setRoles(Set.of(userRole, adminRole));
        userRepository.save(admin);

        User customer = new User();
        customer.setEmail("customer@bankwise.com");
        customer.setAccountStatus(AccountStatus.ACTIVE);
        customer.setEmailVerified(true);
        customer.setRoles(Set.of(userRole));
        userRepository.save(customer);

        User loadedAdmin = userRepository.findByEmail("admin@bankwise.com").orElseThrow();
        User loadedCustomer = userRepository.findByEmail("customer@bankwise.com").orElseThrow();

        assertEquals(2, loadedAdmin.getRoles().size());
        assertEquals(1, loadedCustomer.getRoles().size());
        assertTrue(loadedAdmin.getRoles().contains(new Role(Role.ADMIN)));
        assertTrue(loadedAdmin.getRoles().contains(new Role(Role.USER)));
        assertTrue(loadedCustomer.getRoles().contains(new Role(Role.USER)));
        assertTrue(roleRepository.existsByName(Role.ADMIN));
        assertTrue(userRepository.existsByEmail("admin@bankwise.com"));
    }
}
