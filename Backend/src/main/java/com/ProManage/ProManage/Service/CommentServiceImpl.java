package com.ProManage.ProManage.Service;

import com.ProManage.ProManage.Entity.Comment;
import com.ProManage.ProManage.Entity.Task;
import com.ProManage.ProManage.Entity.User;
import com.ProManage.ProManage.Exception.ResourceNotFoundException;
import com.ProManage.ProManage.Repository.CommentRepository;
import com.ProManage.ProManage.Repository.TaskRepository;
import com.ProManage.ProManage.Repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CommentServiceImpl implements CommentService {
    private final CommentRepository commentRepo;
    private final TaskRepository taskRepo;
    private final UserRepository userRepo;

    @Override
    public Comment addComment(long taskId, String content, Long userId) {
        if (content == null || content.isBlank()) {
            throw new IllegalArgumentException("Comment content cannot be empty");
        }
        Task task = taskRepo.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found: " + taskId));
        User user = userRepo.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + userId));

        return commentRepo.save(
                Comment.builder()
                        .content(content.trim())
                        .task(task)
                        .user(user)
                        .build()
        );
    }

    @Override
    public List<Comment> getComments(Long id) {
        return commentRepo.findByTaskId(id);
    }
}
