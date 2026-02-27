package com.educonnect.campus.dto.enrollment;

import com.educonnect.campus.dto.course.CourseDTO;
import com.educonnect.campus.dto.student.StudentDTO;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * DTO ENROLLMENT - Représentation d'une inscription pour l'API
 *
 * Exemple de réponse:
 * {
 *   "id": 1,
 *   "enrollmentNumber": "ENR-2024-00001",
 *   "student": {...},
 *   "course": {...},
 *   "academicYear": "2024-2025",
 *   "semester": "Semestre 1",
 *   "enrollmentDate": "2024-01-15",
 *   "startDate": "2024-09-15",
 *   "status": "ACTIVE",
 *   "totalAmount": 5000.00,
 *   "amountPaid": 2500.00,
 *   "amountDue": 2500.00,
 *   "paymentStatus": "PARTIAL",
 *   "paymentPercentage": 50.0,
 *   "paymentDeadline": "2024-06-30",
 *   "isPaymentOverdue": false,
 *   "documentsVerified": true
 * }
 *
 * @author EduConnect Team
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)  // N'inclut pas les champs null
public class EnrollmentDTO {

    // ==================== IDENTIFIANTS ====================

    private Long id;
    private String enrollmentNumber;

    // ==================== RELATIONS (peuvent être null selon le contexte) ====================

    /**
     * Profil étudiant complet
     * Peut être null si on veut juste l'ID
     */
    private StudentDTO student;

    /**
     * ID de l'étudiant (toujours présent)
     */
    private Long studentId;

    /**
     * Nom complet de l'étudiant
     */
    private String studentName;

    /**
     * Informations du cours
     * Peut être null si on veut juste l'ID
     */
    private CourseDTO course;

    /**
     * ID du cours (toujours présent)
     */
    private Long courseId;

    /**
     * Nom du cours
     */
    private String courseName;

    // ==================== INFORMATIONS ACADÉMIQUES ====================

    private String academicYear;  // "2024-2025"
    private String semester;      // "Semestre 1", "Trimestre 2", etc.

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate enrollmentDate;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate startDate;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate expectedEndDate;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate actualEndDate;

    // ==================== STATUT ====================

    private String status;  // PENDING, UNDER_REVIEW, APPROVED, ACTIVE, etc.
    private Boolean isActive;  // true si status = ACTIVE

    // ==================== PAIEMENT ====================

    private BigDecimal totalAmount;
    private BigDecimal amountPaid;
    private BigDecimal amountDue;
    private String currency;

    /**
     * Pourcentage de paiement (0-100)
     */
    private Double paymentPercentage;

    private String paymentStatus;  // PENDING, PARTIAL, PAID, OVERDUE, etc.
    private String paymentMode;    // FULL_PAYMENT, INSTALLMENTS, etc.

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate paymentDeadline;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime firstPaymentDate;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime lastPaymentDate;

    private Boolean isPaymentOverdue;
    private Boolean isFullyPaid;

    // ==================== RÉDUCTIONS ====================

    private BigDecimal discountPercentage;
    private BigDecimal discountAmount;
    private String discountCode;

    private Boolean hasScholarship;
    private BigDecimal scholarshipPercentage;

    // ==================== DOCUMENTS ====================

    private String submittedDocuments;  // Liste de fichiers
    private Boolean documentsVerified;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime documentsVerifiedAt;

    private Long verifiedBy;  // ID de l'admin qui a vérifié

    // ==================== NOTES ====================

    private String adminNotes;
    private String rejectionReason;  // Si status = REJECTED

    // ==================== DATES SYSTÈME ====================

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime createdAt;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime updatedAt;
}