package com.ProManage.ProManage.Controller;

import com.ProManage.ProManage.Dto.AuthDtos;
import com.ProManage.ProManage.Entity.User;
import com.ProManage.ProManage.Repository.UserRepository;
import com.ProManage.ProManage.Security.CustomUserDetails;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserRepository userRepository;

    @GetMapping("/me")
    public AuthDtos.UserResponse getCurrentUser(@AuthenticationPrincipal CustomUserDetails principal) {
        return AuthDtos.UserResponse.from(principal.getUser());
    }

    @PutMapping("/me")
    public ResponseEntity<?> updateCurrentUser(
            @AuthenticationPrincipal CustomUserDetails principal,
            @RequestBody Map<String, String> body
    ) {
        User user = userRepository.findById(principal.getId())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        if (body.containsKey("name") && body.get("name") != null && !body.get("name").isBlank()) {
            user.setName(body.get("name").trim());
        }
        if (body.containsKey("avatarUrl")) {
            user.setAvatarUrl(body.get("avatarUrl"));
        }

        User saved = userRepository.save(user);
        return ResponseEntity.ok(AuthDtos.UserResponse.from(saved));
    }
}
