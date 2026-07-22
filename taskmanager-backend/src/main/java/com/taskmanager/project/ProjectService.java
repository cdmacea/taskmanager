package com.taskmanager.project;

import com.taskmanager.common.ConflictException;
import com.taskmanager.common.ForbiddenException;
import com.taskmanager.common.ResourceNotFoundException;
import com.taskmanager.user.User;
import com.taskmanager.user.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class ProjectService {

    private final ProjectRepository projectRepository;
    private final ProjectMemberRepository memberRepository;
    private final UserRepository userRepository;

    public ProjectService(ProjectRepository projectRepository,
                           ProjectMemberRepository memberRepository,
                           UserRepository userRepository) {
        this.projectRepository = projectRepository;
        this.memberRepository = memberRepository;
        this.userRepository = userRepository;
    }

    public List<ProjectResponse> listForUser(User user) {
        return projectRepository.findAllForMember(user.getId()).stream()
                .map(p -> toResponse(p, roleOf(p.getId(), user.getId())))
                .toList();
    }

    @Transactional
    public ProjectResponse create(User owner, ProjectRequest request) {
        Project project = Project.builder()
                .name(request.name())
                .description(request.description())
                .owner(owner)
                .build();
        project = projectRepository.save(project);

        ProjectMember membership = ProjectMember.builder()
                .id(new ProjectMemberId(project.getId(), owner.getId()))
                .project(project)
                .user(owner)
                .role(ProjectRole.OWNER)
                .build();
        memberRepository.save(membership);

        return toResponse(project, ProjectRole.OWNER);
    }

    public ProjectResponse get(UUID projectId, User user) {
        Project project = findProject(projectId);
        ProjectRole role = requireMembership(projectId, user.getId());
        return toResponse(project, role);
    }

    @Transactional
    public ProjectResponse update(UUID projectId, User user, ProjectRequest request) {
        Project project = findProject(projectId);
        ProjectRole role = requireMembership(projectId, user.getId());
        if (role != ProjectRole.OWNER) {
            throw new ForbiddenException("Solo el propietario puede editar el proyecto");
        }
        project.setName(request.name());
        project.setDescription(request.description());
        return toResponse(project, role);
    }

    @Transactional
    public void delete(UUID projectId, User user) {
        Project project = findProject(projectId);
        ProjectRole role = requireMembership(projectId, user.getId());
        if (role != ProjectRole.OWNER) {
            throw new ForbiddenException("Solo el propietario puede eliminar el proyecto");
        }
        projectRepository.delete(project);
    }

    @Transactional
    public void addMember(UUID projectId, User currentUser, MemberRequest request) {
        Project project = findProject(projectId);
        ProjectRole role = requireMembership(projectId, currentUser.getId());
        if (role != ProjectRole.OWNER) {
            throw new ForbiddenException("Solo el propietario puede invitar miembros");
        }

        User newMember = userRepository.findByEmail(request.email())
                .orElseThrow(() -> new ResourceNotFoundException("No existe un usuario con ese correo"));

        if (memberRepository.existsByProject_IdAndUser_Id(projectId, newMember.getId())) {
            throw new ConflictException("El usuario ya es miembro del proyecto");
        }

        ProjectMember membership = ProjectMember.builder()
                .id(new ProjectMemberId(project.getId(), newMember.getId()))
                .project(project)
                .user(newMember)
                .role(request.role())
                .build();
        memberRepository.save(membership);
    }

    public Project findProject(UUID projectId) {
        return projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Proyecto no encontrado"));
    }

    public ProjectRole requireMembership(UUID projectId, UUID userId) {
        return memberRepository.findByProject_IdAndUser_Id(projectId, userId)
                .map(ProjectMember::getRole)
                .orElseThrow(() -> new ForbiddenException("No tienes acceso a este proyecto"));
    }

    private ProjectRole roleOf(UUID projectId, UUID userId) {
        return memberRepository.findByProject_IdAndUser_Id(projectId, userId)
                .map(ProjectMember::getRole)
                .orElse(null);
    }

    private ProjectResponse toResponse(Project project, ProjectRole currentUserRole) {
        return new ProjectResponse(
                project.getId(),
                project.getName(),
                project.getDescription(),
                project.getOwner().getId(),
                project.getOwner().getName(),
                currentUserRole,
                project.getCreatedAt()
        );
    }
}
