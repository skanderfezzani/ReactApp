package com.example.backend.service;

import com.example.backend.dto.request.CreateUserRequest;
import com.example.backend.dto.request.UpdateUserRequest;
import com.example.backend.dto.response.UserResponse;
import com.example.backend.entity.*;
import com.example.backend.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * UserService — logique métier liée à la gestion des utilisateurs (CRUD Admin).
 */
@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * Crée un nouveau compte utilisateur (étudiant ou professeur).
     */
    public UserResponse createUser(CreateUserRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Un compte avec cet email existe déjà : " + request.getEmail());
        }

        if (request.getRole() == Role.ADMIN) {
            throw new RuntimeException("Interdit : impossible de créer un compte ADMIN via cette route.");
        }

        String encodedPassword = passwordEncoder.encode(request.getPassword());

        User user;
        if (request.getRole() == Role.STUDENT) {
            user = new Student(request.getFullName(), request.getEmail(), encodedPassword);
        } else if (request.getRole() == Role.PROF) {
            user = new Prof(request.getFullName(), request.getEmail(), encodedPassword);
        } else {
            throw new RuntimeException("Rôle invalide : " + request.getRole());
        }

        User savedUser = userRepository.save(user);
        return mapToUserResponse(savedUser);
    }

    /**
     * Modifie un compte utilisateur existant.
     */
    @Transactional
    public UserResponse updateUser(Long id, UpdateUserRequest request, String adminEmail) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Utilisateur introuvable avec l'identifiant : " + id));

        // Vérifier si l'email a changé et s'il est déjà pris par un autre compte
        if (!user.getEmail().equalsIgnoreCase(request.getEmail()) && userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Cet email est déjà utilisé par un autre utilisateur.");
        }

        // Interdire de transformer un compte en ADMIN via cette interface
        if (request.getRole() == Role.ADMIN && user.getRole() != Role.ADMIN) {
            throw new RuntimeException("Attribution du rôle ADMIN non autorisée.");
        }

        user.setFullName(request.getFullName());
        user.setEmail(request.getEmail());
        user.setRole(request.getRole());

        // Si un nouveau mot de passe est renseigné, le mettre à jour
        if (request.getPassword() != null && !request.getPassword().trim().isEmpty()) {
            user.setPassword(passwordEncoder.encode(request.getPassword().trim()));
        }

        User updatedUser = userRepository.save(user);
        return mapToUserResponse(updatedUser);
    }

    /**
     * Supprime un compte utilisateur.
     */
    @Transactional
    public void deleteUser(Long id, String adminEmail) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Utilisateur introuvable avec l'identifiant : " + id));

        // Empêcher l'administrateur de supprimer son propre compte
        if (user.getEmail().equalsIgnoreCase(adminEmail)) {
            throw new RuntimeException("Opération refusée : vous ne pouvez pas supprimer votre propre compte administrateur.");
        }

        userRepository.delete(user);
    }

    /**
     * Active ou désactive le statut d'un compte utilisateur.
     */
    @Transactional
    public UserResponse toggleUserStatus(Long id, String adminEmail) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Utilisateur introuvable avec l'identifiant : " + id));

        // Empêcher l'administrateur de se désactiver lui-même
        if (user.getEmail().equalsIgnoreCase(adminEmail)) {
            throw new RuntimeException("Opération refusée : vous ne pouvez pas désactiver votre propre compte administrateur.");
        }

        user.setEnabled(!user.isEnabled());
        User updated = userRepository.save(user);
        return mapToUserResponse(updated);
    }

    /**
     * Retourne la liste de tous les utilisateurs.
     */
    public List<UserResponse> getAllUsers() {
        return userRepository.findAll()
                .stream()
                .map(this::mapToUserResponse)
                .collect(Collectors.toList());
    }

    /**
     * Convertit une entité User en UserResponse (DTO).
     */
    private UserResponse mapToUserResponse(User user) {
        String userType;
        if (user instanceof Admin) {
            userType = "Admin";
        } else if (user instanceof Prof) {
            userType = "Prof";
        } else if (user instanceof Student) {
            userType = "Student";
        } else {
            userType = "User";
        }

        return new UserResponse(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getRole().name(),
                userType,
                user.isEnabled()
        );
    }
}
