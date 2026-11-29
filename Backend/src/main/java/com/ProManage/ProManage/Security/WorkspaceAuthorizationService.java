package com.ProManage.ProManage.Security;

import com.ProManage.ProManage.Entity.Project;
import com.ProManage.ProManage.Entity.Task;
import com.ProManage.ProManage.Entity.Workspace;
import com.ProManage.ProManage.Entity.WorkspaceMember;
import com.ProManage.ProManage.Enums.Role;
import com.ProManage.ProManage.Enums.SystemRole;
import com.ProManage.ProManage.Exception.ResourceNotFoundException;
import com.ProManage.ProManage.Repository.ProjectRepository;
import com.ProManage.ProManage.Repository.TaskRepository;
import com.ProManage.ProManage.Repository.WorkspaceMemberRepository;
import com.ProManage.ProManage.Repository.WorkspaceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

@Service("authz")
@RequiredArgsConstructor
public class WorkspaceAuthorizationService {

    private final WorkspaceRepository workspaceRepo;
    private final WorkspaceMemberRepository memberRepo;
    private final ProjectRepository projectRepo;
    private final TaskRepository taskRepo;

    public Workspace requireWorkspace(Long workspaceId) {
        return workspaceRepo.findById(workspaceId)
                .orElseThrow(() -> new ResourceNotFoundException("Workspace not found: " + workspaceId));
    }

    public Project requireProject(Long projectId) {
        return projectRepo.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found: " + projectId));
    }

    public Task requireTask(Long taskId) {
        return taskRepo.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found: " + taskId));
    }

    public void requireMember(Long workspaceId, CustomUserDetails principal) {
        if (principal == null) {
            throw new AccessDeniedException("Authentication required");
        }
        Workspace ws = requireWorkspace(workspaceId);
        if (isSystemAdmin(principal) || isOwner(ws, principal)) {
            return;
        }
        if (!memberRepo.existsByWorkspaceIdAndUserId(workspaceId, principal.getId())) {
            throw new AccessDeniedException("You are not a member of this workspace");
        }
    }

    public void requireAdmin(Long workspaceId, CustomUserDetails principal) {
        if (principal == null) {
            throw new AccessDeniedException("Authentication required");
        }
        Workspace ws = requireWorkspace(workspaceId);
        if (isSystemAdmin(principal) || isOwner(ws, principal)) {
            return;
        }
        WorkspaceMember member = memberRepo.findByWorkspaceIdAndUserId(workspaceId, principal.getId())
                .orElseThrow(() -> new AccessDeniedException("You are not a member of this workspace"));
        if (member.getRole() != Role.ADMIN) {
            throw new AccessDeniedException("Only workspace admins can perform this action");
        }
    }

    public Project requireProjectMember(Long projectId, CustomUserDetails principal) {
        Project project = requireProject(projectId);
        requireMember(project.getWorkspace().getId(), principal);
        return project;
    }

    public Project requireProjectAdmin(Long projectId, CustomUserDetails principal) {
        Project project = requireProject(projectId);
        requireAdmin(project.getWorkspace().getId(), principal);
        return project;
    }

    public Task requireTaskMember(Long taskId, CustomUserDetails principal) {
        Task task = requireTask(taskId);
        requireMember(task.getProject().getWorkspace().getId(), principal);
        return task;
    }

    public Task requireTaskAdmin(Long taskId, CustomUserDetails principal) {
        Task task = requireTask(taskId);
        requireAdmin(task.getProject().getWorkspace().getId(), principal);
        return task;
    }

    private boolean isSystemAdmin(CustomUserDetails principal) {
        return principal.getUser().getRole() == SystemRole.ADMIN;
    }

    private boolean isOwner(Workspace ws, CustomUserDetails principal) {
        return ws.getOwner() != null && ws.getOwner().getId().equals(principal.getId());
    }
}
