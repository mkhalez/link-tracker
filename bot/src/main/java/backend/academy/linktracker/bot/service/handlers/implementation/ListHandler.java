package backend.academy.linktracker.bot.service.handlers.implementation;

import backend.academy.linktracker.bot.domain.repositories.ContextRepository;
import backend.academy.linktracker.bot.service.handlers.AbstractCommandHandler;
import backend.academy.linktracker.grpc.scrapper.LinkResponse;
import backend.academy.linktracker.grpc.scrapper.LinkServiceGrpc;
import com.pengrad.telegrambot.model.Update;
import com.pengrad.telegrambot.request.SendMessage;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import io.grpc.StatusRuntimeException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import backend.academy.linktracker.grpc.scrapper.ChatIdRequest;

@Service
@Slf4j
public class ListHandler extends AbstractCommandHandler {
    private final ContextRepository repository;
    private final LinkServiceGrpc.LinkServiceBlockingStub linkServiceBlockingStub;
    private static final String NAME = "/list";
    private static final String DESCRIPTION = "Список отслеживаемых ссылок, опциональный второй параметр - тег";
    private static final String LINKS_RESPONSE = "Список отслеживаемых ссылок:";
    private static final String NO_LINKS = "Список отслеживаемых ссылок пуст";
    private static final int TWO_OBJECT_IN_MESSAGE_LINK_AND_TAG = 2;
    private static final int INDEX_OF_TAG = 1;

    public ListHandler(ContextRepository repository, LinkServiceGrpc.LinkServiceBlockingStub linkService) {
        this.repository = repository;
        this.linkServiceBlockingStub = linkService;
    }

    @Override
    public SendMessage handle(Update update) {
        long id = update.message().chat().id();
        String[] objects = update.message().text().split(" ");
        String tag = objects.length >= TWO_OBJECT_IN_MESSAGE_LINK_AND_TAG ? objects[INDEX_OF_TAG] : null;
        ChatIdRequest chatIdRequest = ChatIdRequest.newBuilder().setChatId(id).build();
        try {
            List<LinkResponse> links = linkServiceBlockingStub.getLinks(chatIdRequest).getLinksList();

            String response = links.stream()
                    .filter(linkObject -> tag == null || linkObject.getTagsList().contains(tag))
                    .filter(Objects::nonNull)
                    .map(LinkResponse::getUrl)
                    .collect(Collectors.joining("\n"));

            if (response.isBlank()) {
                log.atInfo()
                        .addKeyValue("command", NAME)
                        .addKeyValue("response", NO_LINKS)
                        .log();
                return new SendMessage(id, NO_LINKS);
            } else {
                response = LINKS_RESPONSE + "\n" + response;
                log.atInfo()
                        .addKeyValue("command", NAME)
                        .addKeyValue("response", response)
                        .log();
                return new SendMessage(id, response);
            }
        } catch (StatusRuntimeException e) {
            return handleException(NAME, id, e);
        } finally {
            repository.reset(id);
        }
    }

    @Override
    public String getCommand() {
        return NAME;
    }

    @Override
    public String getDescription() {
        return DESCRIPTION;
    }
}
