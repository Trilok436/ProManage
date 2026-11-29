package com.ProManage.ProManage.Controller;

import com.ProManage.ProManage.Entity.WorkspaceInvitation;
import com.ProManage.ProManage.Enums.InvitaionStatus;
import com.ProManage.ProManage.Security.CustomUserDetails;
import com.ProManage.ProManage.Security.WorkspaceAuthorizationService;
import com.ProManage.ProManage.Service.InngestService;
import com.ProManage.ProManage.Service.WorkspaceInviteService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/workspaces")
@RequiredArgsConstructor
public class WorkspaceInviteController {
    private final WorkspaceInviteService service;
    private final InngestService inngestService;
    private final WorkspaceAuthorizationService authz;

    @PostMapping("/{id}/invite")
    public ResponseEntity<Map<String, Object>> invite(
            @PathVariable Long id,
            @RequestBody Map<String, String> body,
            @AuthenticationPrincipal CustomUserDetails principal
    ) {
        authz.requireAdmin(id, principal);

        String email = body.get("email");
        String role = body.get("role");

        WorkspaceInvitation invitation = service.invite(id, email, role);

        inngestService.sendEvent(
                "workspace/invite",
                Map.of(
                        "inviteId", invitation.getId(),
                        "email", invitation.getEmail(),
                        "workspaceId", id
                )
        );

        return ResponseEntity.ok(Map.of(
                "message", "Invitation sent",
                "inviteId", invitation.getId()
        ));
    }

    @PostMapping("/invites/{inviteId}/accept")
    public ResponseEntity<Map<String, String>> acceptInvite(
            @PathVariable Long inviteId,
            @AuthenticationPrincipal CustomUserDetails principal
    ) {
        WorkspaceInvitation invite = service.getInviteById(inviteId);

        if (invite.getStatus() == InvitaionStatus.ACCEPTED) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "Invitation already used."));
        }

        service.completeInvitation(invite, principal.getId());
        return ResponseEntity.ok(Map.of("message", "Joined workspace successfully"));
    }
}
