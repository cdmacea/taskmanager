package com.taskmanager.project;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface ProjectMemberRepository extends JpaRepository<ProjectMember, ProjectMemberId> {
    Optional<ProjectMember> findByProject_IdAndUser_Id(UUID projectId, UUID userId);
    boolean existsByProject_IdAndUser_Id(UUID projectId, UUID userId);
}
