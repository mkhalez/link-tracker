package backend.academy.linktracker.scrapper.services;

import backend.academy.linktracker.scrapper.clients.dto.LastUpdate;
import java.net.URI;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public interface NoticeSender {
    void sendNoticeAboutOperation(
        long linkId, URI uri, List<? extends LastUpdate> lastUpdateResourceActivity, boolean isSuccessful);
}
