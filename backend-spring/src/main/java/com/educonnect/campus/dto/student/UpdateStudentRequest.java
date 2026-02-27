package com.educonnect.campus.dto.student;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

/**
 * DTO UPDATESTUDENTREQUEST - Modifier un profil étudiant
 *
 * Tous les champs sont optionnels.
 * Seuls les champs fournis seront mis à jour.
 *
 * Exemple d'utilisation:
 * PUT /api/students/{id}
 * {
 *   "city": "Saint-Louis",
 *   "address": "Nouvelle adresse",
 *   "currentYear": 2,
 *   "phoneNumber": "+221771234569"
 * }
 *
 * @author EduConnect Team
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateStudentRequest {

    // ==================== INFORMATIONS PERSONNELLES ====================

    @Size(min = 2, max = 100, message = "La ville doit contenir entre 2 et 100 caractères")
    private String city;

    @Size(max = 500, message = "L'adresse ne peut pas dépasser 500 caractères")
    private String address;

    @Size(max = 20, message = "Le code postal ne peut pas dépasser 20 caractères")
    private String postalCode;

    @Pattern(
            regexp = "^\\+?[1-9]\\d{1,14}$",
            message = "Format de numéro de téléphone invalide"
    )
    private String phoneNumber;

    // ==================== DOCUMENTS ====================

    @Size(max = 50, message = "Le numéro de passeport ne peut pas dépasser 50 caractères")
    private String passportNumber;

    @Future(message = "La date d'expiration du passeport doit être dans le futur")
    private LocalDate passportExpiryDate;

    @Size(max = 50, message = "Le numéro de visa ne peut pas dépasser 50 caractères")
    private String visaNumber;

    @Size(max = 50, message = "Le type de visa ne peut pas dépasser 50 caractères")
    private String visaType;

    @Future(message = "La date d'expiration du visa doit être dans le futur")
    private LocalDate visaExpiryDate;

    // ==================== INFORMATIONS ACADÉMIQUES ====================

    @Min(value = 1, message = "L'année d'études doit être au moins 1")
    @Max(value = 10, message = "L'année d'études ne peut pas dépasser 10")
    private Integer currentYear;

    @Size(max = 100, message = "La spécialisation ne peut pas dépasser 100 caractères")
    private String specialization;

    // ==================== CONTACT D'URGENCE ====================

    @Size(min = 2, max = 100, message = "Le nom doit contenir entre 2 et 100 caractères")
    private String emergencyContactName;

    @Pattern(
            regexp = "^\\+?[1-9]\\d{1,14}$",
            message = "Format de numéro de téléphone invalide"
    )
    private String emergencyContactPhone;

    @Size(max = 50, message = "La relation ne peut pas dépasser 50 caractères")
    private String emergencyContactRelation;

    // ==================== PHOTO DE PROFIL ====================

    @Size(max = 500, message = "L'URL de la photo ne peut pas dépasser 500 caractères")
    private String profilePhotoUrl;
}