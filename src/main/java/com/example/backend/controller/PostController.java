package com.example.backend.controller;

import com.example.backend.dto.request.CommentRequest;
import com.example.backend.dto.request.PostRequest;
import com.example.backend.entity.Comment;
import com.example.backend.entity.Post;
import com.example.backend.service.PostService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/posts")
public class PostController {

    private final PostService postService;

    public PostController(PostService postService) {
        this.postService = postService;
    }

    /**
     * GET /posts — Récupère toutes les publications du fil d'actualité.
     * Accessible à tout utilisateur connecté (étudiant, prof, admin).
     */
    @GetMapping
    public ResponseEntity<List<Post>> getAllPosts() {
        return ResponseEntity.ok(postService.getAllPosts());
    }

    /**
     * POST /posts — Crée une nouvelle publication.
     * Réservé aux PROFESSEURS et ADMINISTRATEURS.
     */
    @PostMapping
    @PreAuthorize("hasAnyRole('PROF', 'ADMIN')")
    public ResponseEntity<?> createPost(@Valid @RequestBody PostRequest request, Authentication authentication) {
        try {
            String userEmail = authentication.getName();
            Post post = postService.createPost(request, userEmail);
            return ResponseEntity.status(HttpStatus.CREATED).body(post);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    /**
     * POST /posts/{id}/comments — Ajoute un commentaire sous une publication.
     */
    @PostMapping("/{id}/comments")
    public ResponseEntity<?> addComment(
            @PathVariable Long id,
            @Valid @RequestBody CommentRequest request,
            Authentication authentication
    ) {
        try {
            String userEmail = authentication.getName();
            Comment comment = postService.addComment(id, request, userEmail);
            return ResponseEntity.status(HttpStatus.CREATED).body(comment);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    /**
     * DELETE /posts/{id} — Supprime une publication.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deletePost(@PathVariable Long id, Authentication authentication) {
        try {
            String userEmail = authentication.getName();
            postService.deletePost(id, userEmail);
            return ResponseEntity.ok("Publication supprimée avec succès.");
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(e.getMessage());
        }
    }

    /**
     * DELETE /posts/comments/{commentId} — Supprime un commentaire.
     */
    @DeleteMapping("/comments/{commentId}")
    public ResponseEntity<?> deleteComment(@PathVariable Long commentId, Authentication authentication) {
        try {
            String userEmail = authentication.getName();
            postService.deleteComment(commentId, userEmail);
            return ResponseEntity.ok("Commentaire supprimé avec succès.");
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(e.getMessage());
        }
    }
}
