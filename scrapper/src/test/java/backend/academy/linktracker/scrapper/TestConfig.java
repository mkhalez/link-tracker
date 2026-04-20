package backend.academy.linktracker.scrapper;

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
    public LinkServiceGrpc.LinkServiceBlockingStub linkServiceBlockingStub(GrpcChannelFactory factory) {
        return LinkServiceGrpc.newBlockingStub(factory.createChannel("scrapper-client-test"));
    }

    @Bean
    public ChatServiceGrpc.ChatServiceBlockingStub chatServiceBlockingStub(GrpcChannelFactory factory) {
        return ChatServiceGrpc.newBlockingStub(factory.createChannel("scrapper-client-test"));
    }

    @Bean
    public TagServiceGrpc.TagServiceBlockingStub tagServiceBlockingStub(GrpcChannelFactory factory) {
        return TagServiceGrpc.newBlockingStub(factory.createChannel("scrapper-client-test"));
    }
}
