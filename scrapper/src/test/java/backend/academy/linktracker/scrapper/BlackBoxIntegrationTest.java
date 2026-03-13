package backend.academy.linktracker.scrapper;

import backend.academy.linktracker.scrapper.controllers.LinksScrapperController;
import backend.academy.linktracker.scrapper.controllers.TgChatScrapperController;
import backend.academy.linktracker.scrapper.controllers.dto.AddLinkRequest;
import backend.academy.linktracker.scrapper.controllers.dto.RemoveLinkRequest;
import backend.academy.linktracker.scrapper.domain.models.LinkDomain;
import backend.academy.linktracker.scrapper.properties.ScrapperProperties;
import backend.academy.linktracker.scrapper.services.IChatService;
import backend.academy.linktracker.scrapper.services.ILinkService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
public class BlackBoxIntegrationTest {
    @Autowired
    private MockMvc mockMvc;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void AddingAndGettingLink() {
        try {
            mockMvc.perform(post("/tg-chat/1"))
                .andExpect(status().isOk());

            AddLinkRequest addLinkRequest = new AddLinkRequest("https://github.com/mkhalez/testbot", new ArrayList<>());

            mockMvc.perform(post("/links")
                    .header("Tg-Chat-Id", 1)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(addLinkRequest)))
                .andExpect(status().isOk());

            mockMvc.perform(get("/links")
                    .header("Tg-Chat-Id", 1))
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
            RemoveLinkRequest removeLinkRequest = new RemoveLinkRequest("https://github.com/mkhalez/testbot");
            AddLinkRequest addLinkRequest = new AddLinkRequest("https://github.com/mkhalez/testbot", new ArrayList<>());

            mockMvc.perform(post("/tg-chat/1"))
                .andExpect(status().isOk());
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
            mockMvc.perform(get("/links")
                    .header("Tg-Chat-Id", 1))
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
            RemoveLinkRequest removeLinkRequest = new RemoveLinkRequest("https://github.com/mkhalez/testbot");
            AddLinkRequest addLinkRequest = new AddLinkRequest("https://github.com/mkhalez/testbot", new ArrayList<>());

            mockMvc.perform(post("/tg-chat/1"))
                .andExpect(status().isOk());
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
            mockMvc.perform(get("/links")
                    .header("Tg-Chat-Id", 1))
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
            AddLinkRequest addLinkRequest = new AddLinkRequest("https://github.com/mkhalez/testbot", new ArrayList<>());

            mockMvc.perform(post("/tg-chat/1"))
                .andExpect(status().isOk());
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
            AddLinkRequest addLinkRequest = new AddLinkRequest("https://github.com/mkhalez/testbot", new ArrayList<>());

            mockMvc.perform(post("/tg-chat/1"))
                .andExpect(status().isOk());
            mockMvc.perform(delete("/tg-chat/1"))
                .andExpect(status().isOk());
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
            mockMvc.perform(delete("/tg-chat/1"))
                .andExpect(status().is4xxClientError());
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }


}
