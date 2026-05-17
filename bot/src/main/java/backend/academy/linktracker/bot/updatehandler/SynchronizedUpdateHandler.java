package backend.academy.linktracker.bot.updatehandler;

import backend.academy.linktracker.bot.service.telegram.SenderMessage;
import backend.academy.linktracker.grpc.bot.BatchLinkUpdate;
import backend.academy.linktracker.grpc.bot.BotServiceGrpc;
import backend.academy.linktracker.grpc.bot.FailLinkUpdate;
import backend.academy.linktracker.grpc.bot.LinkUpdate;
import com.google.protobuf.Empty;
import io.grpc.stub.StreamObserver;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@AllArgsConstructor
public class SynchronizedUpdateHandler extends BotServiceGrpc.BotServiceImplBase  {
    private final SenderMessage senderMessage;
    private final MessageFormater messageFormater;
    private static final String ERROR_OF_PROCESS_LINK = "ошибка при обработки ссылки: ";

    @Override
    public void updateBot(BatchLinkUpdate request, StreamObserver<Empty> responseObserver) {
        request.getTgChatIdsList().forEach(id -> senderMessage.send(id, messageFormater.createFormattedText(request)));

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
}
