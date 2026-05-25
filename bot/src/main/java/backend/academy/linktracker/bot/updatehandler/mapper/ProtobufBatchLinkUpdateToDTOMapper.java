package backend.academy.linktracker.bot.updatehandler.mapper;

import backend.academy.linktracker.bot.updatehandler.dto.BatchLinkUpdateDTO;
import backend.academy.linktracker.bot.updatehandler.dto.LinkUpdateDTO;
import backend.academy.linktracker.grpc.bot.BatchLinkUpdate;
import backend.academy.linktracker.grpc.bot.LinkUpdate;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ProtobufBatchLinkUpdateToDTOMapper {
    @Mapping(source = "tgChatIdsList", target = "tgChatIds")
    @Mapping(source = "updatesList", target = "updates")
    BatchLinkUpdateDTO toBatchLinkUpdateDTOMap(BatchLinkUpdate batchLinkUpdate);

    LinkUpdateDTO toLinkUpdateMap(LinkUpdate linkUpdate);
}
