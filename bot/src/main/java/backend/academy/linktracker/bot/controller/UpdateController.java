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
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

@Slf4j
@GrpcService
@AllArgsConstructor
public class UpdateController extends BotServiceGrpc.BotServiceImplBase {
    private final SenderMessage senderMessage;
    private final String ERROR_OF_PROCESS_LINK = "ошибка при обработки ссылки: ";
    private static final String DATE_PATTERN = "HH:mm:ss - dd/MM/yyyy";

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
        var dateOfCurrentServer = OffsetDateTime.parse(request.getTimeOfCreating())
            .atZoneSameInstant(ZoneId.systemDefault());

        var formatter = DateTimeFormatter.ofPattern(DATE_PATTERN);
        var formattedDateString = dateOfCurrentServer.format(formatter);

        return new StringBuilder()
                .append("<b>!Новое обновление!</b>")
                .append("\n")
                .append("<b>Тип:</b> ")
                .append(request.getTypeOfIssue())
                .append("\n")
                .append("<b>По ссылке:</b> ")
                .append(request.getUrl())
                .append("\n")
                .append("<b>Название:</b> ")
                .append(request.getTitle())
                .append("\n")
                .append("<b>От пользователя:</b> ")
                .append(request.getUserName())
                .append("\n")
                .append("<b>Время создания:</b> ")
                .append(formattedDateString)
                .append("\n")
                .append("<b>Описание:</b> ")
                .append("<blockquote>")
                .append(request.getDescriptionPreview())
                .append("</blockquote>")
                .append("\n")
                .toString();
    }
}
