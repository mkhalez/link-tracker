package backend.academy.linktracker.scrapper.services;

import backend.academy.linktracker.scrapper.clients.dto.LastUpdate;
import org.springframework.stereotype.Service;
import java.net.URI;

@Service
public interface NoticeSender {
    void sendNoticeAboutSuccessfulOperation(long linkId,
                                            URI uri,
                                            LastUpdate lastUpdateResourceActivity,
                                            boolean isSuccessful);
}
