package backend.academy.linktracker.scrapper.services.implementation;

import backend.academy.linktracker.scrapper.domain.repositories.IRepository;
import backend.academy.linktracker.scrapper.services.ILinkUpdaterService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
@Slf4j
public class LinkUpdaterServiceImpl implements ILinkUpdaterService {
    private IRepository repository;
    @Override
    public void update() {

    }
}
