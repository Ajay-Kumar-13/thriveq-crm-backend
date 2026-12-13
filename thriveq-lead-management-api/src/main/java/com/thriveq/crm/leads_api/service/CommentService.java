package com.thriveq.crm.leads_api.service;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.thriveq.crm.leads_api.dto.CommentsResponse;
import com.thriveq.crm.leads_api.dto.CreateCommentRequest;
import com.thriveq.crm.leads_api.exception.ApplicationException;
import com.thriveq.crm.leads_api.exception.ErrorCode;
import com.thriveq.crm.leads_api.model.Comment;
import com.thriveq.crm.leads_api.repository.CommentRepository;

import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

@Service 
@RequiredArgsConstructor 
public class CommentService {
    private final CommentRepository commentRepository;

    public Mono<List<CommentsResponse>> getCommentsByLeadId(UUID leadId) {
        return commentRepository.findByLeadId(leadId)
        .onErrorMap(ex -> new ApplicationException(ErrorCode.INTERNAL_SERVER_ERROR, "Failed to fetch comments with lead id: "+leadId, ex))
        .map(comment -> new CommentsResponse(comment.getId(), comment.getLeadId(), comment.getAuthorId(), comment.getContent(), String.valueOf(comment.getCreatedAt())))
        .collectList();
    }

    public Mono<CommentsResponse> addCommentForLead(UUID leadId, CreateCommentRequest req) {
        Comment newComment = new Comment();
        newComment.setLeadId(leadId);
        newComment.setContent(req.comment());
        newComment.setAuthorId(req.authorId());
        return commentRepository.save(newComment)
            .flatMap(comment -> commentRepository.findById(comment.getId()))
            .onErrorMap(ex -> new ApplicationException(ErrorCode.INTERNAL_SERVER_ERROR, "Failed to fetch comments with lead id: "+leadId, ex))
            .map(comment -> new CommentsResponse(comment.getId(), comment.getLeadId(), comment.getAuthorId(), comment.getContent(), String.valueOf(comment.getCreatedAt())));
    }
}
