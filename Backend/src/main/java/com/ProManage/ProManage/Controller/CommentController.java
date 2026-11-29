package com.ProManage.ProManage.Controller;

import com.ProManage.ProManage.Entity.Comment;
import com.ProManage.ProManage.Security.CustomUserDetails;
import com.ProManage.ProManage.Security.WorkspaceAuthorizationService;
import com.ProManage.ProManage.Service.CommentService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/comments")
@RequiredArgsConstructor
public class CommentController {
    private final CommentService commentService;
    private final WorkspaceAuthorizationService authz;

    @PostMapping
    public Comment addComment(
            @AuthenticationPrincipal CustomUserDetails principal,
            @RequestBody Map<String, Object> body
    ) {
        if (body.get("taskId") == null) {
            throw new IllegalArgumentException("taskId is required");
        }
        long taskId = Long.parseLong(body.get("taskId").toString());
        authz.requireTaskMember(taskId, principal);

        String content = body.get("content") != null ? body.get("content").toString() : null;
        return commentService.addComment(taskId, content, principal.getId());
    }

    @GetMapping("/task/{id}")
    public List<Comment> getComments(
            @PathVariable Long id,
            @AuthenticationPrincipal CustomUserDetails principal
    ) {
        authz.requireTaskMember(id, principal);
        return commentService.getComments(id);
    }
}
