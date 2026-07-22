package com.taskmanager.task;

import com.taskmanager.user.User;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
public class TaskController {

    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    @GetMapping("/api/projects/{projectId}/tasks")
    public List<TaskResponse> listByProject(@AuthenticationPrincipal User user, @PathVariable UUID projectId) {
        return taskService.listByProject(projectId, user);
    }

    @PostMapping("/api/projects/{projectId}/tasks")
    public ResponseEntity<TaskResponse> create(@AuthenticationPrincipal User user,
                                                @PathVariable UUID projectId,
                                                @Valid @RequestBody TaskRequest request) {
        return ResponseEntity.ok(taskService.create(projectId, user, request));
    }

    @GetMapping("/api/tasks/{id}")
    public TaskResponse get(@AuthenticationPrincipal User user, @PathVariable UUID id) {
        return taskService.get(id, user);
    }

    @PutMapping("/api/tasks/{id}")
    public TaskResponse update(@AuthenticationPrincipal User user,
                                @PathVariable UUID id,
                                @Valid @RequestBody TaskRequest request) {
        return taskService.update(id, user, request);
    }

    @PatchMapping("/api/tasks/{id}/status")
    public TaskResponse updateStatus(@AuthenticationPrincipal User user,
                                      @PathVariable UUID id,
                                      @Valid @RequestBody TaskStatusUpdateRequest request) {
        return taskService.updateStatus(id, user, request);
    }

    @DeleteMapping("/api/tasks/{id}")
    public ResponseEntity<Void> delete(@AuthenticationPrincipal User user, @PathVariable UUID id) {
        taskService.delete(id, user);
        return ResponseEntity.noContent().build();
    }
}
