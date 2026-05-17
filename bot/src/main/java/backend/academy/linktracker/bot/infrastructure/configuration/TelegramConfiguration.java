package backend.academy.linktracker.bot.infrastructure.configuration;

import backend.academy.linktracker.bot.properties.TelegramProperties;
import com.pengrad.telegrambot.TelegramBot;
import java.util.concurrent.TimeUnit;
import okhttp3.OkHttpClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class TelegramConfiguration {

    @Bean
    public TelegramBot telegramBot(TelegramProperties properties) {
        var client = new OkHttpClient.Builder()
                .connectTimeout(properties.getConnectionTimeOut(), TimeUnit.MILLISECONDS)
                .writeTimeout(properties.getWriteTimeOut(), TimeUnit.MILLISECONDS)
                .readTimeout(properties.getReadTimeOut(), TimeUnit.MILLISECONDS)
                .build();

        var builder = new TelegramBot.Builder(properties.getToken())
                .apiUrl(properties.getUrl())
                .updateListenerSleep(properties.getUpdateListenerSleep().toMillis())
                .okHttpClient(client);

        if (properties.isDebug()) {
            builder.debug();
        }

        return builder.build();
    }
}
