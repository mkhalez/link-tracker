package backend.academy.linktracker.bot;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import backend.academy.linktracker.bot.controller.UpdateController;
import backend.academy.linktracker.bot.openapi.client.model.AddLinkRequest;
import backend.academy.linktracker.bot.openapi.controller.model.LinkUpdate;
import backend.academy.linktracker.bot.service.telegram.SenderMessage;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.pengrad.telegrambot.TelegramBot;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@ActiveProfiles("test")
@AutoConfigureMockMvc
@WebMvcTest(UpdateController.class)
public class BlackBoxIntegrationTest {
    @Autowired
    private MockMvc mockMvc;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @MockitoBean
    private TelegramBot bot;

    @MockitoBean
    private SenderMessage senderMessage;

    @Test
    void PostResponseOnUpdate() throws URISyntaxException {
        LinkUpdate linkUpdate = new LinkUpdate()
                .id(1L)
                .url(new URI("https://github.com/mkhalez/testbot"))
                .description("new update")
                .tgChatIds(List.of(1L, 2L));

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
    void PostBadResponseOnUpdate() throws URISyntaxException {
        AddLinkRequest addLinkRequest = new AddLinkRequest()
                .link(new URI("https://github.com/mkhalez/testbot"))
                .tags(new ArrayList<>());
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
