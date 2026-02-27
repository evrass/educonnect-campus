package com.educonnect.campus.repository;

import com.educonnect.campus.entity.Student;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * REPOSITORY STUDENT - Accès aux données des étudiants
 *
 * Gère toutes les opérations CRUD et requêtes spécifiques
 * pour les profils étudiants.
 *
 * Note sur la PAGINATION:
 *   Page<Student> result = studentRepository.findAll(PageRequest.of(0, 10));
 *   result.getContent()       → Les étudiants de la page
 *   result.getTotalElements() → Nombre total d'étudiants
 *   result.getTotalPages()    → Nombre total de pages
 *   result.hasNext()          → Y a-t-il une page suivante?
 *
 * @author EduConnect Team
 */
@Repository
public interface StudentRepository extends JpaRepository<Student, Long> {

    // ==================== RECHERCHE PAR NUMÉRO ====================

    /**
     * Trouve un étudiant par son numéro unique (STU-YYYY-XXXXX).
     *
     * Usage:
     *   Optional<Student> s = studentRepository.findByStudentNumber("STU-2024-00001");
     *
     * @param studentNumber Le numéro d'étudiant
     * @return Optional<Student>
     */
    Optional<Student> findByStudentNumber(String studentNumber);

    /**
     * Vérifie si un numéro d'étudiant est déjà utilisé.
     *
     * @param studentNumber Le numéro à vérifier
     * @return true si existe
     */
    boolean existsByStudentNumber(String studentNumber);

    // ==================== RECHERCHE PAR USER ====================

    /**
     * Trouve le profil étudiant associé à un utilisateur.
     * Utile pour récupérer le profil complet après authentification.
     *
     * Usage:
     *   Optional<Student> profile = studentRepository.findByUserId(user.getId());
     *
     * @param userId L'ID du User associé
     * @return Optional<Student>
     */
    Optional<Student> findByUserId(Long userId);

    /**
     * Trouve le profil étudiant par email de l'utilisateur.
     *
     * @param email L'email de l'utilisateur
     * @return Optional<Student>
     */
    @Query("SELECT s FROM Student s JOIN s.user u WHERE u.email = :email")
    Optional<Student> findByUserEmail(@Param("email") String email);

    // ==================== RECHERCHE PAR STATUT ====================

    /**
     * Trouve tous les étudiants avec un statut donné.
     *
     * Usage:
     *   List<Student> active = studentRepository.findByStatus(Student.StudentStatus.ACTIVE);
     *   List<Student> pending = studentRepository.findByStatus(Student.StudentStatus.PENDING);
     *
     * @param status Le statut à filtrer
     * @return Liste des étudiants
     */
    List<Student> findByStatus(Student.StudentStatus status);

    /**
     * Version avec pagination pour les grands volumes.
     *
     * Usage:
     *   Pageable page = PageRequest.of(0, 20, Sort.by("createdAt").descending());
     *   Page<Student> result = studentRepository.findByStatus(status, page);
     *
     * @param status   Le statut
     * @param pageable Configuration de la pagination
     * @return Page de résultats
     */
    Page<Student> findByStatus(Student.StudentStatus status, Pageable pageable);

    /**
     * Compte les étudiants par statut.
     * Utile pour les statistiques du tableau de bord.
     *
     * @param status Le statut
     * @return Nombre d'étudiants
     */
    long countByStatus(Student.StudentStatus status);

    // ==================== RECHERCHE PAR NATIONALITÉ ====================

    /**
     * Trouve les étudiants par nationalité.
     *
     * Usage:
     *   List<Student> senegalais = studentRepository.findByNationality("Sénégalaise");
     *
     * @param nationality La nationalité
     * @return Liste des étudiants
     */
    List<Student> findByNationalityIgnoreCase(String nationality);

    /**
     * Trouve les étudiants par pays de résidence.
     *
     * @param country Le pays
     * @return Liste des étudiants
     */
    List<Student> findByCountryOfResidenceIgnoreCase(String country);

    /**
     * Liste toutes les nationalités distinctes présentes.
     * Utile pour les filtres et statistiques.
     *
     * @return Liste des nationalités uniques
     */
    @Query("SELECT DISTINCT s.nationality FROM Student s ORDER BY s.nationality")
    List<String> findAllDistinctNationalities();

    // ==================== RECHERCHE PAR NIVEAU D'ÉTUDES ====================

    /**
     * Trouve les étudiants par niveau d'études.
     *
     * @param level Le niveau (BACHELOR, MASTER, PHD...)
     * @return Liste des étudiants
     */
    List<Student> findByCurrentStudyLevel(Student.StudyLevel level);

    /**
     * Trouve les étudiants par spécialisation.
     *
     * @param specialization La spécialisation
     * @return Liste des étudiants
     */
    List<Student> findBySpecializationIgnoreCase(String specialization);

    /**
     * Trouve les étudiants par niveau et statut.
     *
     * @param level  Le niveau d'études
     * @param status Le statut
     * @return Liste des étudiants
     */
    List<Student> findByCurrentStudyLevelAndStatus(
            Student.StudyLevel level,
            Student.StudentStatus status);

    // ==================== RECHERCHE AVANCÉE ====================

    /**
     * Recherche globale d'étudiants par plusieurs critères.
     * Utilisé pour la barre de recherche du tableau de bord admin.
     *
     * Usage:
     *   List<Student> results = studentRepository.searchStudents("Diallo");
     *   // Trouve: "Amadou Diallo", "Fatou Diallo", numéro STU-DIALLO-001, etc.
     *
     * @param searchTerm Le terme de recherche
     * @return Liste des étudiants correspondants
     */
    @Query("SELECT s FROM Student s JOIN s.user u WHERE " +
            "LOWER(u.firstName) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
            "LOWER(u.lastName) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
            "LOWER(u.email) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
            "LOWER(s.studentNumber) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
            "LOWER(s.nationality) LIKE LOWER(CONCAT('%', :searchTerm, '%'))")
    List<Student> searchStudents(@Param("searchTerm") String searchTerm);

    /**
     * Recherche paginée avec terme de recherche.
     *
     * @param searchTerm Le terme de recherche
     * @param pageable   Configuration pagination
     * @return Page de résultats
     */
    @Query("SELECT s FROM Student s JOIN s.user u WHERE " +
            "LOWER(u.firstName) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
            "LOWER(u.lastName) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
            "LOWER(u.email) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
            "LOWER(s.studentNumber) LIKE LOWER(CONCAT('%', :searchTerm, '%'))")
    Page<Student> searchStudentsPaginated(@Param("searchTerm") String searchTerm, Pageable pageable);

    // ==================== DOCUMENTS ET VISAS ====================

    /**
     * Trouve les étudiants dont le passeport expire avant une date.
     * Utile pour envoyer des rappels de renouvellement.
     *
     * Usage:
     *   LocalDate in3Months = LocalDate.now().plusMonths(3);
     *   List<Student> expiringSoon = studentRepository.findByPassportExpiryDateBefore(in3Months);
     *
     * @param date La date limite
     * @return Étudiants avec passeport expirant avant cette date
     */
    List<Student> findByPassportExpiryDateBefore(LocalDate date);

    /**
     * Trouve les étudiants dont le visa expire bientôt.
     *
     * @param date La date limite
     * @return Étudiants avec visa expirant avant cette date
     */
    List<Student> findByVisaExpiryDateBefore(LocalDate date);

    /**
     * Trouve les étudiants avec documents non validés.
     *
     * @return Liste des étudiants en attente de validation de documents
     */
    @Query("SELECT s FROM Student s WHERE s.status = 'PENDING' " +
            "ORDER BY s.createdAt ASC")
    List<Student> findPendingVerification();

    // ==================== STATISTIQUES ====================

    /**
     * Compte les étudiants par nationalité.
     * Retourne une liste de tableaux [nationalité, nombre].
     *
     * Usage:
     *   List<Object[]> stats = studentRepository.countByNationality();
     *   for (Object[] row : stats) {
     *       String nationality = (String) row[0];
     *       Long count = (Long) row[1];
     *   }
     *
     * @return Statistiques par nationalité
     */
    @Query("SELECT s.nationality, COUNT(s) FROM Student s " +
            "GROUP BY s.nationality ORDER BY COUNT(s) DESC")
    List<Object[]> countByNationality();

    /**
     * Compte les étudiants par niveau d'études.
     *
     * @return Statistiques par niveau
     */
    @Query("SELECT s.currentStudyLevel, COUNT(s) FROM Student s " +
            "WHERE s.currentStudyLevel IS NOT NULL " +
            "GROUP BY s.currentStudyLevel")
    List<Object[]> countByStudyLevel();

    /**
     * Statistiques complètes pour le tableau de bord.
     *
     * @return [total, actifs, en_attente, approuvés]
     */
    @Query("SELECT " +
            "COUNT(s), " +
            "SUM(CASE WHEN s.status = 'ACTIVE' THEN 1 ELSE 0 END), " +
            "SUM(CASE WHEN s.status = 'PENDING' THEN 1 ELSE 0 END), " +
            "SUM(CASE WHEN s.status = 'APPROVED' THEN 1 ELSE 0 END) " +
            "FROM Student s")
    Object[] getDashboardStats();

    // ==================== MISES À JOUR ====================

    /**
     * Met à jour le statut d'un étudiant.
     *
     * Usage:
     *   studentRepository.updateStatus(studentId, Student.StudentStatus.ACTIVE);
     *
     * @param studentId L'ID de l'étudiant
     * @param status    Le nouveau statut
     */
    @Modifying
    @Transactional
    @Query("UPDATE Student s SET s.status = :status WHERE s.id = :studentId")
    void updateStatus(@Param("studentId") Long studentId,
                      @Param("status") Student.StudentStatus status);

    /**
     * Marque les documents d'un étudiant comme vérifiés.
     *
     * @param studentId  L'ID de l'étudiant
     * @param verifiedBy L'ID de l'admin qui a vérifié
     */
    @Modifying
    @Transactional
    @Query("UPDATE Enrollment e SET e.documentsVerified = true, " +
            "e.verifiedBy = :verifiedBy, " +
            "e.documentsVerifiedAt = CURRENT_TIMESTAMP " +
            "WHERE e.student.id = :studentId AND e.documentsVerified = false")
    void markDocumentsAsVerified(@Param("studentId") Long studentId,
                                 @Param("verifiedBy") Long verifiedBy);

    // ==================== EXPORT ====================

    /**
     * Trouve tous les étudiants actifs avec leur utilisateur associé.
     * Optimisé pour l'export (JOIN FETCH évite le problème N+1).
     *
     * @return Liste des étudiants actifs
     */
    @Query("SELECT s FROM Student s JOIN FETCH s.user u " +
            "WHERE s.status = 'ACTIVE' ORDER BY u.lastName, u.firstName")
    List<Student> findAllActiveWithUser();

    /**
     * Trouve tous les étudiants d'une promotion (année académique).
     *
     * @param academicYear L'année académique (ex: "2024-2025")
     * @return Liste des étudiants inscrits cette année
     */
    @Query("SELECT DISTINCT s FROM Student s " +
            "JOIN s.enrollments e " +
            "WHERE e.academicYear = :academicYear AND e.status = 'ACTIVE'")
    List<Student> findByAcademicYear(@Param("academicYear") String academicYear);
}