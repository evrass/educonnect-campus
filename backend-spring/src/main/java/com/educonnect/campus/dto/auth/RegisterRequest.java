package com.educonnect.campus.dto.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO REGISTERREQUEST - Inscription d'un nouvel utilisateur
 *
 * Utilisé lors de la création d'un compte étudiant.
 * Contient toutes les informations nécessaires pour créer
 * un User et un Student.
 *
 * Exemple d'utilisation:
 * POST /api/auth/register
 * {
 *   "email": "john.doe@example.com",
 *   "password": "SecurePass123!",
 *   "confirmPassword": "SecurePass123!",
 *   "firstName": "John",
 *   "lastName": "Doe",
 *   "phoneNumber": "+221771234567"
 * }
 *
 * @author EduConnect Team
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RegisterRequest {

    /**
     * Adresse email (sera utilisée comme username)
     */
    @NotBlank(message = "L'email est obligatoire")
    @Email(message = "Format d'email invalide")
    @Size(max = 255, message = "L'email ne peut pas dépasser 255 caractères")
    private String email;

    /**
     * Mot de passe
     * Doit contenir:
     * - Au moins 8 caractères
     * - Au moins une majuscule
     * - Au moins une minuscule
     * - Au moins un chiffre
     */
    @NotBlank(message = "Le mot de passe est obligatoire")
    @Size(min = 8, max = 100, message = "Le mot de passe doit contenir entre 8 et 100 caractères")
    @Pattern(
            regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d).*$",
            message = "Le mot de passe doit contenir au moins une majuscule, une minuscule et un chiffre"
    )
    private String password;

    /**
     * Confirmation du mot de passe
     * Doit être identique à 'password'
     */
    @NotBlank(message = "La confirmation du mot de passe est obligatoire")
    private String confirmPassword;

    /**
     * Prénom
     */
    @NotBlank(message = "Le prénom est obligatoire")
    @Size(min = 2, max = 50, message = "Le prénom doit contenir entre 2 et 50 caractères")
    private String firstName;

    /**
     * Nom de famille
     */
    @NotBlank(message = "Le nom est obligatoire")
    @Size(min = 2, max = 50, message = "Le nom doit contenir entre 2 et 50 caractères")
    private String lastName;

    /**
     * Numéro de téléphone
     * Format international recommandé: +221771234567
     */
    @Pattern(
            regexp = "^\\+?[1-9]\\d{1,14}$",
            message = "Format de numéro de téléphone invalide (utilisez le format international)"
    )
    private String phoneNumber;

    /**
     * Vérifie si les mots de passe correspondent
     *
     * @return true si identiques
     */
    public boolean isPasswordMatching() {
        return password != null && password.equals(confirmPassword);
    }
}