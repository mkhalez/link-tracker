package backend.academy.linktracker.bot.updatehandler.mapper;

import backend.academy.linktracker.bot.updatehandler.dto.BatchLinkUpdateDTO;
import backend.academy.linktracker.bot.updatehandler.dto.LinkUpdateDTO;
import backend.academy.linktracker.infrastructure.avro.BatchLinkUpdateAvro;
import backend.academy.linktracker.infrastructure.avro.LinkUpdateAvro;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface AvroBatchLinkUpdateToDTOMapper {
    BatchLinkUpdateDTO toBatchLinkUpdateDTOMap(BatchLinkUpdateAvro batchLinkUpdateAvro);

    LinkUpdateDTO toLinkUpdateAvroMap(LinkUpdateAvro linkUpdateAvro);
}
