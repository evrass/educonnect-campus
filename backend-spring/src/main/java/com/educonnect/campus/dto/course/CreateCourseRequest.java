package com.educonnect.campus.dto.course;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * DTO CREATECOURSEREQUEST - Créer un nouveau cours
 *
 * Utilisé par les administrateurs pour créer des cours.
 *
 * Exemple d'utilisation:
 * POST /api/courses
 * {
 *   "courseCode": "INFO-M1-2024",
 *   "courseName": "Master Informatique - 1ère Année",
 *   "description": "Programme avancé en informatique...",
 *   "level": "MASTER",
 *   "type": "FULL_TIME",
 *   "tuitionFees": 8000.00,
 *   "currency": "EUR",
 *   "durationMonths": 12,
 *   "credits": 60,
 *   "maxCapacity": 25,
 *   "language": "Français",
 *   "department": "Informatique",
 *   "startDate": "2024-09-15",
 *   "registrationDeadline": "2024-08-31"
 * }
 *
 * @author EduConnect Team
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateCourseRequest {

    // ==================== OBLIGATOIRES ====================

    @NotBlank(message = "Le code du cours est obligatoire")
    @Size(min = 3, max = 50, message = "Le code doit contenir entre 3 et 50 caractères")
    @Pattern(
            regexp = "^[A-Z0-9-]+$",
            message = "Le code doit contenir uniquement des majuscules, chiffres et tirets"
    )
    private String courseCode;

    @NotBlank(message = "Le nom du cours est obligatoire")
    @Size(min = 5, max = 200, message = "Le nom doit contenir entre 5 et 200 caractères")
    private String courseName;

    @NotNull(message = "Le niveau est obligatoire")
    private String level;  // BACHELOR, MASTER, PHD, etc.

    @NotNull(message = "Le type est obligatoire")
    private String type;  // FULL_TIME, PART_TIME, ONLINE, etc.

    @NotNull(message = "Les frais de scolarité sont obligatoires")
    @DecimalMin(value = "0.0", message = "Les frais doivent être positifs")
    private BigDecimal tuitionFees;

    @NotBlank(message = "La devise est obligatoire")
    @Size(min = 3, max = 3, message = "La devise doit contenir 3 caractères (EUR, USD, etc.)")
    private String currency;

    // ==================== DESCRIPTION ====================

    @Size(max = 5000, message = "La description ne peut pas dépasser 5000 caractères")
    private String description;

    @Size(max = 2000, message = "Les objectifs ne peuvent pas dépasser 2000 caractères")
    private String objectives;

    @Size(max = 1000, message = "Les prérequis ne peuvent pas dépasser 1000 caractères")
    private String prerequisites;

    // ==================== DURÉE ====================

    @Min(value = 1, message = "La durée doit être au moins 1 mois")
    @Max(value = 60, message = "La durée ne peut pas dépasser 60 mois")
    private Integer durationMonths;

    @Min(value = 1, message = "Les crédits doivent être au moins 1")
    @Max(value = 300, message = "Les crédits ne peuvent pas dépasser 300")
    private Integer credits;

    // ==================== CAPACITÉ ====================

    @Min(value = 1, message = "La capacité doit être au moins 1")
    @Max(value = 1000, message = "La capacité ne peut pas dépasser 1000")
    private Integer maxCapacity;

    // ==================== LANGUE ET MODE ====================

    @Size(max = 100, message = "La langue ne peut pas dépasser 100 caractères")
    private String language;

    private String deliveryMode;  // ON_CAMPUS, ONLINE, HYBRID, BLENDED

    // ==================== DATES ====================

    @Future(message = "La date de début doit être dans le futur")
    private LocalDate startDate;

    @Future(message = "La date de fin doit être dans le futur")
    private LocalDate endDate;

    @Future(message = "La date limite d'inscription doit être dans le futur")
    private LocalDate registrationDeadline;

    // ==================== ORGANISATION ====================

    @Size(max = 200, message = "Le nom de l'instructeur ne peut pas dépasser 200 caractères")
    private String instructor;

    @Size(max = 100, message = "Le département ne peut pas dépasser 100 caractères")
    private String department;

    @Size(max = 200, message = "Le campus ne peut pas dépasser 200 caractères")
    private String campus;

    // ==================== MÉDIAS ====================

    @Size(max = 500, message = "L'URL de l'image ne peut pas dépasser 500 caractères")
    private String imageUrl;

    @Size(max = 500, message = "L'URL de la brochure ne peut pas dépasser 500 caractères")
    private String brochureUrl;

    // ==================== MISE EN AVANT ====================

    private Boolean featured;
    private Boolean popular;

    // ==================== NOTES ====================

    @Size(max = 2000, message = "Les notes admin ne peuvent pas dépasser 2000 caractères")
    private String adminNotes;
}