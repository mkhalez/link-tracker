package backend.academy.linktracker.bot.infrastructure.configuration;

import backend.academy.linktracker.grpc.scrapper.ChatServiceGrpc;
import backend.academy.linktracker.grpc.scrapper.LinkServiceGrpc;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.grpc.client.GrpcChannelFactory;

@Configuration
public class BotClientConfig {
    @Bean
    public LinkServiceGrpc.LinkServiceBlockingStub linkServiceBlockingStub(GrpcChannelFactory factory) {
        return LinkServiceGrpc.newBlockingStub(factory.createChannel("bot-client"));
    }

    @Bean
    public ChatServiceGrpc.ChatServiceBlockingStub chatServiceBlockingStub(GrpcChannelFactory factory) {
        return ChatServiceGrpc.newBlockingStub(factory.createChannel("bot-client"));
    }
}
