package com.taskmanager.project;

import com.taskmanager.common.ForbiddenException;
import com.taskmanager.common.ResourceNotFoundException;
import com.taskmanager.user.User;
import com.taskmanager.user.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProjectServiceTest {

    @Mock
    private ProjectRepository projectRepository;

    @Mock
    private ProjectMemberRepository memberRepository;

    @Mock
    private UserRepository userRepository;

    private ProjectService projectService;

    private User owner;
    private User outsider;
    private Project project;
    private UUID projectId;

    @BeforeEach
    void setUp() {
        projectService = new ProjectService(projectRepository, memberRepository, userRepository);

        owner = User.builder().id(UUID.randomUUID()).name("Owner").email("owner@example.com").build();
        outsider = User.builder().id(UUID.randomUUID()).name("Outsider").email("outsider@example.com").build();
        projectId = UUID.randomUUID();
        project = Project.builder().id(projectId).name("Portafolio").owner(owner).build();
    }

    @Test
    void get_asNonMember_throwsForbidden() {
        when(projectRepository.findById(projectId)).thenReturn(Optional.of(project));
        when(memberRepository.findByProject_IdAndUser_Id(projectId, outsider.getId())).thenReturn(Optional.empty());

        assertThatThrownBy(() -> projectService.get(projectId, outsider))
                .isInstanceOf(ForbiddenException.class);
    }

    @Test
    void get_asMember_returnsProject() {
        ProjectMember membership = ProjectMember.builder()
                .id(new ProjectMemberId(projectId, owner.getId()))
                .project(project)
                .user(owner)
                .role(ProjectRole.OWNER)
                .build();

        when(projectRepository.findById(projectId)).thenReturn(Optional.of(project));
        when(memberRepository.findByProject_IdAndUser_Id(projectId, owner.getId())).thenReturn(Optional.of(membership));

        ProjectResponse response = projectService.get(projectId, owner);

        assertThat(response.id()).isEqualTo(projectId);
        assertThat(response.currentUserRole()).isEqualTo(ProjectRole.OWNER);
    }

    @Test
    void get_unknownProject_throwsNotFound() {
        when(projectRepository.findById(projectId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> projectService.get(projectId, owner))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void update_asMemberNotOwner_throwsForbidden() {
        ProjectMember membership = ProjectMember.builder()
                .id(new ProjectMemberId(projectId, outsider.getId()))
                .project(project)
                .user(outsider)
                .role(ProjectRole.MEMBER)
                .build();

        when(projectRepository.findById(projectId)).thenReturn(Optional.of(project));
        when(memberRepository.findByProject_IdAndUser_Id(projectId, outsider.getId())).thenReturn(Optional.of(membership));

        ProjectRequest request = new ProjectRequest("Nuevo nombre", null);

        assertThatThrownBy(() -> projectService.update(projectId, outsider, request))
                .isInstanceOf(ForbiddenException.class);
    }

    @Test
    void update_asOwner_updatesNameAndDescription() {
        ProjectMember membership = ProjectMember.builder()
                .id(new ProjectMemberId(projectId, owner.getId()))
                .project(project)
                .user(owner)
                .role(ProjectRole.OWNER)
                .build();

        when(projectRepository.findById(projectId)).thenReturn(Optional.of(project));
        when(memberRepository.findByProject_IdAndUser_Id(projectId, owner.getId())).thenReturn(Optional.of(membership));

        ProjectRequest request = new ProjectRequest("Nuevo nombre", "Nueva descripcion");
        ProjectResponse response = projectService.update(projectId, owner, request);

        assertThat(response.name()).isEqualTo("Nuevo nombre");
        assertThat(response.description()).isEqualTo("Nueva descripcion");
    }
}
