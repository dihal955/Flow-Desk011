package com.jira.demo.Service;

import com.jira.demo.dto.CommentRequest;
import com.jira.demo.dto.CommentResponse;
import com.jira.demo.entity.Comment;
import com.jira.demo.entity.Task;
import com.jira.demo.entity.User;
import com.jira.demo.exception.ResourceNotFoundException;
import com.jira.demo.repository.CommentRepository;
import com.jira.demo.repository.TaskRepository;
import com.jira.demo.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CommentService {

    private final CommentRepository commentRepository;
    private final TaskRepository taskRepository;
    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public List<CommentResponse> listByTask(Long taskId) {
        if (!taskRepository.existsById(taskId)) {
            throw new ResourceNotFoundException("Task not found: " + taskId);
        }
        return commentRepository.findByTaskIdOrderByCreatedAtAsc(taskId).stream()
                .map(CommentResponse::from)
                .toList();
    }

    @Transactional
    public CommentResponse create(Long taskId, CommentRequest request, String authorEmail) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found: " + taskId));
        User author = userRepository.findByEmail(authorEmail)
                .orElseThrow(() -> new IllegalStateException("Authenticated user not found"));

        Comment comment = new Comment();
        comment.setTask(task);
        comment.setAuthor(author);
        comment.setBody(request.body());
        return CommentResponse.from(commentRepository.save(comment));
    }

    @Transactional
    public void delete(Long commentId) {
        if (!commentRepository.existsById(commentId)) {
            throw new ResourceNotFoundException("Comment not found: " + commentId);
        }
        commentRepository.deleteById(commentId);
    }
}