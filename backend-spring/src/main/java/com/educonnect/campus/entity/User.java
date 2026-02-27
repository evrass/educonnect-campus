package com.educonnect.campus.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

/**
 * ENTITÉ USER - Utilisateur du système
 *
 * Cette classe représente tous les utilisateurs de la plateforme:
 * - Étudiants
 * - Administrateurs
 * - Personnel universitaire
 *
 * Implémente UserDetails pour l'intégration avec Spring Security
 *
 * @Table: Nom de la table en base de données
 * @EntityListeners: Active l'audit automatique (createdAt, updatedAt)
 * @Data: Génère getters/setters automatiquement (Lombok)
 * @Builder: Permet de créer des objets facilement
 * @NoArgsConstructor: Constructeur sans arguments (requis par JPA)
 * @AllArgsConstructor: Constructeur avec tous les arguments
 */
@Entity
@Table(name = "users")
@EntityListeners(AuditingEntityListener.class)
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class User implements UserDetails {

    /**
     * ID unique de l'utilisateur (auto-généré)
     * @GeneratedValue: PostgreSQL génère automatiquement l'ID
     * @Id: Clé primaire
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Email de l'utilisateur (utilisé pour la connexion)
     * @Column: unique = true -> Pas de doublons
     * @Email: Validation du format email
     * @NotBlank: Ne peut pas être vide
     */
    @Column(unique = true, nullable = false)
    @Email(message = "Email invalide")
    @NotBlank(message = "L'email est obligatoire")
    private String email;

    /**
     * Mot de passe haché (BCrypt)
     * IMPORTANT: Ne jamais stocker en clair!
     * @Size: Au moins 8 caractères
     */
    @Column(nullable = false)
    @NotBlank(message = "Le mot de passe est obligatoire")
    @Size(min = 8, message = "Le mot de passe doit contenir au moins 8 caractères")
    private String password;

    /**
     * Prénom de l'utilisateur
     */
    @Column(nullable = false)
    @NotBlank(message = "Le prénom est obligatoire")
    private String firstName;

    /**
     * Nom de famille de l'utilisateur
     */
    @Column(nullable = false)
    @NotBlank(message = "Le nom est obligatoire")
    private String lastName;

    /**
     * Numéro de téléphone
     */
    @Column
    private String phoneNumber;

    /**
     * Rôle de l'utilisateur
     * @Enumerated: Stocke l'enum comme String en DB
     * Valeurs possibles: STUDENT, ADMIN, STAFF
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role;

    /**
     * Compte activé ou non
     * Par défaut: true
     */
    @Column(nullable = false)
    @Builder.Default
    private Boolean enabled = true;

    /**
     * Compte verrouillé ou non
     * Par défaut: false
     */
    @Column(nullable = false)
    @Builder.Default
    private Boolean accountNonLocked = true;

    /**
     * Email vérifié ou non
     * Par défaut: false (doit confirmer par email)
     */
    @Column(nullable = false)
    @Builder.Default
    private Boolean emailVerified = false;

    /**
     * Token de vérification d'email
     * Généré lors de l'inscription
     */
    @Column
    private String emailVerificationToken;

    /**
     * Date de création (auto-générée)
     * @CreatedDate: Hibernate remplit automatiquement
     */
    @CreatedDate
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    /**
     * Date de dernière modification (auto-générée)
     * @LastModifiedDate: Hibernate met à jour automatiquement
     */
    @LastModifiedDate
    @Column(nullable = false)
    private LocalDateTime updatedAt;

    /**
     * Date de dernière connexion
     */
    @Column
    private LocalDateTime lastLoginAt;

    // ==================== MÉTHODES SPRING SECURITY ====================

    /**
     * Retourne les autorisations de l'utilisateur
     * Utilisé par Spring Security pour les contrôles d'accès
     *
     * @return Liste des rôles (ROLE_STUDENT, ROLE_ADMIN, etc.)
     */
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + role.name()));
    }

    /**
     * Retourne le nom d'utilisateur (l'email dans notre cas)
     * Utilisé par Spring Security pour l'authentification
     */
    @Override
    public String getUsername() {
        return email;
    }

    /**
     * Le compte est-il non expiré?
     * Par défaut: true (pas d'expiration)
     */
    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    /**
     * Le compte est-il non verrouillé?
     * Lecture du champ accountNonLocked
     */
    @Override
    public boolean isAccountNonLocked() {
        return accountNonLocked;
    }

    /**
     * Les credentials sont-ils non expirés?
     * Par défaut: true (pas d'expiration de mot de passe)
     */
    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    /**
     * Le compte est-il activé?
     * Lecture du champ enabled
     */
    @Override
    public boolean isEnabled() {
        return enabled;
    }

    // ==================== MÉTHODES UTILITAIRES ====================

    /**
     * Retourne le nom complet de l'utilisateur
     *
     * @return Prénom + Nom
     */
    public String getFullName() {
        return firstName + " " + lastName;
    }

    /**
     * Vérifie si l'utilisateur est un administrateur
     *
     * @return true si ADMIN, false sinon
     */
    public boolean isAdmin() {
        return role == Role.ADMIN;
    }

    /**
     * Vérifie si l'utilisateur est un étudiant
     *
     * @return true si STUDENT, false sinon
     */
    public boolean isStudent() {
        return role == Role.STUDENT;
    }

    // ==================== ÉNUMÉRATION DES RÔLES ====================

    /**
     * Rôles disponibles dans le système
     */
    public enum Role {
        /**
         * Étudiant - Peut consulter et s'inscrire aux cours
         */
        STUDENT,

        /**
         * Administrateur - Accès complet au système
         */
        ADMIN,

        /**
         * Personnel - Gestion partielle (cours, notes)
         */
        STAFF
    }
}