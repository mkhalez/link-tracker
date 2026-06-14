package backend.academy.linktracker.ai.clients;

import backend.academy.linktracker.ai.clients.dto.HuggingFaceRequest;
import backend.academy.linktracker.ai.clients.dto.HuggingFaceResponse;
import backend.academy.linktracker.ai.properties.FilteringProperties;
import backend.academy.linktracker.ai.properties.SummarizationProperties;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Slf4j
@RequiredArgsConstructor
@Component
public class HuggingFaceClient {
    private final RestClient restClient;

    public HuggingFaceResponse requestToModel(HuggingFaceRequest request) {
        return restClient.post()
            .contentType(MediaType.APPLICATION_JSON)
            .body(request)
            .retrieve()
            .body(HuggingFaceResponse.class);

    }

}
