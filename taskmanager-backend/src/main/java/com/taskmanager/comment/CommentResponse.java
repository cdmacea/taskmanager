package com.taskmanager.comment;

import java.time.Instant;
import java.util.UUID;

public record CommentResponse(
        UUID id,
        UUID taskId,
        UUID userId,
        String userName,
        String content,
        Instant createdAt
) {
}
