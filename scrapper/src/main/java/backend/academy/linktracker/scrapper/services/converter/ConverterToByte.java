package backend.academy.linktracker.scrapper.services.converter;

import backend.academy.linktracker.scrapper.clients.dto.LastUpdate;
import java.net.URI;
import java.util.List;

public interface ConverterToByte {
    byte[] getByteOfFailMessage(long linkId, URI uri, List<Long> chatIds);

    byte[] getByteOfSuccessMessage(long linkId,
                                   URI uri,
                                   List<Long> chatIds,
                                   List<? extends LastUpdate> lastUpdateActivity);
}
