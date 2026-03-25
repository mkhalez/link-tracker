package backend.academy.linktracker.bot.service;

import org.jspecify.annotations.NonNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class BotRunner implements CommandLineRunner {
    @Autowired
    private BotListener botService;

    @Override
    public void run(String @NonNull ... args) throws Exception {
        botService.run();
    }
}
