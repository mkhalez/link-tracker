package backend.academy.linktracker.scrapper.domain.serialization;

import backend.academy.linktracker.grpc.bot.LinkUpdate;
import org.apache.kafka.common.serialization.Serializer;

public class LinkUpdateSerializer implements Serializer<LinkUpdate> {
    @Override
    public byte[] serialize(String topic, LinkUpdate data) {
        return data.toByteArray();
    }
}
