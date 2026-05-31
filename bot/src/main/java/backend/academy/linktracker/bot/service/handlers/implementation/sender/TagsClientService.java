package backend.academy.linktracker.bot.service.handlers.implementation.sender;

import backend.academy.linktracker.grpc.scrapper.LinkResponse;
import backend.academy.linktracker.grpc.scrapper.TagsAddRequest;
import backend.academy.linktracker.grpc.scrapper.TagsRemoveRequest;

public interface TagsClientService {
    LinkResponse addTags(TagsAddRequest addRequest, long id);

    LinkResponse removeTags(TagsRemoveRequest removeRequest, long id);
}
