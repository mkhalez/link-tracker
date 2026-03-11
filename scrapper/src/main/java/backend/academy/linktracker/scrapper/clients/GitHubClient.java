package backend.academy.linktracker.scrapper.clients;

import backend.academy.linktracker.scrapper.clients.dto.LastUpdateGitHubActivity;
import jakarta.validation.constraints.NotEmpty;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.service.annotation.GetExchange;

public interface GitHubClient  {
    @GetExchange("/{owner}/{repo}")
    LastUpdateGitHubActivity getLastUpdate(@PathVariable("owner") @NotEmpty String owner,
                                           @PathVariable("repo") @NotEmpty String repo);
}
