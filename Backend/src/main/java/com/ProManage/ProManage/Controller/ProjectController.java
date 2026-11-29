package com.ProManage.ProManage.Controller;

import com.ProManage.ProManage.Entity.Project;
import com.ProManage.ProManage.Entity.Workspace;
import com.ProManage.ProManage.Enums.Priority;
import com.ProManage.ProManage.Enums.ProjectStatus;
import com.ProManage.ProManage.Repository.ProjectRepository;
import com.ProManage.ProManage.Security.CustomUserDetails;
import com.ProManage.ProManage.Security.WorkspaceAuthorizationService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/projects")
@RequiredArgsConstructor
public class ProjectController {
    private final ProjectRepository projectRepo;
    private final WorkspaceAuthorizationService authz;

    @PostMapping
    public Project createProject(
            @RequestBody Map<String, Object> body,
            @AuthenticationPrincipal CustomUserDetails principal
    ) {
        Object wsIdObj = body.get("workspaceId");
        if (wsIdObj == null) {
            throw new IllegalArgumentException("workspaceId is required");
        }
        Long workspaceId = Long.parseLong(wsIdObj.toString());
        authz.requireAdmin(workspaceId, principal);
        Workspace ws = authz.requireWorkspace(workspaceId);

        String name = body.get("name") != null ? body.get("name").toString().trim() : null;
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Project name is required");
        }

        String description = body.get("description") != null ? body.get("description").toString() : null;

        ProjectStatus status = ProjectStatus.PLANNING;
        if (body.get("status") != null && !body.get("status").toString().isBlank()) {
            status = ProjectStatus.valueOf(body.get("status").toString().trim().toUpperCase());
        }

        Priority priority = Priority.MEDIUM;
        if (body.get("priority") != null && !body.get("priority").toString().isBlank()) {
            priority = Priority.valueOf(body.get("priority").toString().trim().toUpperCase());
        }

        Integer progress = 0;
        if (body.get("progress") != null && !body.get("progress").toString().isBlank()) {
            progress = Integer.parseInt(body.get("progress").toString());
        }

        LocalDate startDate = parseDate(body.get("startDate"));
        LocalDate endDate = parseDate(body.get("endDate"));

        return projectRepo.save(Project.builder()
                .name(name)
                .description(description)
                .workspace(ws)
                .status(status)
                .priority(priority)
                .progress(progress)
                .startDate(startDate)
                .endDate(endDate)
                .build());
    }

    @PutMapping("/{id}")
    public Project updateProject(
            @PathVariable Long id,
            @RequestBody Project details,
            @AuthenticationPrincipal CustomUserDetails principal
    ) {
        Project project = authz.requireProjectAdmin(id, principal);

        if (details.getName() != null && !details.getName().isBlank()) {
            project.setName(details.getName().trim());
        }
        project.setDescription(details.getDescription());
        if (details.getStatus() != null) {
            project.setStatus(details.getStatus());
        }
        if (details.getPriority() != null) {
            project.setPriority(details.getPriority());
        }
        if (details.getProgress() != null) {
            project.setProgress(details.getProgress());
        }
        project.setStartDate(details.getStartDate());
        project.setEndDate(details.getEndDate());

        return projectRepo.save(project);
    }

    @GetMapping("/workspace/{id}")
    public List<Project> getProjects(
            @PathVariable Long id,
            @AuthenticationPrincipal CustomUserDetails principal
    ) {
        authz.requireMember(id, principal);
        return projectRepo.findByWorkspaceId(id);
    }

    @GetMapping("/{id}")
    public Project getProject(
            @PathVariable Long id,
            @AuthenticationPrincipal CustomUserDetails principal
    ) {
        return authz.requireProjectMember(id, principal);
    }

    private LocalDate parseDate(Object value) {
        if (value == null) {
            return null;
        }
        String str = value.toString().trim();
        return str.isEmpty() ? null : LocalDate.parse(str);
    }
}
