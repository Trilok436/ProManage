package com.ProManage.ProManage.Service;

import com.ProManage.ProManage.Entity.Comment;

import java.util.List;

public interface CommentService {
    Comment addComment(long taskId, String content, Long userId);

    List<Comment> getComments(Long id);
}
