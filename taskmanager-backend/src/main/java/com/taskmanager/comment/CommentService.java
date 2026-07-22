package com.taskmanager.comment;

import com.taskmanager.project.ProjectService;
import com.taskmanager.task.Task;
import com.taskmanager.task.TaskService;
import com.taskmanager.user.User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class CommentService {

    private final CommentRepository commentRepository;
    private final TaskService taskService;
    private final ProjectService projectService;

    public CommentService(CommentRepository commentRepository, TaskService taskService, ProjectService projectService) {
        this.commentRepository = commentRepository;
        this.taskService = taskService;
        this.projectService = projectService;
    }

    public List<CommentResponse> listByTask(UUID taskId, User user) {
        Task task = taskService.findTask(taskId);
        projectService.requireMembership(task.getProject().getId(), user.getId());
        return commentRepository.findAllByTask_IdOrderByCreatedAtAsc(taskId).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public CommentResponse create(UUID taskId, User user, CommentRequest request) {
        Task task = taskService.findTask(taskId);
        projectService.requireMembership(task.getProject().getId(), user.getId());

        Comment comment = Comment.builder()
                .task(task)
                .user(user)
                .content(request.content())
                .build();

        return toResponse(commentRepository.save(comment));
    }

    private CommentResponse toResponse(Comment comment) {
        return new CommentResponse(
                comment.getId(),
                comment.getTask().getId(),
                comment.getUser().getId(),
                comment.getUser().getName(),
                comment.getContent(),
                comment.getCreatedAt()
        );
    }
}
