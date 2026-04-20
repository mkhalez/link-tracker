package backend.academy.linktracker.bot;

import backend.academy.linktracker.grpc.bot.BotServiceGrpc;
import backend.academy.linktracker.grpc.scrapper.ChatServiceGrpc;
import backend.academy.linktracker.grpc.scrapper.LinkServiceGrpc;
import backend.academy.linktracker.grpc.scrapper.TagServiceGrpc;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.grpc.client.GrpcChannelFactory;

@TestConfiguration
public class TestConfig {
    @Bean
    public BotServiceGrpc.BotServiceBlockingStub botServiceBlockingStub(GrpcChannelFactory factory) {
        return BotServiceGrpc.newBlockingStub(factory.createChannel("bot-client-test"));
    }
}
