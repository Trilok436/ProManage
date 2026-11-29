package com.ProManage.ProManage.Controller;

import com.ProManage.ProManage.Entity.User;
import com.ProManage.ProManage.Entity.Workspace;
import com.ProManage.ProManage.Entity.WorkspaceMember;
import com.ProManage.ProManage.Enums.Role;
import com.ProManage.ProManage.Exception.ResourceNotFoundException;
import com.ProManage.ProManage.Repository.UserRepository;
import com.ProManage.ProManage.Repository.WorkspaceMemberRepository;
import com.ProManage.ProManage.Repository.WorkspaceRepository;
import com.ProManage.ProManage.Security.CustomUserDetails;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/workspaces")
@RequiredArgsConstructor
public class WorkspaceController {
    private final WorkspaceRepository workspaceRepo;
    private final WorkspaceMemberRepository memberRepo;
    private final UserRepository userRepo;

    @PostMapping
    @Transactional
    public Workspace createWorkspace(
            @AuthenticationPrincipal CustomUserDetails principal,
            @RequestBody Map<String, String> body
    ) {
        String name = body.get("name");
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Workspace name is required");
        }

        User user = userRepo.findById(principal.getId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Workspace ws = workspaceRepo.save(
                Workspace.builder()
                        .name(name.trim())
                        .owner(user)
                        .build()
        );

        memberRepo.save(
                WorkspaceMember.builder()
                        .workspace(ws)
                        .user(user)
                        .role(Role.ADMIN)
                        .build()
        );

        return ws;
    }

    @GetMapping
    public List<Workspace> myWorkspaces(@AuthenticationPrincipal CustomUserDetails principal) {
        User user = userRepo.findById(principal.getId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return memberRepo.findByUser(user)
                .stream()
                .map(WorkspaceMember::getWorkspace)
                .toList();
    }
}
