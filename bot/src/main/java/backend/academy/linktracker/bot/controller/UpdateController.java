package backend.academy.linktracker.bot.controller;

import backend.academy.linktracker.bot.service.telegram.SenderMessage;
import backend.academy.linktracker.grpc.bot.BotServiceGrpc;
import backend.academy.linktracker.grpc.bot.LinkUpdate;
import com.google.protobuf.Empty;
import com.pengrad.telegrambot.TelegramBot;
import io.grpc.stub.StreamObserver;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.grpc.server.service.GrpcService;

@Slf4j
@GrpcService
@AllArgsConstructor
public class UpdateController extends BotServiceGrpc.BotServiceImplBase {
    private final SenderMessage senderMessage;

    @Override
    public void updateBot(LinkUpdate request, StreamObserver<Empty> responseObserver) {
        request.getTgChatIdsList().forEach(id -> senderMessage.send(id, request.getDescription()));

        log.atInfo().addKeyValue("url", request.getUrl()).log("received update from scrapper");

        responseObserver.onNext(Empty.getDefaultInstance());
        responseObserver.onCompleted();
    }
}
