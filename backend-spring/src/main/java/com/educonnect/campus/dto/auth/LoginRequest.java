package com.educonnect.campus.dto.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO LOGINREQUEST - Connexion d'un utilisateur
 *
 * Utilisé lors de l'authentification.
 *
 * Exemple d'utilisation:
 * POST /api/auth/login
 * {
 *   "email": "john.doe@example.com",
 *   "password": "SecurePass123!"
 * }
 *
 * @author EduConnect Team
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LoginRequest {

    /**
     * Email de l'utilisateur
     */
    @NotBlank(message = "L'email est obligatoire")
    @Email(message = "Format d'email invalide")
    private String email;

    /**
     * Mot de passe
     */
    @NotBlank(message = "Le mot de passe est obligatoire")
    private String password;

    /**
     * Se souvenir de moi (optionnel)
     * Si true, le refresh token aura une durée plus longue
     */
    private boolean rememberMe;
}