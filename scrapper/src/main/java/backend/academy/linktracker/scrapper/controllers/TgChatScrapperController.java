package backend.academy.linktracker.scrapper.controllers;

import backend.academy.linktracker.grpc.scrapper.ChatIdRequest;
import backend.academy.linktracker.grpc.scrapper.ChatServiceGrpc;
import backend.academy.linktracker.scrapper.services.ChatService;
import com.google.protobuf.Empty;
import io.grpc.stub.StreamObserver;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.grpc.server.service.GrpcService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@GrpcService
@AllArgsConstructor
public class TgChatScrapperController extends ChatServiceGrpc.ChatServiceImplBase {
    private final ChatService chatService;

    @Override
    public void registerChat(ChatIdRequest request, StreamObserver<Empty> responseObserver) {
        chatService.registerChat(request.getChatId());
        log.atInfo().addKeyValue("action", "register chat").log();

        responseObserver.onNext(Empty.getDefaultInstance());
        responseObserver.onCompleted();
    }

    @Override
    public void removeChat(ChatIdRequest request, StreamObserver<Empty> responseObserver) {
        chatService.removeChat(request.getChatId());
        log.atInfo().addKeyValue("action", "remove chat").log();

        responseObserver.onNext(Empty.getDefaultInstance());
        responseObserver.onCompleted();
    }
}
