package com.educonnect.campus.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * ENTITÉ ENROLLMENT - Inscription d'un étudiant à un cours
 *
 * Cette table fait le lien entre Student et Course.
 * Elle contient également toutes les informations relatives à l'inscription:
 * - Statut de l'inscription
 * - Statut du paiement
 * - Dates importantes
 * - Informations administratives
 *
 * @author EduConnect Team
 */
@Entity
@Table(name = "enrollments",
        uniqueConstraints = @UniqueConstraint(columnNames = {"student_id", "course_id", "academic_year"}))
@EntityListeners(AuditingEntityListener.class)
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Enrollment {

    /**
     * ID unique de l'inscription
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Numéro d'inscription unique
     * Format: ENR-YYYY-XXXXX
     * Exemple: ENR-2024-00001
     */
    @Column(unique = true, nullable = false)
    private String enrollmentNumber;

    /**
     * Relation MANY-TO-ONE avec Student
     * Plusieurs inscriptions → un étudiant
     *
     * @ManyToOne: Plusieurs inscriptions pour un étudiant
     * @JoinColumn: Crée une colonne student_id
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", nullable = false)
    @NotNull(message = "L'étudiant est obligatoire")
    private Student student;

    /**
     * Relation MANY-TO-ONE avec Course
     * Plusieurs inscriptions → un cours
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "course_id", nullable = false)
    @NotNull(message = "Le cours est obligatoire")
    private Course course;

    /**
     * Année académique
     * Format: 2024-2025
     */
    @Column(nullable = false)
    private String academicYear;

    /**
     * Semestre / Trimestre
     * Exemple: "Semestre 1", "Trimestre 2", "Année complète"
     */
    @Column
    private String semester;

    /**
     * Date d'inscription
     */
    @Column(nullable = false)
    @NotNull(message = "La date d'inscription est obligatoire")
    private LocalDate enrollmentDate;

    /**
     * Date de début des cours pour cet étudiant
     */
    @Column
    private LocalDate startDate;

    /**
     * Date de fin prévue
     */
    @Column
    private LocalDate expectedEndDate;

    /**
     * Date de fin réelle (si différente de prévue)
     */
    @Column
    private LocalDate actualEndDate;

    /**
     * Statut de l'inscription
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private EnrollmentStatus status = EnrollmentStatus.PENDING;

    /**
     * Montant total des frais (peut différer du prix de base du cours)
     * Exemple: Réductions, bourses, frais supplémentaires
     */
    @Column(nullable = false, precision = 10, scale = 2)
    @NotNull(message = "Le montant est obligatoire")
    @DecimalMin(value = "0.0", message = "Le montant doit être positif")
    private BigDecimal totalAmount;

    /**
     * Devise
     */
    @Column(nullable = false)
    @Builder.Default
    private String currency = "EUR";

    /**
     * Montant payé jusqu'à présent
     */
    @Column(precision = 10, scale = 2)
    @Builder.Default
    private BigDecimal amountPaid = BigDecimal.ZERO;

    /**
     * Montant restant à payer
     * Calculé automatiquement: totalAmount - amountPaid
     */
    @Column(precision = 10, scale = 2)
    private BigDecimal amountDue;

    /**
     * Statut du paiement
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private PaymentStatus paymentStatus = PaymentStatus.PENDING;

    /**
     * Date du premier paiement
     */
    @Column
    private LocalDateTime firstPaymentDate;

    /**
     * Date du dernier paiement
     */
    @Column
    private LocalDateTime lastPaymentDate;

    /**
     * Date limite de paiement
     */
    @Column
    private LocalDate paymentDeadline;

    /**
     * Réduction appliquée (en pourcentage)
     * Exemple: 10.00 pour 10%
     */
    @Column(precision = 5, scale = 2)
    @Builder.Default
    private BigDecimal discountPercentage = BigDecimal.ZERO;

    /**
     * Montant de la réduction (en valeur absolue)
     */
    @Column(precision = 10, scale = 2)
    @Builder.Default
    private BigDecimal discountAmount = BigDecimal.ZERO;

    /**
     * Code de réduction utilisé
     */
    @Column
    private String discountCode;

    /**
     * Bourse obtenue
     */
    @Column
    private Boolean hasScholarship;

    /**
     * Pourcentage de la bourse
     */
    @Column(precision = 5, scale = 2)
    private BigDecimal scholarshipPercentage;

    /**
     * Mode de paiement
     */
    @Enumerated(EnumType.STRING)
    @Column
    private PaymentMode paymentMode;

    /**
     * Notes / Commentaires administratifs
     */
    @Column(columnDefinition = "TEXT")
    private String adminNotes;

    /**
     * Documents requis soumis
     * Liste séparée par virgule: "passport.pdf,transcript.pdf,photo.jpg"
     */
    @Column(columnDefinition = "TEXT")
    private String submittedDocuments;

    /**
     * Documents validés par l'administration
     */
    @Column
    @Builder.Default
    private Boolean documentsVerified = false;

    /**
     * Date de validation des documents
     */
    @Column
    private LocalDateTime documentsVerifiedAt;

    /**
     * Validé par (admin user ID)
     */
    @Column
    private Long verifiedBy;

    /**
     * Raison de rejet (si applicable)
     */
    @Column(columnDefinition = "TEXT")
    private String rejectionReason;

    /**
     * Date de création de l'inscription
     */
    @CreatedDate
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    /**
     * Date de modification
     */
    @LastModifiedDate
    @Column(nullable = false)
    private LocalDateTime updatedAt;

    // ==================== ÉNUMÉRATIONS ====================

    /**
     * Statut de l'inscription
     */
    public enum EnrollmentStatus {
        /**
         * En attente de validation
         */
        PENDING("En attente"),

        /**
         * Documents en cours de vérification
         */
        UNDER_REVIEW("En révision"),

        /**
         * Approuvé, en attente de paiement
         */
        APPROVED("Approuvé"),

        /**
         * Inscription confirmée et active
         */
        ACTIVE("Actif"),

        /**
         * Inscription rejetée
         */
        REJECTED("Rejeté"),

        /**
         * Suspendu (problème de paiement, discipline, etc.)
         */
        SUSPENDED("Suspendu"),

        /**
         * Terminé avec succès
         */
        COMPLETED("Terminé"),

        /**
         * Abandonné par l'étudiant
         */
        WITHDRAWN("Retiré"),

        /**
         * Annulé par l'administration
         */
        CANCELLED("Annulé");

        private final String displayName;

        EnrollmentStatus(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }
    }

    /**
     * Statut du paiement
     */
    public enum PaymentStatus {
        /**
         * En attente de paiement
         */
        PENDING("En attente"),

        /**
         * Paiement partiel reçu
         */
        PARTIAL("Partiel"),

        /**
         * Entièrement payé
         */
        PAID("Payé"),

        /**
         * Paiement en retard
         */
        OVERDUE("En retard"),

        /**
         * Remboursé
         */
        REFUNDED("Remboursé"),

        /**
         * Annulé
         */
        CANCELLED("Annulé");

        private final String displayName;

        PaymentStatus(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }
    }

    /**
     * Mode de paiement
     */
    public enum PaymentMode {
        FULL_PAYMENT("Paiement complet"),
        INSTALLMENTS("Paiement échelonné"),
        SCHOLARSHIP("Bourse"),
        SPONSORED("Sponsorisé");

        private final String displayName;

        PaymentMode(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }
    }

    // ==================== MÉTHODES UTILITAIRES ====================

    /**
     * Calcule le montant restant à payer
     *
     * @return Montant dû
     */
    public BigDecimal calculateAmountDue() {
        if (totalAmount == null) {
            return BigDecimal.ZERO;
        }
        if (amountPaid == null) {
            amountPaid = BigDecimal.ZERO;
        }
        return totalAmount.subtract(amountPaid);
    }

    /**
     * Vérifie si le paiement est complet
     *
     * @return true si entièrement payé
     */
    public boolean isFullyPaid() {
        return paymentStatus == PaymentStatus.PAID ||
                calculateAmountDue().compareTo(BigDecimal.ZERO) <= 0;
    }

    /**
     * Vérifie si le paiement est en retard
     *
     * @return true si en retard
     */
    public boolean isPaymentOverdue() {
        if (paymentDeadline == null) {
            return false;
        }
        return LocalDate.now().isAfter(paymentDeadline) && !isFullyPaid();
    }

    /**
     * Vérifie si l'inscription est active
     *
     * @return true si ACTIVE
     */
    public boolean isActive() {
        return status == EnrollmentStatus.ACTIVE;
    }

    /**
     * Applique un paiement
     *
     * @param amount Montant du paiement
     */
    public void applyPayment(BigDecimal amount) {
        if (amountPaid == null) {
            amountPaid = BigDecimal.ZERO;
        }
        amountPaid = amountPaid.add(amount);
        amountDue = calculateAmountDue();

        if (isFullyPaid()) {
            paymentStatus = PaymentStatus.PAID;
        } else if (amountPaid.compareTo(BigDecimal.ZERO) > 0) {
            paymentStatus = PaymentStatus.PARTIAL;
        }

        lastPaymentDate = LocalDateTime.now();

        if (firstPaymentDate == null) {
            firstPaymentDate = LocalDateTime.now();
        }
    }

    /**
     * Calcule le pourcentage de paiement
     *
     * @return Pourcentage payé (0-100)
     */
    public double getPaymentPercentage() {
        if (totalAmount == null || totalAmount.compareTo(BigDecimal.ZERO) == 0) {
            return 0.0;
        }
        if (amountPaid == null) {
            return 0.0;
        }
        return amountPaid.divide(totalAmount, 4, BigDecimal.ROUND_HALF_UP)
                .multiply(BigDecimal.valueOf(100))
                .doubleValue();
    }

    /**
     * Met à jour le statut de l'inscription en fonction du paiement
     */
    public void updateStatusBasedOnPayment() {
        if (isFullyPaid() && status == EnrollmentStatus.APPROVED) {
            status = EnrollmentStatus.ACTIVE;
        } else if (isPaymentOverdue() && status == EnrollmentStatus.ACTIVE) {
            status = EnrollmentStatus.SUSPENDED;
        }
    }
}