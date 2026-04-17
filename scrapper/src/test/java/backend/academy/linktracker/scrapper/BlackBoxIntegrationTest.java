package backend.academy.linktracker.scrapper;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import backend.academy.linktracker.scrapper.openapi.controller.model.AddLinkRequest;
import backend.academy.linktracker.scrapper.openapi.controller.model.RemoveLinkRequest;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.net.URI;
import java.util.ArrayList;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.postgresql.PostgreSQLContainer;

@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
@ActiveProfiles("test")
@Import(TestcontainersConfiguration.class)
public class BlackBoxIntegrationTest {
    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private PostgreSQLContainer postgreSQLContainer;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void AddingAndGettingLink() {
        try {
            mockMvc.perform(post("/tg-chat/1")).andExpect(status().isOk());

            AddLinkRequest addLinkRequest =
                    new AddLinkRequest(new URI("https://github.com/mkhalez/testbot"), new ArrayList<>());

            mockMvc.perform(post("/links")
                            .header("Tg-Chat-Id", 1)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(addLinkRequest)))
                    .andExpect(status().isOk());

            mockMvc.perform(get("/links").header("Tg-Chat-Id", 1))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.size").value(1))
                    .andExpect(jsonPath("$.links[0].url").value("https://github.com/mkhalez/testbot"));

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    void DeleteLink() {
        try {
            RemoveLinkRequest removeLinkRequest = new RemoveLinkRequest(new URI("https://github.com/mkhalez/testbot"));
            AddLinkRequest addLinkRequest =
                    new AddLinkRequest(new URI("https://github.com/mkhalez/testbot"), new ArrayList<>());

            mockMvc.perform(post("/tg-chat/1")).andExpect(status().isOk());
            mockMvc.perform(post("/links")
                            .header("Tg-Chat-Id", 1)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(addLinkRequest)))
                    .andExpect(status().isOk());
            mockMvc.perform(delete("/links")
                            .header("Tg-Chat-Id", 1)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(removeLinkRequest)))
                    .andExpect(status().isOk());
            mockMvc.perform(get("/links").header("Tg-Chat-Id", 1))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.size").value(0))
                    .andExpect(jsonPath("$.links").isArray())
                    .andExpect(jsonPath("$.links").isEmpty());

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    void removingLinkFromNotExistingChat() {
        try {
            RemoveLinkRequest removeLinkRequest = new RemoveLinkRequest(new URI("https://github.com/mkhalez/testbot"));
            AddLinkRequest addLinkRequest =
                    new AddLinkRequest(new URI("https://github.com/mkhalez/testbot"), new ArrayList<>());

            mockMvc.perform(post("/tg-chat/1")).andExpect(status().isOk());
            mockMvc.perform(post("/links")
                            .header("Tg-Chat-Id", 1)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(addLinkRequest)))
                    .andExpect(status().isOk());
            mockMvc.perform(delete("/links")
                            .header("Tg-Chat-Id", 9999)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(removeLinkRequest)))
                    .andExpect(status().is4xxClientError());
            mockMvc.perform(get("/links").header("Tg-Chat-Id", 1))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.size").value(1))
                    .andExpect(jsonPath("$.links[0].url").value("https://github.com/mkhalez/testbot"));

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    void addingLinkToNotExistingChat() {
        try {
            AddLinkRequest addLinkRequest =
                    new AddLinkRequest(new URI("https://github.com/mkhalez/testbot"), new ArrayList<>());

            mockMvc.perform(post("/tg-chat/1")).andExpect(status().isOk());
            mockMvc.perform(post("/links")
                            .header("Tg-Chat-Id", 3437237)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(addLinkRequest)))
                    .andExpect(status().is4xxClientError());
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    void workingWithNotExistingChat() {
        try {
            AddLinkRequest addLinkRequest =
                    new AddLinkRequest(new URI("https://github.com/mkhalez/testbot"), new ArrayList<>());

            mockMvc.perform(post("/tg-chat/1")).andExpect(status().isOk());
            mockMvc.perform(delete("/tg-chat/1")).andExpect(status().isOk());
            mockMvc.perform(post("/links")
                            .header("Tg-Chat-Id", 1)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(addLinkRequest)))
                    .andExpect(status().is4xxClientError());
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    void removeNotExistingChat() {
        try {
            mockMvc.perform(delete("/tg-chat/1")).andExpect(status().is4xxClientError());
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
