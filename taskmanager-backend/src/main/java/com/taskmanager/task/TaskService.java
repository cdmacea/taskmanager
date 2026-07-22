package com.taskmanager.task;

import com.taskmanager.common.ResourceNotFoundException;
import com.taskmanager.project.Project;
import com.taskmanager.project.ProjectService;
import com.taskmanager.user.User;
import com.taskmanager.user.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class TaskService {

    private final TaskRepository taskRepository;
    private final ProjectService projectService;
    private final UserRepository userRepository;

    public TaskService(TaskRepository taskRepository, ProjectService projectService, UserRepository userRepository) {
        this.taskRepository = taskRepository;
        this.projectService = projectService;
        this.userRepository = userRepository;
    }

    public List<TaskResponse> listByProject(UUID projectId, User user) {
        projectService.requireMembership(projectId, user.getId());
        return taskRepository.findAllByProject_IdOrderByCreatedAtAsc(projectId).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public TaskResponse create(UUID projectId, User user, TaskRequest request) {
        Project project = projectService.findProject(projectId);
        projectService.requireMembership(projectId, user.getId());

        Task task = Task.builder()
                .project(project)
                .title(request.title())
                .description(request.description())
                .priority(request.priority() != null ? request.priority() : TaskPriority.MEDIUM)
                .dueDate(request.dueDate())
                .assignee(resolveAssignee(request.assigneeId()))
                .build();

        return toResponse(taskRepository.save(task));
    }

    public TaskResponse get(UUID taskId, User user) {
        Task task = findTask(taskId);
        projectService.requireMembership(task.getProject().getId(), user.getId());
        return toResponse(task);
    }

    @Transactional
    public TaskResponse update(UUID taskId, User user, TaskRequest request) {
        Task task = findTask(taskId);
        projectService.requireMembership(task.getProject().getId(), user.getId());

        task.setTitle(request.title());
        task.setDescription(request.description());
        if (request.priority() != null) {
            task.setPriority(request.priority());
        }
        task.setDueDate(request.dueDate());
        task.setAssignee(resolveAssignee(request.assigneeId()));

        return toResponse(task);
    }

    @Transactional
    public TaskResponse updateStatus(UUID taskId, User user, TaskStatusUpdateRequest request) {
        Task task = findTask(taskId);
        projectService.requireMembership(task.getProject().getId(), user.getId());
        task.setStatus(request.status());
        return toResponse(task);
    }

    @Transactional
    public void delete(UUID taskId, User user) {
        Task task = findTask(taskId);
        projectService.requireMembership(task.getProject().getId(), user.getId());
        taskRepository.delete(task);
    }

    public Task findTask(UUID taskId) {
        return taskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("Tarea no encontrada"));
    }

    private User resolveAssignee(UUID assigneeId) {
        if (assigneeId == null) {
            return null;
        }
        return userRepository.findById(assigneeId)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario asignado no encontrado"));
    }

    private TaskResponse toResponse(Task task) {
        User assignee = task.getAssignee();
        return new TaskResponse(
                task.getId(),
                task.getProject().getId(),
                task.getTitle(),
                task.getDescription(),
                task.getStatus(),
                task.getPriority(),
                assignee != null ? assignee.getId() : null,
                assignee != null ? assignee.getName() : null,
                task.getDueDate(),
                task.getCreatedAt(),
                task.getUpdatedAt()
        );
    }
}
