package backend.academy.linktracker.scrapper.services.implementation;

import backend.academy.linktracker.scrapper.clients.GitHubClient;
import backend.academy.linktracker.scrapper.clients.dto.LastUpdate;
import backend.academy.linktracker.scrapper.domain.repositories.IRepository;
import backend.academy.linktracker.scrapper.services.ILinkUpdaterService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
@AllArgsConstructor
@Slf4j
public class LinkUpdaterServiceImpl implements ILinkUpdaterService {
    private final IRepository repository;
    private final GitHubClient gitHubClient;
    private static final Pattern githubPatter = Pattern.compile("github\\.com/(?<owner>[^/]+)/(?<repo>[^/]+)");
    @Override
    public void update() {
        Map<String, Set<Long>> linksToChat = repository.getLinkToChat();

        linksToChat.keySet()
            .forEach(link -> {
                Matcher matcher = githubPatter.matcher(link);
                if(matcher.find()) {
                    String owner = matcher.group("owner");
                    String repo = matcher.group("repo");
                    LastUpdate lastUpdate = gitHubClient.getLastUpdate(owner, repo);
                    System.out.println(lastUpdate.dateOfLastUpdate());
                }

            });
    }
}
