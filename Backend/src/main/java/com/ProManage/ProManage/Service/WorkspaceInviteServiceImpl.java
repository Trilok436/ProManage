package com.ProManage.ProManage.Service;

import com.ProManage.ProManage.Entity.User;
import com.ProManage.ProManage.Entity.Workspace;
import com.ProManage.ProManage.Entity.WorkspaceInvitation;
import com.ProManage.ProManage.Entity.WorkspaceMember;
import com.ProManage.ProManage.Enums.InvitaionStatus;
import com.ProManage.ProManage.Enums.Role;
import com.ProManage.ProManage.Exception.ResourceNotFoundException;
import com.ProManage.ProManage.Repository.UserRepository;
import com.ProManage.ProManage.Repository.WorkspaceInvitaionRepository;
import com.ProManage.ProManage.Repository.WorkspaceMemberRepository;
import com.ProManage.ProManage.Repository.WorkspaceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class WorkspaceInviteServiceImpl implements WorkspaceInviteService {

    private final WorkspaceRepository workspaceRepo;
    private final WorkspaceInvitaionRepository inviteRepo;
    private final WorkspaceMemberRepository memberRepo;
    private final UserRepository userRepo;

    @Override
    public WorkspaceInvitation invite(Long workspaceId, String email, String role) {
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Email is required");
        }
        String normalizedEmail = email.trim().toLowerCase();

        Role parsedRole = parseRole(role);

        Workspace workspace = workspaceRepo.findById(workspaceId)
                .orElseThrow(() -> new ResourceNotFoundException("Workspace not found: " + workspaceId));

        WorkspaceInvitation invitation = WorkspaceInvitation.builder()
                .email(normalizedEmail)
                .role(parsedRole.name())
                .workspace(workspace)
                .status(InvitaionStatus.PENDING)
                .build();

        return inviteRepo.save(invitation);
    }

    @Override
    public WorkspaceInvitation getInviteById(Long inviteId) {
        return inviteRepo.findById(inviteId)
                .orElseThrow(() -> new ResourceNotFoundException("Invitation not found for id: " + inviteId));
    }

    @Override
    @Transactional
    public void completeInvitation(WorkspaceInvitation invite, Long userId) {
        User user = userRepo.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        if (!invite.getEmail().equalsIgnoreCase(user.getEmail())) {
            throw new AccessDeniedException("This invitation was intended for " + invite.getEmail());
        }

        if (!memberRepo.existsByWorkspaceIdAndUserId(invite.getWorkspace().getId(), user.getId())) {
            Role roleEnum = parseRole(invite.getRole());

            WorkspaceMember membership = WorkspaceMember.builder()
                    .workspace(invite.getWorkspace())
                    .user(user)
                    .role(roleEnum)
                    .build();

            memberRepo.save(membership);
        }

        invite.setStatus(InvitaionStatus.ACCEPTED);
        inviteRepo.save(invite);
    }

    private Role parseRole(String role) {
        if (role == null || role.isBlank()) {
            return Role.MEMBER;
        }
        String cleaned = role.replace("org:", "").trim().toUpperCase();
        try {
            return Role.valueOf(cleaned);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid workspace role: " + role);
        }
    }
}
