package com.educonnect.campus.dto.auth;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO AUTHRESPONSE - Réponse d'authentification
 *
 * Renvoyé après une inscription ou connexion réussie.
 * Contient les tokens JWT et les informations de l'utilisateur.
 *
 * Exemple de réponse:
 * {
 *   "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
 *   "refreshToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
 *   "type": "Bearer",
 *   "userId": 1,
 *   "email": "john.doe@example.com",
 *   "firstName": "John",
 *   "lastName": "Doe",
 *   "role": "STUDENT",
 *   "expiresIn": 86400
 * }
 *
 * @author EduConnect Team
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuthResponse {

    /**
     * Token JWT d'accès
     * À inclure dans l'en-tête Authorization de chaque requête:
     * Authorization: Bearer eyJhbGciOiJIUzI1NiIs...
     */
    @JsonProperty("token")
    private String accessToken;

    /**
     * Token de rafraîchissement
     * Utilisé pour obtenir un nouveau token d'accès
     * quand celui-ci expire
     */
    private String refreshToken;

    /**
     * Type de token (toujours "Bearer")
     */
    @Builder.Default
    private String type = "Bearer";

    /**
     * ID de l'utilisateur
     */
    private Long userId;

    /**
     * Email de l'utilisateur
     */
    private String email;

    /**
     * Prénom
     */
    private String firstName;

    /**
     * Nom de famille
     */
    private String lastName;

    /**
     * Rôle de l'utilisateur (STUDENT, ADMIN, STAFF)
     */
    private String role;

    /**
     * Durée de validité du token (en secondes)
     * Par défaut: 86400 (24 heures)
     */
    private Long expiresIn;

    /**
     * Compte vérifié ou non
     */
    private boolean emailVerified;

    /**
     * Message optionnel
     * Exemple: "Inscription réussie! Vérifiez votre email."
     */
    private String message;
}