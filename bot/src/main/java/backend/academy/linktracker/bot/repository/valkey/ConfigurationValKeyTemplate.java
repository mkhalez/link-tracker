package backend.academy.linktracker.bot.repository.valkey;

import backend.academy.linktracker.bot.domain.models.UserDomain;
import io.valkey.springframework.data.valkey.connection.ValkeyConnectionFactory;
import io.valkey.springframework.data.valkey.core.ValkeyTemplate;
import io.valkey.springframework.data.valkey.serializer.Jackson2JsonValkeySerializer;
import io.valkey.springframework.data.valkey.serializer.StringValkeySerializer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ConfigurationValKeyTemplate {

    @Bean
    public ValkeyTemplate<String, UserDomain> userDomainValKeyTemplate(ValkeyConnectionFactory factory) {
        ValkeyTemplate<String, UserDomain> template = new ValkeyTemplate<>();
        template.setConnectionFactory(factory);
        template.setKeySerializer(new StringValkeySerializer());
        template.setValueSerializer(new Jackson2JsonValkeySerializer<>(UserDomain.class));
        return template;
    }
}
