package backend.academy.linktracker.bot;

import backend.academy.linktracker.bot.client.dto.AddLinkRequest;
import backend.academy.linktracker.bot.controller.UpdateController;
import backend.academy.linktracker.bot.controller.dto.LinkUpdate;
import backend.academy.linktracker.bot.properties.ControllerUpdateProperties;
import backend.academy.linktracker.bot.service.telegram.TelegramSenderTool;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.pengrad.telegrambot.TelegramBot;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.jackson.autoconfigure.JacksonAutoConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import java.util.ArrayList;
import java.util.List;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ActiveProfiles("test")
@AutoConfigureMockMvc
@WebMvcTest(UpdateController.class)
public class BlackBoxIntegrationTest {
    @Autowired
    private MockMvc mockMvc;
    private final ObjectMapper objectMapper = new ObjectMapper();
    @MockitoBean
    private TelegramSenderTool telegramSenderTool;
    @MockitoBean
    private TelegramBot bot;
    @MockitoBean
    private ControllerUpdateProperties properties;

    @Test
    void PostResponseOnUpdate() {
        LinkUpdate linkUpdate = new LinkUpdate(1, "https://github.com/mkhalez/testbot", "new update", List.of(1L, 2L));

        try {
            mockMvc.perform(post("/updates")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(linkUpdate)))
                .andExpect(status().isOk());
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    void PostBadResponseOnUpdate() {
        AddLinkRequest addLinkRequest = new AddLinkRequest("https://github.com/mkhalez/testbot", new ArrayList<>());
        try {
            mockMvc.perform(post("/updates")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(addLinkRequest)))
                .andExpect(status().is4xxClientError());
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
