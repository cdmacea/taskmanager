package com.taskmanager.project;

import com.taskmanager.user.User;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/projects")
public class ProjectController {

    private final ProjectService projectService;

    public ProjectController(ProjectService projectService) {
        this.projectService = projectService;
    }

    @GetMapping
    public List<ProjectResponse> list(@AuthenticationPrincipal User user) {
        return projectService.listForUser(user);
    }

    @PostMapping
    public ResponseEntity<ProjectResponse> create(@AuthenticationPrincipal User user,
                                                    @Valid @RequestBody ProjectRequest request) {
        return ResponseEntity.ok(projectService.create(user, request));
    }

    @GetMapping("/{id}")
    public ProjectResponse get(@AuthenticationPrincipal User user, @PathVariable UUID id) {
        return projectService.get(id, user);
    }

    @PutMapping("/{id}")
    public ProjectResponse update(@AuthenticationPrincipal User user,
                                   @PathVariable UUID id,
                                   @Valid @RequestBody ProjectRequest request) {
        return projectService.update(id, user, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@AuthenticationPrincipal User user, @PathVariable UUID id) {
        projectService.delete(id, user);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/members")
    public ResponseEntity<Void> addMember(@AuthenticationPrincipal User user,
                                           @PathVariable UUID id,
                                           @Valid @RequestBody MemberRequest request) {
        projectService.addMember(id, user, request);
        return ResponseEntity.noContent().build();
    }
}
