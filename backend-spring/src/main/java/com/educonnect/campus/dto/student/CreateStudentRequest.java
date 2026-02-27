package com.educonnect.campus.dto.student;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

/**
 * DTO CREATESTUDENTREQUEST - Créer un profil étudiant complet
 *
 * Utilisé après l'inscription pour compléter le profil.
 * Ou par un admin pour créer directement un étudiant.
 *
 * Exemple d'utilisation:
 * POST /api/students
 * {
 *   "dateOfBirth": "2000-05-15",
 *   "gender": "MALE",
 *   "nationality": "Sénégalaise",
 *   "countryOfResidence": "Sénégal",
 *   "city": "Dakar",
 *   "address": "Rue 10 x 11, Médina",
 *   "postalCode": "12500",
 *   "passportNumber": "A1234567",
 *   "passportExpiryDate": "2028-12-31",
 *   "currentStudyLevel": "BACHELOR",
 *   "specialization": "Informatique",
 *   "emergencyContactName": "Marie Doe",
 *   "emergencyContactPhone": "+221771234568",
 *   "emergencyContactRelation": "Mère"
 * }
 *
 * @author EduConnect Team
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateStudentRequest {

    // ==================== INFORMATIONS OBLIGATOIRES ====================

    /**
     * Date de naissance (doit avoir au moins 16 ans)
     */
    @NotNull(message = "La date de naissance est obligatoire")
    @Past(message = "La date de naissance doit être dans le passé")
    private LocalDate dateOfBirth;

    /**
     * Genre / Sexe
     */
    @NotBlank(message = "Le genre est obligatoire")
    private String gender;  // MALE, FEMALE, OTHER, PREFER_NOT_TO_SAY

    /**
     * Nationalité
     */
    @NotBlank(message = "La nationalité est obligatoire")
    @Size(min = 2, max = 100, message = "La nationalité doit contenir entre 2 et 100 caractères")
    private String nationality;

    /**
     * Pays de résidence actuel
     */
    @NotBlank(message = "Le pays de résidence est obligatoire")
    private String countryOfResidence;

    /**
     * Ville de résidence
     */
    @NotBlank(message = "La ville est obligatoire")
    @Size(min = 2, max = 100, message = "La ville doit contenir entre 2 et 100 caractères")
    private String city;

    // ==================== ADRESSE ====================

    /**
     * Adresse complète
     */
    @Size(max = 500, message = "L'adresse ne peut pas dépasser 500 caractères")
    private String address;

    /**
     * Code postal
     */
    @Size(max = 20, message = "Le code postal ne peut pas dépasser 20 caractères")
    private String postalCode;

    // ==================== DOCUMENTS (SERONT CHIFFRÉS) ====================

    /**
     * Numéro de passeport
     * SERA CHIFFRÉ AVEC AES-256 AVANT STOCKAGE
     */
    @Size(max = 50, message = "Le numéro de passeport ne peut pas dépasser 50 caractères")
    private String passportNumber;

    /**
     * Date d'expiration du passeport
     */
    @Future(message = "La date d'expiration du passeport doit être dans le futur")
    private LocalDate passportExpiryDate;

    /**
     * Numéro de visa (si applicable)
     * SERA CHIFFRÉ AVEC AES-256 AVANT STOCKAGE
     */
    @Size(max = 50, message = "Le numéro de visa ne peut pas dépasser 50 caractères")
    private String visaNumber;

    /**
     * Type de visa
     */
    @Size(max = 50, message = "Le type de visa ne peut pas dépasser 50 caractères")
    private String visaType;

    /**
     * Date d'expiration du visa
     */
    @Future(message = "La date d'expiration du visa doit être dans le futur")
    private LocalDate visaExpiryDate;

    // ==================== INFORMATIONS ACADÉMIQUES ====================

    /**
     * Niveau d'études souhaité
     */
    @NotBlank(message = "Le niveau d'études est obligatoire")
    private String currentStudyLevel;  // BACHELOR, MASTER, PHD, etc.

    /**
     * Année d'études (1, 2, 3, etc.)
     */
    @Min(value = 1, message = "L'année d'études doit être au moins 1")
    @Max(value = 10, message = "L'année d'études ne peut pas dépasser 10")
    private Integer currentYear;

    /**
     * Spécialisation / Filière souhaitée
     */
    @Size(max = 100, message = "La spécialisation ne peut pas dépasser 100 caractères")
    private String specialization;

    /**
     * Université précédente (pour transferts)
     */
    @Size(max = 200, message = "Le nom de l'université ne peut pas dépasser 200 caractères")
    private String previousUniversity;

    // ==================== CONTACT D'URGENCE ====================

    /**
     * Nom du contact d'urgence
     */
    @NotBlank(message = "Le nom du contact d'urgence est obligatoire")
    @Size(min = 2, max = 100, message = "Le nom doit contenir entre 2 et 100 caractères")
    private String emergencyContactName;

    /**
     * Téléphone du contact d'urgence
     */
    @NotBlank(message = "Le téléphone du contact d'urgence est obligatoire")
    @Pattern(
            regexp = "^\\+?[1-9]\\d{1,14}$",
            message = "Format de numéro de téléphone invalide"
    )
    private String emergencyContactPhone;

    /**
     * Relation avec le contact d'urgence
     */
    @NotBlank(message = "La relation avec le contact d'urgence est obligatoire")
    @Size(max = 50, message = "La relation ne peut pas dépasser 50 caractères")
    private String emergencyContactRelation;
}
