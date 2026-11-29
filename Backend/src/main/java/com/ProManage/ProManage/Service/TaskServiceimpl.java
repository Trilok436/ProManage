package com.ProManage.ProManage.Service;

import com.ProManage.ProManage.Entity.Project;
import com.ProManage.ProManage.Entity.Task;
import com.ProManage.ProManage.Entity.TaskRequest;
import com.ProManage.ProManage.Entity.User;
import com.ProManage.ProManage.Enums.Priority;
import com.ProManage.ProManage.Enums.TaskStatus;
import com.ProManage.ProManage.Enums.TaskType;
import com.ProManage.ProManage.Exception.ResourceNotFoundException;
import com.ProManage.ProManage.Repository.ProjectRepository;
import com.ProManage.ProManage.Repository.TaskRepository;
import com.ProManage.ProManage.Repository.UserRepository;
import com.ProManage.ProManage.Repository.WorkspaceMemberRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class TaskServiceimpl implements TaskService {
    private final TaskRepository taskRepo;
    private final ProjectRepository projectRepo;
    private final UserRepository userRepo;
    private final WorkspaceMemberRepository memberRepo;
    private final InngestService inngestService;

    @Override
    public Task createTask(TaskRequest req) {
        if (req.getProjectId() == null) {
            throw new IllegalArgumentException("projectId is required");
        }
        if (req.getTitle() == null || req.getTitle().isBlank()) {
            throw new IllegalArgumentException("Task title is required");
        }

        Project project = projectRepo.findById(req.getProjectId())
                .orElseThrow(() -> new ResourceNotFoundException("Project not found: " + req.getProjectId()));

        User assignee = null;
        if (req.getAssigneeId() != null) {
            assignee = userRepo.findById(req.getAssigneeId())
                    .orElseThrow(() -> new ResourceNotFoundException("Assignee not found: " + req.getAssigneeId()));
            Long workspaceId = project.getWorkspace().getId();
            boolean isMember = memberRepo.existsByWorkspaceIdAndUserId(workspaceId, assignee.getId())
                    || (project.getWorkspace().getOwner() != null
                    && project.getWorkspace().getOwner().getId().equals(assignee.getId()));
            if (!isMember) {
                throw new IllegalArgumentException("Assignee must be a member of the project's workspace");
            }
        }

        TaskStatus status = req.getStatus() != null && !req.getStatus().isBlank()
                ? TaskStatus.valueOf(req.getStatus().trim().toUpperCase())
                : TaskStatus.TODO;
        Priority priority = req.getPriority() != null && !req.getPriority().isBlank()
                ? Priority.valueOf(req.getPriority().trim().toUpperCase())
                : Priority.MEDIUM;
        TaskType type = req.getType() != null && !req.getType().isBlank()
                ? TaskType.valueOf(req.getType().trim().toUpperCase())
                : TaskType.TASK;

        Task task = taskRepo.save(
                Task.builder()
                        .title(req.getTitle().trim())
                        .description(req.getDescription())
                        .project(project)
                        .assignee(assignee)
                        .status(status)
                        .priority(priority)
                        .type(type)
                        .dueDate(req.getDueDate())
                        .build()
        );

        if (assignee != null && assignee.getEmail() != null) {
            inngestService.sendEvent("task/assigned",
                    Map.of(
                            "title", task.getTitle(),
                            "email", assignee.getEmail()
                    )
            );
        }

        return task;
    }

    @Override
    public List<Task> getTasksByProject(Long projectId) {
        return taskRepo.findByProjectId(projectId);
    }

    @Override
    public Task updateTaskStatus(Long taskId, String status) {
        if (status == null || status.isBlank()) {
            throw new IllegalArgumentException("Task status is required");
        }
        Task task = taskRepo.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found: " + taskId));
        task.setStatus(TaskStatus.valueOf(status.trim().toUpperCase()));
        return taskRepo.save(task);
    }

    @Override
    public List<Task> taskService(Long workspaceId) {
        return taskRepo.findByWorkspaceId(workspaceId);
    }

    @Override
    public void deleteTask(Long id) {
        if (!taskRepo.existsById(id)) {
            throw new ResourceNotFoundException("Task not found with id: " + id);
        }
        taskRepo.deleteById(id);
    }
}
