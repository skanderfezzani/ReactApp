package com.example.backend.service;

import com.example.backend.dto.request.CommentRequest;
import com.example.backend.dto.request.PostRequest;
import com.example.backend.entity.Comment;
import com.example.backend.entity.Post;
import com.example.backend.entity.User;
import com.example.backend.repository.CommentRepository;
import com.example.backend.repository.PostRepository;
import com.example.backend.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class PostService {

    private final PostRepository postRepository;
    private final CommentRepository commentRepository;
    private final UserRepository userRepository;

    public PostService(PostRepository postRepository, CommentRepository commentRepository, UserRepository userRepository) {
        this.postRepository = postRepository;
        this.commentRepository = commentRepository;
        this.userRepository = userRepository;
    }

    /**
     * Récupère la liste de toutes les publications
     */
    public List<Post> getAllPosts() {
        return postRepository.findAllByOrderByCreatedAtDesc();
    }

    /**
     * Crée une nouvelle publication
     */
    @Transactional
    public Post createPost(PostRequest request, String userEmail) {
        User author = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé : " + userEmail));

        Post post = new Post();
        post.setTitle(request.getTitle());
        post.setContent(request.getContent());
        post.setCategory(request.getCategory());
        post.setAuthor(author);

        return postRepository.save(post);
    }

    /**
     * Ajoute un commentaire à une publication existante
     */
    @Transactional
    public Comment addComment(Long postId, CommentRequest request, String userEmail) {
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new RuntimeException("Publication non trouvée avec l'id : " + postId));

        User author = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé : " + userEmail));

        Comment comment = new Comment();
        comment.setContent(request.getContent());
        comment.setPost(post);
        comment.setAuthor(author);

        return commentRepository.save(comment);
    }

    /**
     * Supprime une publication.
     * Accessible uniquement par l'auteur de la publication ou par un administrateur.
     */
    @Transactional
    public void deletePost(Long postId, String userEmail) {
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new RuntimeException("Publication non trouvée : " + postId));

        User currentUser = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé : " + userEmail));

        // Règle d'autorisation : auteur ou ADMIN
        if (!post.getAuthor().getId().equals(currentUser.getId()) && currentUser.getRole() != com.example.backend.entity.Role.ADMIN) {
            throw new RuntimeException("Accès refusé : vous n'avez pas l'autorisation de supprimer cette publication.");
        }

        postRepository.delete(post);
    }

    /**
     * Supprime un commentaire.
     * Accessible uniquement par l'auteur du commentaire ou par un administrateur.
     */
    @Transactional
    public void deleteComment(Long commentId, String userEmail) {
        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new RuntimeException("Commentaire non trouvé : " + commentId));

        User currentUser = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé : " + userEmail));

        // Règle d'autorisation : auteur ou ADMIN
        if (!comment.getAuthor().getId().equals(currentUser.getId()) && currentUser.getRole() != com.example.backend.entity.Role.ADMIN) {
            throw new RuntimeException("Accès refusé : vous n'avez pas l'autorisation de supprimer ce commentaire.");
        }

        commentRepository.delete(comment);
    }
}
