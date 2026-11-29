package com.ProManage.ProManage.Controller;

import com.ProManage.ProManage.Entity.Workspace;
import com.ProManage.ProManage.Entity.WorkspaceMember;
import com.ProManage.ProManage.Enums.Role;
import com.ProManage.ProManage.Exception.ResourceNotFoundException;
import com.ProManage.ProManage.Repository.WorkspaceMemberRepository;
import com.ProManage.ProManage.Security.CustomUserDetails;
import com.ProManage.ProManage.Security.WorkspaceAuthorizationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/workspaces/{id}/members")
@RequiredArgsConstructor
public class WorkspaceMemberController {

    private final WorkspaceMemberRepository repo;
    private final WorkspaceAuthorizationService authz;

    @GetMapping
    public List<WorkspaceMember> members(
            @PathVariable Long id,
            @AuthenticationPrincipal CustomUserDetails principal
    ) {
        authz.requireMember(id, principal);
        return repo.findByWorkspaceId(id);
    }

    @PutMapping("/{memberId}/role")
    public WorkspaceMember updateMemberRole(
            @PathVariable Long id,
            @PathVariable Long memberId,
            @RequestBody Map<String, String> body,
            @AuthenticationPrincipal CustomUserDetails principal
    ) {
        authz.requireAdmin(id, principal);
        Workspace ws = authz.requireWorkspace(id);

        WorkspaceMember member = repo.findById(memberId)
                .orElseThrow(() -> new ResourceNotFoundException("Workspace member not found"));
        if (!member.getWorkspace().getId().equals(id)) {
            throw new IllegalArgumentException("Member does not belong to this workspace");
        }
        if (ws.getOwner() != null && member.getUser().getId().equals(ws.getOwner().getId())) {
            throw new IllegalArgumentException("Cannot change the workspace owner's role");
        }

        String roleValue = body.get("role");
        if (roleValue == null || roleValue.isBlank()) {
            throw new IllegalArgumentException("Role is required");
        }
        Role newRole = Role.valueOf(roleValue.replace("org:", "").trim().toUpperCase());
        member.setRole(newRole);
        return repo.save(member);
    }

    @DeleteMapping("/{memberId}")
    public ResponseEntity<Map<String, String>> removeMember(
            @PathVariable Long id,
            @PathVariable Long memberId,
            @AuthenticationPrincipal CustomUserDetails principal
    ) {
        authz.requireAdmin(id, principal);
        Workspace ws = authz.requireWorkspace(id);

        WorkspaceMember member = repo.findById(memberId)
                .orElseThrow(() -> new ResourceNotFoundException("Workspace member not found"));
        if (!member.getWorkspace().getId().equals(id)) {
            throw new IllegalArgumentException("Member does not belong to this workspace");
        }
        if (ws.getOwner() != null && member.getUser().getId().equals(ws.getOwner().getId())) {
            throw new IllegalArgumentException("Cannot remove the workspace owner");
        }

        repo.delete(member);
        return ResponseEntity.ok(Map.of("message", "Member removed"));
    }
}
