package backend.academy.linktracker.ai.clients.dto;

import java.util.List;

public record HuggingFaceRequest(List<MessageRequest> messages, String model) {}
