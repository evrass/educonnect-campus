package com.educonnect.campus.repository;

import com.educonnect.campus.entity.Enrollment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * REPOSITORY ENROLLMENT - Accès aux données des inscriptions
 *
 * Gère toutes les opérations sur les inscriptions des étudiants:
 * - Création et modification d'inscriptions
 * - Suivi des paiements
 * - Statistiques financières
 * - Requêtes pour les tableaux de bord
 *
 * @author EduConnect Team
 */
@Repository
public interface EnrollmentRepository extends JpaRepository<Enrollment, Long> {

    // ==================== RECHERCHE PAR NUMÉRO ====================

    /**
     * Trouve une inscription par son numéro unique (ENR-YYYY-XXXXX).
     *
     * @param enrollmentNumber Le numéro d'inscription
     * @return Optional<Enrollment>
     */
    Optional<Enrollment> findByEnrollmentNumber(String enrollmentNumber);

    /**
     * Vérifie si un numéro d'inscription existe déjà.
     *
     * @param enrollmentNumber Le numéro
     * @return true si existe
     */
    boolean existsByEnrollmentNumber(String enrollmentNumber);

    // ==================== RECHERCHE PAR ÉTUDIANT ====================

    /**
     * Trouve toutes les inscriptions d'un étudiant.
     *
     * Usage:
     *   List<Enrollment> history = enrollmentRepository.findByStudentId(studentId);
     *
     * @param studentId L'ID de l'étudiant
     * @return Liste des inscriptions
     */
    List<Enrollment> findByStudentId(Long studentId);

    /**
     * Trouve les inscriptions d'un étudiant avec pagination.
     *
     * @param studentId L'ID de l'étudiant
     * @param pageable  La pagination
     * @return Page des inscriptions
     */
    Page<Enrollment> findByStudentId(Long studentId, Pageable pageable);

    /**
     * Trouve les inscriptions d'un étudiant par statut.
     *
     * Usage:
     *   // Inscriptions actives d'un étudiant
     *   List<Enrollment> active = enrollmentRepository.findByStudentIdAndStatus(
     *       studentId, Enrollment.EnrollmentStatus.ACTIVE
     *   );
     *
     * @param studentId L'ID de l'étudiant
     * @param status    Le statut
     * @return Liste des inscriptions
     */
    List<Enrollment> findByStudentIdAndStatus(Long studentId, Enrollment.EnrollmentStatus status);

    /**
     * Trouve l'inscription active d'un étudiant dans un cours.
     * Utile pour vérifier si un étudiant est déjà inscrit.
     *
     * Usage:
     *   boolean alreadyEnrolled = enrollmentRepository
     *       .findByStudentIdAndCourseId(studentId, courseId)
     *       .isPresent();
     *
     * @param studentId L'ID de l'étudiant
     * @param courseId  L'ID du cours
     * @return Optional<Enrollment>
     */
    Optional<Enrollment> findByStudentIdAndCourseId(Long studentId, Long courseId);

    /**
     * Vérifie si un étudiant est inscrit dans un cours (année spécifique).
     *
     * @param studentId    L'ID de l'étudiant
     * @param courseId     L'ID du cours
     * @param academicYear L'année académique
     * @return true si inscrit
     */
    boolean existsByStudentIdAndCourseIdAndAcademicYear(
            Long studentId, Long courseId, String academicYear);

    // ==================== RECHERCHE PAR COURS ====================

    /**
     * Trouve toutes les inscriptions d'un cours.
     *
     * @param courseId L'ID du cours
     * @return Liste des inscriptions
     */
    List<Enrollment> findByCourseId(Long courseId);

    /**
     * Trouve les inscriptions d'un cours avec pagination.
     *
     * @param courseId L'ID du cours
     * @param pageable La pagination
     * @return Page des inscriptions
     */
    Page<Enrollment> findByCourseId(Long courseId, Pageable pageable);

    /**
     * Trouve les inscriptions d'un cours par statut.
     *
     * @param courseId L'ID du cours
     * @param status   Le statut
     * @return Liste des inscriptions
     */
    List<Enrollment> findByCourseIdAndStatus(Long courseId, Enrollment.EnrollmentStatus status);

    /**
     * Compte les inscriptions actives d'un cours.
     * Utilisé pour vérifier la capacité.
     *
     * @param courseId L'ID du cours
     * @param status   Le statut (ACTIVE)
     * @return Nombre d'inscriptions
     */
    long countByCourseIdAndStatus(Long courseId, Enrollment.EnrollmentStatus status);

    // ==================== RECHERCHE PAR STATUT ====================

    /**
     * Trouve toutes les inscriptions avec un statut donné.
     *
     * Usage:
     *   // Toutes les inscriptions en attente de validation
     *   List<Enrollment> pending = enrollmentRepository.findByStatus(
     *       Enrollment.EnrollmentStatus.PENDING
     *   );
     *
     * @param status Le statut
     * @return Liste des inscriptions
     */
    List<Enrollment> findByStatus(Enrollment.EnrollmentStatus status);

    /**
     * Trouve les inscriptions avec pagination par statut.
     *
     * @param status   Le statut
     * @param pageable La pagination
     * @return Page des inscriptions
     */
    Page<Enrollment> findByStatus(Enrollment.EnrollmentStatus status, Pageable pageable);

    /**
     * Compte les inscriptions par statut.
     *
     * @param status Le statut
     * @return Nombre d'inscriptions
     */
    long countByStatus(Enrollment.EnrollmentStatus status);

    // ==================== PAIEMENTS ====================

    /**
     * Trouve les inscriptions avec paiement en retard.
     *
     * Usage:
     *   List<Enrollment> overdue = enrollmentRepository.findOverduePayments(LocalDate.now());
     *   // Envoyer des rappels de paiement
     *
     * @param today La date actuelle
     * @return Inscriptions avec paiement en retard
     */
    @Query("SELECT e FROM Enrollment e WHERE " +
            "e.paymentDeadline < :today AND " +
            "e.paymentStatus NOT IN ('PAID', 'CANCELLED', 'REFUNDED') AND " +
            "e.status IN ('ACTIVE', 'APPROVED') " +
            "ORDER BY e.paymentDeadline ASC")
    List<Enrollment> findOverduePayments(@Param("today") LocalDate today);

    /**
     * Trouve les inscriptions par statut de paiement.
     *
     * @param paymentStatus Le statut de paiement
     * @return Liste des inscriptions
     */
    List<Enrollment> findByPaymentStatus(Enrollment.PaymentStatus paymentStatus);

    /**
     * Trouve les inscriptions d'un étudiant avec paiement en attente.
     *
     * @param studentId L'ID de l'étudiant
     * @return Inscriptions avec paiement en attente
     */
    @Query("SELECT e FROM Enrollment e WHERE e.student.id = :studentId AND " +
            "e.paymentStatus IN ('PENDING', 'PARTIAL', 'OVERDUE') " +
            "ORDER BY e.paymentDeadline ASC")
    List<Enrollment> findPendingPaymentsByStudent(@Param("studentId") Long studentId);

    // ==================== ANNÉE ACADÉMIQUE ====================

    /**
     * Trouve les inscriptions d'une année académique.
     *
     * Usage:
     *   List<Enrollment> current = enrollmentRepository.findByAcademicYear("2024-2025");
     *
     * @param academicYear L'année académique
     * @return Liste des inscriptions
     */
    List<Enrollment> findByAcademicYear(String academicYear);

    /**
     * Trouve les inscriptions par année et statut.
     *
     * @param academicYear L'année académique
     * @param status       Le statut
     * @return Liste des inscriptions
     */
    List<Enrollment> findByAcademicYearAndStatus(
            String academicYear, Enrollment.EnrollmentStatus status);

    // ==================== STATISTIQUES FINANCIÈRES ====================

    /**
     * Calcule le total des paiements reçus sur une période.
     * Essentiel pour les rapports financiers.
     *
     * Usage:
     *   LocalDateTime startOfMonth = LocalDateTime.now().withDayOfMonth(1);
     *   BigDecimal monthlyRevenue = enrollmentRepository.sumPaymentsReceived(
     *       startOfMonth, LocalDateTime.now()
     *   );
     *
     * @param startDate Date de début
     * @param endDate   Date de fin
     * @return Total des paiements reçus
     */
    @Query("SELECT COALESCE(SUM(e.amountPaid), 0) FROM Enrollment e " +
            "WHERE e.lastPaymentDate BETWEEN :startDate AND :endDate")
    BigDecimal sumPaymentsReceived(
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate);

    /**
     * Calcule le total des montants dus (créances).
     *
     * @return Total des montants dus
     */
    @Query("SELECT COALESCE(SUM(e.amountDue), 0) FROM Enrollment e " +
            "WHERE e.paymentStatus NOT IN ('PAID', 'CANCELLED', 'REFUNDED')")
    BigDecimal sumTotalAmountsDue();

    /**
     * Statistiques financières pour le tableau de bord.
     * Retourne: [total_revenus, en_attente, en_retard, nombre_inscriptions]
     *
     * @return Tableau de statistiques
     */
    @Query("SELECT " +
            "COALESCE(SUM(e.amountPaid), 0), " +
            "COALESCE(SUM(CASE WHEN e.paymentStatus = 'PENDING' THEN e.amountDue ELSE 0 END), 0), " +
            "COALESCE(SUM(CASE WHEN e.paymentStatus = 'OVERDUE' THEN e.amountDue ELSE 0 END), 0), " +
            "COUNT(e) " +
            "FROM Enrollment e WHERE e.status NOT IN ('CANCELLED', 'WITHDRAWN')")
    Object[] getFinancialDashboardStats();

    /**
     * Revenus par mois pour le graphique.
     * Retourne: [année, mois, revenus]
     *
     * @param startDate Date de début
     * @return Revenus mensuels
     */
    @Query("SELECT YEAR(e.lastPaymentDate), MONTH(e.lastPaymentDate), " +
            "SUM(e.amountPaid) " +
            "FROM Enrollment e " +
            "WHERE e.lastPaymentDate >= :startDate AND e.amountPaid > 0 " +
            "GROUP BY YEAR(e.lastPaymentDate), MONTH(e.lastPaymentDate) " +
            "ORDER BY YEAR(e.lastPaymentDate), MONTH(e.lastPaymentDate)")
    List<Object[]> getMonthlyRevenue(@Param("startDate") LocalDateTime startDate);

    /**
     * Statistiques globales pour le tableau de bord admin.
     * Retourne: [total, actives, en_attente, annulées]
     *
     * @return Tableau de statistiques
     */
    @Query("SELECT " +
            "COUNT(e), " +
            "SUM(CASE WHEN e.status = 'ACTIVE' THEN 1 ELSE 0 END), " +
            "SUM(CASE WHEN e.status = 'PENDING' THEN 1 ELSE 0 END), " +
            "SUM(CASE WHEN e.status IN ('CANCELLED', 'WITHDRAWN') THEN 1 ELSE 0 END) " +
            "FROM Enrollment e")
    Object[] getDashboardStats();

    // ==================== RAPPELS ====================

    /**
     * Trouve les inscriptions dont la date limite de paiement approche.
     * Utilisé pour envoyer des rappels automatiques (J-7, J-3, J-1).
     *
     * Usage:
     *   // Rappel J-7
     *   LocalDate in7Days = LocalDate.now().plusDays(7);
     *   List<Enrollment> reminders = enrollmentRepository.findByPaymentDeadline(in7Days);
     *
     * @param deadline La date limite exacte
     * @return Liste des inscriptions concernées
     */
    List<Enrollment> findByPaymentDeadline(LocalDate deadline);

    /**
     * Trouve les inscriptions dont la date de début de cours approche.
     * Pour envoyer les informations de rentrée.
     *
     * @param startDate La date de début
     * @return Liste des inscriptions
     */
    @Query("SELECT e FROM Enrollment e JOIN e.course c " +
            "WHERE c.startDate = :startDate AND e.status = 'ACTIVE'")
    List<Enrollment> findEnrollmentsWithCourseStartingOn(@Param("startDate") LocalDate startDate);

    // ==================== MISES À JOUR ====================

    /**
     * Met à jour le statut d'une inscription.
     *
     * @param enrollmentId L'ID de l'inscription
     * @param status       Le nouveau statut
     */
    @Modifying
    @Transactional
    @Query("UPDATE Enrollment e SET e.status = :status WHERE e.id = :enrollmentId")
    void updateStatus(@Param("enrollmentId") Long enrollmentId,
                      @Param("status") Enrollment.EnrollmentStatus status);

    /**
     * Enregistre un paiement sur une inscription.
     * Met à jour: amountPaid, amountDue, paymentStatus, lastPaymentDate
     *
     * @param enrollmentId  L'ID de l'inscription
     * @param amount        Le montant payé
     * @param paymentStatus Le nouveau statut de paiement
     * @param paymentDate   La date du paiement
     */
    @Modifying
    @Transactional
    @Query("UPDATE Enrollment e SET " +
            "e.amountPaid = e.amountPaid + :amount, " +
            "e.amountDue = e.amountDue - :amount, " +
            "e.paymentStatus = :paymentStatus, " +
            "e.lastPaymentDate = :paymentDate " +
            "WHERE e.id = :enrollmentId")
    void recordPayment(@Param("enrollmentId") Long enrollmentId,
                       @Param("amount") BigDecimal amount,
                       @Param("paymentStatus") Enrollment.PaymentStatus paymentStatus,
                       @Param("paymentDate") LocalDateTime paymentDate);

    /**
     * Marque les paiements en retard.
     * À exécuter chaque jour via un scheduler.
     *
     * @param today La date actuelle
     */
    @Modifying
    @Transactional
    @Query("UPDATE Enrollment e SET e.paymentStatus = 'OVERDUE' " +
            "WHERE e.paymentDeadline < :today AND " +
            "e.paymentStatus IN ('PENDING', 'PARTIAL') AND " +
            "e.status = 'ACTIVE'")
    void markOverduePayments(@Param("today") LocalDate today);
}