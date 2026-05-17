package backend.academy.linktracker.bot.domain;

import backend.academy.linktracker.grpc.bot.LinkUpdate;
import com.google.protobuf.InvalidProtocolBufferException;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.common.serialization.Deserializer;

@Slf4j
public class LinkUpdateDeserialization implements Deserializer<LinkUpdate> {

    @Override
    public LinkUpdate deserialize(String topic, byte[] data) {
        try {
            return LinkUpdate.parseFrom(data);
        } catch (InvalidProtocolBufferException e) {
            e.printStackTrace();

            log.atError().log("fail to deserialize message");
            return null;
        }
    }
}
