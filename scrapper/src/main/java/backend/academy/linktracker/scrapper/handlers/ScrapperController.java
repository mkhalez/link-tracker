package backend.academy.linktracker.scrapper.handlers;

import backend.academy.linktracker.scrapper.handlers.dto.ScrapperErrorProperties;
import backend.academy.linktracker.scrapper.handlers.tools.IncorrectRequestParametersException;
import backend.academy.linktracker.scrapper.repository.interfaces.IRepository;
import jakarta.validation.constraints.NotEmpty;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("tg-chat")
@Slf4j
public class ScrapperController {
    private final IRepository repository;
    private final ScrapperErrorProperties errorProperties;

    public ScrapperController(IRepository repository, ScrapperErrorProperties errorProperties) {
        this.repository = repository;
        this.errorProperties = errorProperties;
    }

    @PostMapping(value = "/{id}", produces = "application/json")
    public ResponseEntity<?> registerChat(@PathVariable("id") long id) {
        String massage;
        if (id < 1) {
            massage = errorProperties.getMassageIsLessThanOne();
            log.atError()
                .addKeyValue("chat_id", id)
                .log(massage);
            throw new IncorrectRequestParametersException(massage,
                errorProperties.getDescriptionIncorrectResponseParameter(), HttpStatus.BAD_REQUEST);
        }

        if (repository.isChatExist(id)) {
            massage = errorProperties.getMassageIdExist();
            log.atError()
                .addKeyValue("chat_id", id)
                .log(massage);
            throw new IncorrectRequestParametersException(massage,
                errorProperties.getDescriptionIdExist(), HttpStatus.CONFLICT);
        }

        repository.addChat(id);
        massage = errorProperties.getMassageSuccess();
        log.atInfo()
            .addKeyValue("chat_id", id)
            .log(massage);
        return ResponseEntity.ok(massage);
    }
}
