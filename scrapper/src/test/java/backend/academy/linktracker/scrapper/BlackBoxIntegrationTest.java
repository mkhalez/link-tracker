package backend.academy.linktracker.scrapper;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertThrows;
import backend.academy.linktracker.grpc.scrapper.AddLinkRequest;
import backend.academy.linktracker.grpc.scrapper.ApiErrorResponse;
import backend.academy.linktracker.grpc.scrapper.ChatIdRequest;
import backend.academy.linktracker.grpc.scrapper.ChatServiceGrpc;
import backend.academy.linktracker.grpc.scrapper.LinkServiceGrpc;
import static org.assertj.core.api.Assertions.assertThat;
import java.util.ArrayList;
import backend.academy.linktracker.grpc.scrapper.RemoveLinkRequest;
import io.grpc.StatusRuntimeException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.PropertySource;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.wiremock.spring.EnableWireMock;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.DEFINED_PORT)
@ActiveProfiles("test")
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
@Import({TestcontainersConfiguration.class, TestConfig.class})
@EnableWireMock
@PropertySource("classpath:application-test.yaml")
public class BlackBoxIntegrationTest {
    @Autowired
    private ChatServiceGrpc.ChatServiceBlockingStub chatServiceBlockingStub;
    @Autowired
    private LinkServiceGrpc.LinkServiceBlockingStub linkServiceBlockingStub;

    @Test
    void AddingAndGettingLink() {
        long chatId = 1;
        String link = "https://github.com/mkhalez/testbot";
        ChatIdRequest chatIdRequest = ChatIdRequest.newBuilder()
            .setChatId(chatId)
            .build();
        AddLinkRequest addLinkRequest = AddLinkRequest.newBuilder()
            .setChatId(chatId)
            .setLink(link)
            .addAllTags(new ArrayList<>())
            .build();

        chatServiceBlockingStub.registerChat(chatIdRequest);
        var linkResponse = linkServiceBlockingStub.registerLink(addLinkRequest);

        assertThat(linkResponse.getUrl()).isEqualTo(link);
        assertThat(linkResponse.getTagsList().size()).isEqualTo(0);
    }

    @Test
    void DeleteLink() {
        long chatId = 1;
        String link1 = "https://github.com/mkhalez/testbot";
        String link2 = "https://github.com/mkhalez/second";
        ChatIdRequest chatIdRequest = ChatIdRequest.newBuilder()
            .setChatId(chatId)
            .build();

        AddLinkRequest addLinkRequest1 = AddLinkRequest.newBuilder()
            .setChatId(chatId)
            .setLink(link1)
            .addAllTags(new ArrayList<>())
            .build();

        AddLinkRequest addLinkRequest2 = AddLinkRequest.newBuilder()
            .setChatId(chatId)
            .setLink(link2)
            .addAllTags(new ArrayList<>())
            .build();

        RemoveLinkRequest removeLinkRequest = RemoveLinkRequest.newBuilder()
            .setLink(link1)
            .setChatId(chatId)
            .build();

        chatServiceBlockingStub.registerChat(chatIdRequest);
        linkServiceBlockingStub.registerLink(addLinkRequest1);
        linkServiceBlockingStub.registerLink(addLinkRequest2);
        linkServiceBlockingStub.removeLink(removeLinkRequest);

        var listLinkResponse = linkServiceBlockingStub.getLinks(chatIdRequest);

        assertThat(listLinkResponse.getLinksCount()).isEqualTo(1);
        assertThat(listLinkResponse.getLinksList().get(0).getUrl()).isEqualTo(link2);
    }

    @Test
    void removingLinkFromNotExistingChat() {
        long chatId = 1;
        String link1 = "https://github.com/mkhalez/testbot";
        RemoveLinkRequest removeLinkRequest = RemoveLinkRequest.newBuilder()
            .setLink(link1)
            .setChatId(chatId)
            .build();

        assertThatThrownBy(()  -> linkServiceBlockingStub.removeLink(removeLinkRequest))
            .isInstanceOf(StatusRuntimeException.class);
    }

    @Test
    void addingLinkToNotExistingChat() {
        long chatId = 1;
        String link1 = "https://github.com/mkhalez/testbot";
        RemoveLinkRequest removeLinkRequest = RemoveLinkRequest.newBuilder()
            .setLink(link1)
            .setChatId(chatId)
            .build();

        assertThatThrownBy(()  -> linkServiceBlockingStub.removeLink(removeLinkRequest))
            .isInstanceOf(StatusRuntimeException.class);
    }

    @Test
    void workingWithNotExistingChat() {
        long chatId = 1;
        String link1 = "https://github.com/mkhalez/testbot";
        String link2 = "https://github.com/mkhalez/second";
        ChatIdRequest chatIdRequest = ChatIdRequest.newBuilder()
            .setChatId(chatId)
            .build();

        AddLinkRequest addLinkRequest1 = AddLinkRequest.newBuilder()
            .setChatId(chatId)
            .setLink(link1)
            .addAllTags(new ArrayList<>())
            .build();

        AddLinkRequest addLinkRequest2 = AddLinkRequest.newBuilder()
            .setChatId(chatId)
            .setLink(link2)
            .addAllTags(new ArrayList<>())
            .build();

        RemoveLinkRequest removeLinkRequest = RemoveLinkRequest.newBuilder()
            .setLink(link1)
            .setChatId(chatId)
            .build();

        chatServiceBlockingStub.registerChat(chatIdRequest);
        linkServiceBlockingStub.registerLink(addLinkRequest1);
        linkServiceBlockingStub.registerLink(addLinkRequest2);
        chatServiceBlockingStub.removeChat(chatIdRequest);

        assertThatThrownBy(()  -> linkServiceBlockingStub.removeLink(removeLinkRequest))
            .isInstanceOf(StatusRuntimeException.class);
    }

    @Test
    void removeNotExistingChat() {
        long chatId = 1;
        ChatIdRequest chatIdRequest = ChatIdRequest.newBuilder()
            .setChatId(chatId)
            .build();

        assertThatThrownBy(()  -> chatServiceBlockingStub.removeChat(chatIdRequest))
            .isInstanceOf(StatusRuntimeException.class);
    }
}
