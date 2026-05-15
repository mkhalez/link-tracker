package backend.academy.linktracker.bot.controller;

import backend.academy.linktracker.bot.service.telegram.SenderMessage;
import backend.academy.linktracker.grpc.bot.BotServiceGrpc;
import backend.academy.linktracker.grpc.bot.FailLinkUpdate;
import backend.academy.linktracker.grpc.bot.LinkUpdate;
import com.google.protobuf.Empty;
import io.grpc.stub.StreamObserver;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.grpc.server.service.GrpcService;

@Slf4j
@GrpcService
@AllArgsConstructor
public class UpdateController extends BotServiceGrpc.BotServiceImplBase {
    private final SenderMessage senderMessage;
    private final String ERROR_OF_PROCESS_LINK = "ошибка при обработки ссылки: ";

    @Override
    public void updateBot(LinkUpdate request, StreamObserver<Empty> responseObserver) {
        request.getTgChatIdsList().forEach(id -> senderMessage.send(id, createFormattedText(request)));

        log.atInfo().addKeyValue("url", request.getUrl()).log("received update from scrapper");

        responseObserver.onNext(Empty.getDefaultInstance());
        responseObserver.onCompleted();
    }

    @Override
    public void failUpdateLink(FailLinkUpdate request, StreamObserver<Empty> responseObserver) {
        String response = ERROR_OF_PROCESS_LINK + request.getUrl();
        request.getTgChatIdsList().forEach(id -> senderMessage.send(id, response));

        log.atInfo().addKeyValue("url", request.getUrl()).log("received update from scrapper");

        responseObserver.onNext(Empty.getDefaultInstance());
        responseObserver.onCompleted();
    }

    private String createFormattedText(LinkUpdate request) {
        return new StringBuilder()
                .append("!Новое обновление!")
                .append("\n")
                .append("Тип: ")
                .append(request.getTypeOfIssue())
                .append("\n")
                .append("По ссылке: ")
                .append(request.getUrl())
                .append("\n")
                .append("Название: ")
                .append(request.getTitle())
                .append("\n")
                .append("От пользователя: ")
                .append(request.getUserName())
                .append("\n")
                .append("Время создания: ")
                .append(request.getTimeOfCreating())
                .append("\n")
                .append("Описание: ")
                .append(request.getDescriptionPreview())
                .append("\n")
                .toString();
    }
}
