package backend.academy.linktracker.bot.service.handlers.implementation.sender.client.side.caching;

import backend.academy.linktracker.bot.properties.ValKeyProperty;
import backend.academy.linktracker.bot.service.handlers.implementation.sender.TagsClientService;
import backend.academy.linktracker.bot.service.handlers.implementation.sender.core.TagsSenderCore;
import backend.academy.linktracker.grpc.scrapper.LinkResponse;
import backend.academy.linktracker.grpc.scrapper.TagsAddRequest;
import backend.academy.linktracker.grpc.scrapper.TagsRemoveRequest;
import glide.api.GlideClusterClient;
import java.util.concurrent.TimeUnit;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RequiredArgsConstructor
public class TagsServiceClientCaching implements TagsClientService {
    private final GlideClusterClient glideClusterClient;
    private final ValKeyProperty valKeyProperty;
    private final TagsSenderCore tagsSenderCore;
    private static final String BASE_KEY = "list_of_links::";

    @Override
    public LinkResponse addTags(TagsAddRequest addRequest, long id) {
        String cacheKey = BASE_KEY + id;

        var response = tagsSenderCore.addTags(addRequest);
        inValidateCache(cacheKey);

        return response;
    }

    @Override
    public LinkResponse removeTags(TagsRemoveRequest removeRequest, long id) {
        String cacheKey = BASE_KEY + id;

        var response = tagsSenderCore.removeTags(removeRequest);
        inValidateCache(cacheKey);

        return response;
    }

    private void inValidateCache(String cacheKey) {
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
    }
}
