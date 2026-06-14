package backend.academy.linktracker.ai.clients.dto;

import java.time.OffsetDateTime;
import java.util.List;

public record HuggingFaceResponse(String id,
                                  List<ChoiceResponse> choices,
                                  OffsetDateTime created,
                                  String model) {}
