package backend.academy.linktracker.scrapper;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import backend.academy.linktracker.scrapper.domain.exceptions.ScrapperControllerException;
import backend.academy.linktracker.scrapper.domain.models.LinkDomain;
import backend.academy.linktracker.scrapper.domain.repositories.ChatRepository;
import backend.academy.linktracker.scrapper.domain.repositories.LinkRepository;
import backend.academy.linktracker.scrapper.domain.repositories.SubscriptionRepository;
import backend.academy.linktracker.scrapper.domain.repositories.TagRepository;
import backend.academy.linktracker.scrapper.services.ChatService;
import backend.academy.linktracker.scrapper.services.LinkService;
import backend.academy.linktracker.scrapper.services.TagService;
import java.net.URI;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.postgresql.PostgreSQLContainer;

@Import(TestcontainersConfiguration.class)
@ActiveProfiles("test")
public abstract class DataBaseIntegrationAbstractTest {
    @Autowired
    protected JdbcTemplate jdbcTemplate;

    @Autowired
    protected LinkService linkService;

    @Autowired
    protected LinkRepository linkRepository;

    @Autowired
    protected ChatRepository chatRepository;

    @Autowired
    protected SubscriptionRepository subscriptionRepository;

    @Autowired
    protected TagRepository tagRepository;

    @Autowired
    protected ChatService chatService;

    @Autowired
    protected TagService tagService;

    @Autowired
    protected PostgreSQLContainer postgreSQLContainer;

    @DynamicPropertySource
    static void configurationMigration(DynamicPropertyRegistry registry) {}

    abstract void checkInstanceOfRepository();

    @Test
    void registerChat() {
        long chatId = 1;
        String CHECK_EXIST_CHAT = """
                            SELECT chat_id
                            FROM chats
                            """;

        chatService.registerChat(chatId);
        List<Long> registeredChats = jdbcTemplate.query(CHECK_EXIST_CHAT, (rw, num) -> rw.getLong("chat_id"));

        assertThat(registeredChats.size()).isEqualTo(1);
        assertThat(registeredChats.get(0)).isEqualTo(1);

        chatService.removeChat(chatId);
    }

    @Test
    void registerDuplicateChat() {
        long chatId = 1;

        chatService.registerChat(chatId);

        assertThatThrownBy(() -> chatService.registerChat(chatId))
                .isInstanceOf(ScrapperControllerException.class)
                .hasMessageContaining("чат с id: " + chatId + " уже зарегистрирован");

        chatService.removeChat(chatId);
    }

    @Test
    void addLink() {
        long chatId = 1;
        String link = "https://github.com/mkhalez/first_link";
        URI uri = URI.create(link);
        List<String> tags = List.of("test", "bot");

        chatService.registerChat(chatId);
        linkService.registerLink(chatId, uri, tags);
        List<LinkDomain> links = linkRepository.getLinks(0, 3).linksToPrecess();

        assertThat(links.size()).isEqualTo(1);
        assertThat(links.get(0).getLink().toString()).isEqualTo(link);

        chatService.removeChat(chatId);
    }

    @Test
    void removeLink() {
        long chatId = 1;
        String link1 = "https://github.com/mkhalez/first_link";
        String link2 = "https://github.com/mkhalez/second_link";
        URI uri1 = URI.create(link1);
        URI uri2 = URI.create(link2);
        List<String> tags = List.of("test", "bot");

        chatService.registerChat(chatId);
        linkService.registerLink(chatId, uri1, tags);
        linkService.registerLink(chatId, uri2, tags);
        linkService.removeLink(chatId, uri1);

        List<LinkDomain> links = linkRepository.getLinks(0, 3).linksToPrecess();

        assertThat(links.size()).isEqualTo(1);
        assertThat(links.get(0).getLink().toString()).isEqualTo(link2);

        chatService.removeChat(chatId);
    }

    @Test
    void addDuplicateLink() {
        long chatId = 1;
        String link = "https://github.com/mkhalez/first_link";
        URI uri = URI.create(link);
        List<String> tags = List.of("test", "bot");

        chatService.registerChat(chatId);
        linkService.registerLink(chatId, uri, tags);

        assertThatThrownBy(() -> linkService.registerLink(chatId, uri, tags))
                .isInstanceOf(ScrapperControllerException.class)
                .hasMessageContaining("ссылка: " + link + "в чате: " + chatId + " уже отслеживается");

        chatService.removeChat(chatId);
    }

    @Test
    void getListOfLinksOfChat() {
        long chatId = 1;
        long chatId2 = 2;
        String link1 = "https://github.com/mkhalez/first_link";
        String link2 = "https://github.com/mkhalez/second_link";
        String link3 = "https://github.com/mkhalez/thirs_link";
        URI uri1 = URI.create(link1);
        URI uri2 = URI.create(link2);
        URI uri3 = URI.create(link3);
        List<String> tags1 = List.of("test", "bot");
        List<String> tags2 = List.of("check", "like");
        List<String> tags3 = List.of("table");
        Set<String> resultTags = new HashSet<>(tags1);
        resultTags.addAll(tags2);

        chatService.registerChat(chatId);
        chatService.registerChat(chatId2);
        linkService.registerLink(chatId, uri1, tags1);
        linkService.registerLink(chatId, uri2, tags2);
        linkService.registerLink(chatId2, uri3, tags3);

        List<LinkDomain> links = linkRepository.getLinksOfChat(chatId);
        List<URI> gettingLinks = links.stream().map(LinkDomain::getLink).toList();
        Set<String> gettingTags = links.stream()
                .flatMap(linkDomain -> linkDomain.getTags().stream())
                .collect(Collectors.toSet());

        assertThat(links).hasSize(2);
        assertThat(gettingLinks).containsExactlyInAnyOrder(uri1, uri2);
        assertThat(gettingTags).isEqualTo(resultTags);

        chatService.removeChat(chatId);
        chatService.removeChat(chatId2);
    }

    @Test
    void getRemoveChatWithLink() {
        long chatId = 1;
        String link1 = "https://github.com/mkhalez/first_link";
        String link2 = "https://github.com/mkhalez/second_link";
        URI uri1 = URI.create(link1);
        URI uri2 = URI.create(link2);
        List<String> tags1 = List.of("test", "bot");
        List<String> tags2 = List.of("check", "like");
        String CHECK_EXIST_CHAT = """
                            SELECT chat_id
                            FROM chats
                            """;

        chatService.registerChat(chatId);
        linkService.registerLink(chatId, uri1, tags1);
        linkService.registerLink(chatId, uri2, tags2);
        chatService.removeChat(chatId);

        List<LinkDomain> linkDomains = linkRepository.getLinks(0, 5).linksToPrecess();
        List<Long> registeredChats = jdbcTemplate.query(CHECK_EXIST_CHAT, (rw, num) -> rw.getLong("chat_id"));

        assertThat(linkDomains).hasSize(0);
        assertThat(registeredChats).hasSize(0);
    }

    @Test
    void getRemoveChatWithOutLink() {
        long chatId1 = 1;
        long chatId2 = 2;
        String link1 = "https://github.com/mkhalez/first_link";
        URI uri1 = URI.create(link1);
        List<String> tags1 = List.of("test", "bot");
        List<String> tags2 = List.of("check");
        String CHECK_EXIST_CHAT = """
                            SELECT chat_id
                            FROM chats
                            """;

        chatService.registerChat(chatId1);
        chatService.registerChat(chatId2);
        linkService.registerLink(chatId1, uri1, tags1);
        linkService.registerLink(chatId2, uri1, tags2);
        chatService.removeChat(chatId1);

        List<LinkDomain> linkDomains = linkRepository.getLinks(0, 5).linksToPrecess();
        List<Long> registeredChats = jdbcTemplate.query(CHECK_EXIST_CHAT, (rw, num) -> rw.getLong("chat_id"));
        List<String> remainingTags = linkDomains.get(0).getTags();

        assertThat(linkDomains).hasSize(1);
        assertThat(linkDomains.get(0).getLink().toString()).isEqualTo(link1);
        assertThat(remainingTags).hasSize(1);
        assertThat(remainingTags.get(0)).isEqualTo("check");
        assertThat(registeredChats).hasSize(1);
        assertThat(registeredChats.get(0)).isEqualTo(chatId2);

        chatService.removeChat(chatId2);
    }

    @Test
    void getSubscribersOfLink() {
        long chatId1 = 1;
        long chatId2 = 2;
        String link1 = "https://github.com/mkhalez/first_link";
        URI uri1 = URI.create(link1);
        List<String> tags1 = List.of("test", "bot");
        List<String> tags2 = List.of("check");

        chatService.registerChat(chatId1);
        chatService.registerChat(chatId2);
        linkService.registerLink(chatId1, uri1, tags1);
        linkService.registerLink(chatId2, uri1, tags2);

        LinkDomain linkDomain = linkRepository.getLinkInformation(uri1, chatId2);
        Set<Long> subscribers = subscriptionRepository.getSubscribersOfLink(0, 5, linkDomain.getId()).chatIds().stream()
                .collect(Collectors.toSet());

        assertThat(subscribers).isEqualTo(Set.of(chatId1, chatId2));

        chatRepository.removeChat(chatId1);
        chatRepository.removeChat(chatId2);
    }

    @Test
    void getTagsOfSubscription() {
        long chatId = 1;
        String link1 = "https://github.com/mkhalez/first_link";
        URI uri1 = URI.create(link1);
        List<String> tags1 = List.of("test", "bot");

        chatService.registerChat(chatId);
        linkService.registerLink(chatId, uri1, tags1);
        var tags = tagService.getTags(chatId, uri1).getTags();

        assertThat(tags).hasSize(2);
        assertThat(tags).contains(tags1.get(0));
        assertThat(tags).contains(tags1.get(1));

        chatService.removeChat(chatId);
    }

    @Test
    void getAddTagsOfSubscription() {
        long chatId = 1;
        String link1 = "https://github.com/mkhalez/first_link";
        URI uri1 = URI.create(link1);
        List<String> tags1 = List.of("test", "bot");
        List<String> tags2 = List.of("check", "bot", "test");

        chatService.registerChat(chatId);
        linkService.registerLink(chatId, uri1, tags1);
        tagService.addTags(chatId, uri1, tags2);
        var tags = tagService.getTags(chatId, uri1).getTags();

        assertThat(tags).hasSize(3);
        assertThat(tags).contains(tags1.get(0));
        assertThat(tags).contains(tags1.get(1));
        assertThat(tags).contains("test");
        chatService.removeChat(chatId);
    }

    @Test
    void getRemoveTagsOfSubscription() {
        long chatId = 1;
        String link1 = "https://github.com/mkhalez/first_link";
        String link2 = "https://github.com/mkhalez/second_link";
        URI uri1 = URI.create(link1);
        URI uri2 = URI.create(link2);
        List<String> tags1 = List.of("test", "bot", "everything");
        List<String> tags2 = List.of("check", "bot", "test");

        chatService.registerChat(chatId);
        linkService.registerLink(chatId, uri1, tags1);
        linkService.registerLink(chatId, uri2, tags2);

        var result1 = linkRepository.getLinks(0, 1);
        assertThat(result1.linksToPrecess()).hasSize(1);
        assertThat(linkRepository.getLinks(result1.lastProcessIdentifier(), 1).linksToPrecess())
                .hasSize(1);

        chatService.removeChat(chatId);
    }

    @Test
    void checkPageProcess() {}
}
