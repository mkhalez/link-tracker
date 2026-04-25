package backend.academy.linktracker.scrapper.clients;

import backend.academy.linktracker.scrapper.clients.dto.LastUpdateGitHubActivity;
import jakarta.validation.constraints.NotEmpty;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.service.annotation.GetExchange;
import java.time.OffsetDateTime;
import java.util.List;

public interface GitHubClient {
    @GetExchange("/{owner}/{repo}/issues?per_page={per_page}&sort={sort}&direction={direction}")
    List<LastUpdateGitHubActivity> getLastUpdate(
        @PathVariable("owner") String owner,
        @PathVariable("repo") String repo,
        @RequestParam("since") @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss'Z'") OffsetDateTime dateOfLastCreate,
        @RequestParam("page") int page);
}
