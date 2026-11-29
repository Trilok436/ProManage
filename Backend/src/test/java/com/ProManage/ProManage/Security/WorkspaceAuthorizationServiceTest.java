package com.ProManage.ProManage.Security;

import com.ProManage.ProManage.Entity.User;
import com.ProManage.ProManage.Entity.Workspace;
import com.ProManage.ProManage.Entity.WorkspaceMember;
import com.ProManage.ProManage.Enums.Role;
import com.ProManage.ProManage.Enums.SystemRole;
import com.ProManage.ProManage.Repository.ProjectRepository;
import com.ProManage.ProManage.Repository.TaskRepository;
import com.ProManage.ProManage.Repository.WorkspaceMemberRepository;
import com.ProManage.ProManage.Repository.WorkspaceRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class WorkspaceAuthorizationServiceTest {

    @Mock
    private WorkspaceRepository workspaceRepo;
    @Mock
    private WorkspaceMemberRepository memberRepo;
    @Mock
    private ProjectRepository projectRepo;
    @Mock
    private TaskRepository taskRepo;

    private WorkspaceAuthorizationService authz;

    @BeforeEach
    void setUp() {
        authz = new WorkspaceAuthorizationService(workspaceRepo, memberRepo, projectRepo, taskRepo);
    }

    @Test
    void nonMemberIsDeniedWorkspaceAccess() {
        User owner = User.builder().id(1L).email("owner@example.com").role(SystemRole.USER).build();
        User outsider = User.builder().id(2L).email("outsider@example.com").role(SystemRole.USER).build();
        Workspace ws = Workspace.builder().id(10L).name("Team A").owner(owner).build();

        when(workspaceRepo.findById(10L)).thenReturn(Optional.of(ws));
        when(memberRepo.existsByWorkspaceIdAndUserId(10L, 2L)).thenReturn(false);

        CustomUserDetails principal = new CustomUserDetails(outsider);
        assertThrows(AccessDeniedException.class, () -> authz.requireMember(10L, principal));
    }

    @Test
    void memberAllowedReadButDeniedAdminAction() {
        User owner = User.builder().id(1L).email("owner@example.com").role(SystemRole.USER).build();
        User memberUser = User.builder().id(2L).email("member@example.com").role(SystemRole.USER).build();
        Workspace ws = Workspace.builder().id(10L).name("Team A").owner(owner).build();
        WorkspaceMember membership = WorkspaceMember.builder()
                .id(100L)
                .workspace(ws)
                .user(memberUser)
                .role(Role.MEMBER)
                .build();

        when(workspaceRepo.findById(10L)).thenReturn(Optional.of(ws));
        when(memberRepo.existsByWorkspaceIdAndUserId(10L, 2L)).thenReturn(true);
        when(memberRepo.findByWorkspaceIdAndUserId(10L, 2L)).thenReturn(Optional.of(membership));

        CustomUserDetails principal = new CustomUserDetails(memberUser);
        assertDoesNotThrow(() -> authz.requireMember(10L, principal));
        assertThrows(AccessDeniedException.class, () -> authz.requireAdmin(10L, principal));
    }

    @Test
    void workspaceAdminAllowedAdminAction() {
        User owner = User.builder().id(1L).email("owner@example.com").role(SystemRole.USER).build();
        User adminUser = User.builder().id(3L).email("admin@example.com").role(SystemRole.USER).build();
        Workspace ws = Workspace.builder().id(10L).name("Team A").owner(owner).build();
        WorkspaceMember membership = WorkspaceMember.builder()
                .id(101L)
                .workspace(ws)
                .user(adminUser)
                .role(Role.ADMIN)
                .build();

        when(workspaceRepo.findById(10L)).thenReturn(Optional.of(ws));
        when(memberRepo.findByWorkspaceIdAndUserId(10L, 3L)).thenReturn(Optional.of(membership));

        CustomUserDetails principal = new CustomUserDetails(adminUser);
        assertDoesNotThrow(() -> authz.requireAdmin(10L, principal));
    }
}
