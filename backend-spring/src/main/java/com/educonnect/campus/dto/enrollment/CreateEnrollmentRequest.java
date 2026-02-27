package com.educonnect.campus.dto.enrollment;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * DTO CREATEENROLLMENTREQUEST - Créer une nouvelle inscription
 *
 * Utilisé par les étudiants pour s'inscrire à un cours.
 *
 * Exemple d'utilisation:
 * POST /api/enrollments
 * {
 *   "courseId": 1,
 *   "academicYear": "2024-2025",
 *   "semester": "Semestre 1",
 *   "paymentMode": "INSTALLMENTS",
 *   "discountCode": "EARLY2024"
 * }
 *
 * Note: studentId est récupéré depuis le JWT de l'utilisateur connecté
 *
 * @author EduConnect Team
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateEnrollmentRequest {

    // ==================== OBLIGATOIRES ====================

    /**
     * ID du cours auquel s'inscrire
     */
    @NotNull(message = "L'ID du cours est obligatoire")
    private Long courseId;

    /**
     * Année académique
     * Format: "YYYY-YYYY" (ex: "2024-2025")
     */
    @NotBlank(message = "L'année académique est obligatoire")
    @Pattern(
            regexp = "^\\d{4}-\\d{4}$",
            message = "Format d'année académique invalide (attendu: YYYY-YYYY)"
    )
    private String academicYear;

    // ==================== OPTIONNELS ====================

    /**
     * Semestre ou trimestre
     */
    @Size(max = 50, message = "Le semestre ne peut pas dépasser 50 caractères")
    private String semester;

    /**
     * Date de début souhaitée
     * Par défaut: date de début du cours
     */
    @Future(message = "La date de début doit être dans le futur")
    private LocalDate startDate;

    /**
     * Mode de paiement souhaité
     */
    @NotNull(message = "Le mode de paiement est obligatoire")
    private String paymentMode;  // FULL_PAYMENT, INSTALLMENTS, SCHOLARSHIP, SPONSORED

    /**
     * Code de réduction (optionnel)
     */
    @Size(max = 50, message = "Le code de réduction ne peut pas dépasser 50 caractères")
    private String discountCode;

    /**
     * Demande de bourse
     */
    private Boolean applyForScholarship;

    /**
     * Pourcentage de bourse demandé (si applicable)
     */
    @Min(value = 0, message = "Le pourcentage doit être au moins 0")
    @Max(value = 100, message = "Le pourcentage ne peut pas dépasser 100")
    private BigDecimal scholarshipPercentage;

    /**
     * Notes ou commentaires de l'étudiant
     */
    @Size(max = 1000, message = "Les notes ne peuvent pas dépasser 1000 caractères")
    private String studentNotes;
}