package org.example.inventorytransferservice;

import org.example.inventorytransferservice.web.dto.CharacterResponse;
import org.example.inventorytransferservice.web.dto.CreateCharacterRequest;
import org.example.inventorytransferservice.web.dto.CreateItemRequest;
import org.example.inventorytransferservice.web.dto.ItemResponse;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

@Testcontainers
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
// Each test class starts its own Postgres container on a new port; without this Spring reuses
// the cached context from an earlier class, which still points at the previous (stopped) container.
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
public abstract class AbstractIntegrationTest {

    @Container
    static final PostgreSQLContainer<?> POSTGRES = new PostgreSQLContainer<>("postgres:16-alpine")
            .withDatabaseName("inventory_test")
            .withUsername("inventory")
            .withPassword("inventory");

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", POSTGRES::getJdbcUrl);
        registry.add("spring.datasource.username", POSTGRES::getUsername);
        registry.add("spring.datasource.password", POSTGRES::getPassword);
    }

    @Autowired
    protected TestRestTemplate restTemplate;

    protected String createCharacter(String name) {
        return restTemplate.postForEntity("/characters", new CreateCharacterRequest(name), CharacterResponse.class)
                .getBody().getId();
    }

    protected String addItem(String characterId, String name) {
        return restTemplate.postForEntity("/characters/" + characterId + "/items",
                        new CreateItemRequest(name), ItemResponse.class)
                .getBody().getId();
    }

    protected ItemResponse[] inventoryOf(String characterId) {
        return restTemplate.getForEntity("/characters/" + characterId + "/inventory", ItemResponse[].class).getBody();
    }
}