package backend.academy.linktracker.bot.service.handlers.implementation.sender.client.side.caching;

import backend.academy.linktracker.bot.infrastructure.dto.ValKeyLinkDto;
import backend.academy.linktracker.bot.properties.ValKeyProperty;
import backend.academy.linktracker.bot.service.handlers.implementation.sender.LinksClientService;
import backend.academy.linktracker.bot.service.handlers.implementation.sender.core.LinksSenderCore;
import backend.academy.linktracker.grpc.scrapper.AddLinkRequest;
import backend.academy.linktracker.grpc.scrapper.LinkResponse;
import backend.academy.linktracker.grpc.scrapper.RemoveLinkRequest;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import glide.api.GlideClusterClient;
import java.util.List;
import java.util.concurrent.TimeUnit;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RequiredArgsConstructor
@Slf4j
public class LinksServiceClientCaching implements LinksClientService {
    private final GlideClusterClient glideClusterClient;
    private final ValKeyProperty valKeyProperty;
    private final LinksSenderCore linksSenderCore;
    private final ObjectMapper mapper;
    private static final String BASE_KEY = "list_of_links::";

    @Override
    public List<ValKeyLinkDto> getLinks(long id, String tag) {
        String cacheKey = BASE_KEY + id;

        try {
            String cachedJson =
                    glideClusterClient.get(cacheKey).get(valKeyProperty.getCommandTimeout(), TimeUnit.MILLISECONDS);

            if (cachedJson != null) {
                return mapper.readValue(cachedJson, new TypeReference<>() {});
            }
        } catch (Exception e) {
            log.atError()
                    .addKeyValue("event", "cache GET failed")
                    .addKeyValue("key", cacheKey)
                    .setCause(e)
                    .log();
        }

        List<ValKeyLinkDto> resultFromScraper = linksSenderCore.getLinks(id, tag);
        try {
            String resultFromScrapperToCache = mapper.writeValueAsString(resultFromScraper);
            glideClusterClient
                    .set(cacheKey, resultFromScrapperToCache)
                    .get(valKeyProperty.getCommandTimeout(), TimeUnit.MILLISECONDS);
        } catch (Exception e) {
            log.atError()
                    .addKeyValue("event", "cache SET failed")
                    .addKeyValue("key", cacheKey)
                    .setCause(e)
                    .log();
        }

        return resultFromScraper;
    }

    @Override
    public LinkResponse registerLink(AddLinkRequest addLinkRequest, long id) {
        String cacheKey = BASE_KEY + id;

        var response = linksSenderCore.registerLink(addLinkRequest, id);

        try {
            glideClusterClient
                    .del(new String[] {cacheKey})
                    .get(valKeyProperty.getCommandTimeout(), TimeUnit.MILLISECONDS);
        } catch (Exception e) {
            log.atError()
                    .addKeyValue("event", "cache DEL failed")
                    .addKeyValue("key", cacheKey)
                    .setCause(e)
                    .log();
        }

        return response;
    }

    @Override
    public LinkResponse removeLink(RemoveLinkRequest removeLinkRequest, long id) {
        String cacheKey = BASE_KEY + id;
        var response = linksSenderCore.removeLink(removeLinkRequest);
        try {
            glideClusterClient
                    .del(new String[] {cacheKey})
                    .get(valKeyProperty.getCommandTimeout(), TimeUnit.MILLISECONDS);
        } catch (Exception e) {
            log.atError()
                    .addKeyValue("event", "cache DEL failed")
                    .addKeyValue("key", cacheKey)
                    .setCause(e)
                    .log();
        }

        return response;
    }
}
