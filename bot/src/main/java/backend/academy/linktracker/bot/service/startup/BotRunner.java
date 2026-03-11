package backend.academy.linktracker.bot.service.startup;

import backend.academy.linktracker.bot.service.telegram.BotListener;
import lombok.AllArgsConstructor;
import org.jspecify.annotations.NonNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
@AllArgsConstructor
public class BotRunner implements CommandLineRunner {
    private final BotListener botService;

    @Override
    public void run(String @NonNull ... args) throws Exception {
        botService.run();
    }
}
