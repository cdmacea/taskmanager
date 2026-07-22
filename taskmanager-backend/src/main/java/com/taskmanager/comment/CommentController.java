package com.taskmanager.comment;

import com.taskmanager.user.User;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
public class CommentController {

    private final CommentService commentService;

    public CommentController(CommentService commentService) {
        this.commentService = commentService;
    }

    @GetMapping("/api/tasks/{taskId}/comments")
    public List<CommentResponse> list(@AuthenticationPrincipal User user, @PathVariable UUID taskId) {
        return commentService.listByTask(taskId, user);
    }

    @PostMapping("/api/tasks/{taskId}/comments")
    public ResponseEntity<CommentResponse> create(@AuthenticationPrincipal User user,
                                                    @PathVariable UUID taskId,
                                                    @Valid @RequestBody CommentRequest request) {
        return ResponseEntity.ok(commentService.create(taskId, user, request));
    }
}
