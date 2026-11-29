package com.ProManage.ProManage.Controller;

import com.ProManage.ProManage.Entity.Task;
import com.ProManage.ProManage.Entity.TaskRequest;
import com.ProManage.ProManage.Security.CustomUserDetails;
import com.ProManage.ProManage.Security.WorkspaceAuthorizationService;
import com.ProManage.ProManage.Service.TaskService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/tasks")
@RequiredArgsConstructor
public class TaskController {
    private final TaskService taskService;
    private final WorkspaceAuthorizationService authz;

    @PostMapping
    public Task createTask(
            @RequestBody TaskRequest req,
            @AuthenticationPrincipal CustomUserDetails principal
    ) {
        authz.requireProjectMember(req.getProjectId(), principal);
        return taskService.createTask(req);
    }

    @GetMapping("/project/{id}")
    public List<Task> getTasks(
            @PathVariable Long id,
            @AuthenticationPrincipal CustomUserDetails principal
    ) {
        authz.requireProjectMember(id, principal);
        return taskService.getTasksByProject(id);
    }

    @PutMapping("/{id}/status")
    public Task updateStatus(
            @PathVariable Long id,
            @RequestBody Map<String, String> body,
            @AuthenticationPrincipal CustomUserDetails principal
    ) {
        authz.requireTaskMember(id, principal);
        return taskService.updateTaskStatus(id, body.get("status"));
    }

    @GetMapping("/workspace/{id}")
    public List<Task> getTasksByWorkspace(
            @PathVariable Long id,
            @AuthenticationPrincipal CustomUserDetails principal
    ) {
        authz.requireMember(id, principal);
        return taskService.taskService(id);
    }

    @DeleteMapping("/{id}")
    public void deleteTask(
            @PathVariable Long id,
            @AuthenticationPrincipal CustomUserDetails principal
    ) {
        authz.requireTaskAdmin(id, principal);
        taskService.deleteTask(id);
    }
}
