package com.educonnect.campus.repository;

import com.educonnect.campus.entity.Course;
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
import java.util.List;
import java.util.Optional;

/**
 * REPOSITORY COURSE - Accès aux données des cours et programmes
 *
 * Gère toutes les opérations CRUD et requêtes de recherche
 * pour les cours et programmes universitaires.
 *
 * @author EduConnect Team
 */
@Repository
public interface CourseRepository extends JpaRepository<Course, Long> {

    // ==================== RECHERCHE PAR CODE ====================

    /**
     * Trouve un cours par son code unique.
     *
     * Usage:
     *   Optional<Course> course = courseRepository.findByCourseCode("CSE-101");
     *
     * @param courseCode Le code du cours
     * @return Optional<Course>
     */
    Optional<Course> findByCourseCode(String courseCode);

    /**
     * Vérifie si un code de cours est déjà utilisé.
     *
     * @param courseCode Le code à vérifier
     * @return true si existe
     */
    boolean existsByCourseCode(String courseCode);

    // ==================== RECHERCHE PAR STATUT ====================

    /**
     * Trouve tous les cours avec un statut donné.
     *
     * Usage:
     *   List<Course> openCourses = courseRepository.findByStatus(
     *       Course.CourseStatus.OPEN_FOR_REGISTRATION
     *   );
     *
     * @param status Le statut du cours
     * @return Liste des cours
     */
    List<Course> findByStatus(Course.CourseStatus status);

    /**
     * Version paginée par statut.
     *
     * @param status   Le statut
     * @param pageable La pagination
     * @return Page de cours
     */
    Page<Course> findByStatus(Course.CourseStatus status, Pageable pageable);

    /**
     * Trouve les cours ouverts aux inscriptions.
     * Méthode pratique pour la page publique du site.
     *
     * @return Liste des cours ouverts
     */
    @Query("SELECT c FROM Course c WHERE c.status = 'OPEN_FOR_REGISTRATION' " +
            "AND (c.registrationDeadline IS NULL OR c.registrationDeadline >= CURRENT_DATE) " +
            "ORDER BY c.featured DESC, c.popular DESC, c.createdAt DESC")
    List<Course> findAllOpenForRegistration();

    // ==================== RECHERCHE PAR NIVEAU ====================

    /**
     * Trouve les cours par niveau d'études.
     *
     * Usage:
     *   List<Course> masterCourses = courseRepository.findByLevel(Course.CourseLevel.MASTER);
     *
     * @param level Le niveau (BACHELOR, MASTER, PHD...)
     * @return Liste des cours
     */
    List<Course> findByLevel(Course.CourseLevel level);

    /**
     * Trouve les cours par niveau avec pagination.
     *
     * @param level    Le niveau
     * @param pageable La pagination
     * @return Page de cours
     */
    Page<Course> findByLevel(Course.CourseLevel level, Pageable pageable);

    /**
     * Trouve les cours par niveau ET statut.
     *
     * @param level  Le niveau
     * @param status Le statut
     * @return Liste des cours
     */
    List<Course> findByLevelAndStatus(Course.CourseLevel level, Course.CourseStatus status);

    // ==================== RECHERCHE PAR DÉPARTEMENT ====================

    /**
     * Trouve les cours d'un département.
     *
     * @param department Le département (ex: "Informatique", "Médecine")
     * @return Liste des cours
     */
    List<Course> findByDepartmentIgnoreCase(String department);

    /**
     * Liste tous les départements disponibles.
     *
     * @return Liste des départements uniques
     */
    @Query("SELECT DISTINCT c.department FROM Course c " +
            "WHERE c.department IS NOT NULL ORDER BY c.department")
    List<String> findAllDistinctDepartments();

    // ==================== RECHERCHE PAR PRIX ====================

    /**
     * Trouve les cours dont les frais sont inférieurs ou égaux à un montant.
     * Utile pour filtrer selon le budget.
     *
     * Usage:
     *   List<Course> affordable = courseRepository.findByTuitionFeesLessThanEqual(
     *       new BigDecimal("5000.00")
     *   );
     *
     * @param maxPrice Le prix maximum
     * @return Liste des cours
     */
    List<Course> findByTuitionFeesLessThanEqual(BigDecimal maxPrice);

    /**
     * Trouve les cours dans une fourchette de prix.
     *
     * @param minPrice Prix minimum
     * @param maxPrice Prix maximum
     * @return Liste des cours
     */
    List<Course> findByTuitionFeesBetween(BigDecimal minPrice, BigDecimal maxPrice);

    // ==================== RECHERCHE PAR DATES ====================

    /**
     * Trouve les cours dont les inscriptions sont encore ouvertes.
     *
     * @param today La date actuelle
     * @return Liste des cours
     */
    List<Course> findByRegistrationDeadlineAfter(LocalDate today);

    /**
     * Trouve les cours qui commencent dans une période donnée.
     * Utile pour les rappels et les prévisions.
     *
     * @param startDate Date de début
     * @param endDate   Date de fin
     * @return Liste des cours
     */
    List<Course> findByStartDateBetween(LocalDate startDate, LocalDate endDate);

    /**
     * Trouve les cours qui commencent bientôt (dans les X jours).
     *
     * Usage:
     *   // Cours qui commencent dans les 30 prochains jours
     *   LocalDate today = LocalDate.now();
     *   LocalDate in30Days = today.plusDays(30);
     *   List<Course> upcoming = courseRepository.findUpcomingCourses(today, in30Days);
     *
     * @param from Date de début
     * @param to   Date de fin
     * @return Cours à venir
     */
    @Query("SELECT c FROM Course c WHERE c.startDate BETWEEN :from AND :to " +
            "AND c.status IN ('OPEN_FOR_REGISTRATION', 'APPROVED') " +
            "ORDER BY c.startDate ASC")
    List<Course> findUpcomingCourses(@Param("from") LocalDate from, @Param("to") LocalDate to);

    // ==================== COURS POPULAIRES / EN VEDETTE ====================

    /**
     * Trouve les cours mis en avant (featured).
     * Affichés en priorité sur la page d'accueil.
     *
     * @return Liste des cours en vedette
     */
    List<Course> findByFeaturedTrueOrderByCreatedAtDesc();

    /**
     * Trouve les cours populaires.
     *
     * @return Liste des cours populaires
     */
    List<Course> findByPopularTrueOrderByCurrentEnrollmentsDesc();

    /**
     * Trouve les cours les plus inscrits.
     * Classés par nombre d'inscriptions décroissant.
     *
     * @param pageable La pagination (ex: limite à 10)
     * @return Page des cours les plus populaires
     */
    @Query("SELECT c FROM Course c ORDER BY c.currentEnrollments DESC")
    Page<Course> findMostEnrolledCourses(Pageable pageable);

    // ==================== RECHERCHE FULL-TEXT ====================

    /**
     * Recherche globale dans les cours.
     * Cherche dans le nom, code, description et département.
     *
     * Usage:
     *   List<Course> results = courseRepository.searchCourses("informatique");
     *   // Trouve: "Licence Informatique", "CSE-101", cours avec "informatique" dans la description
     *
     * @param searchTerm Le terme de recherche
     * @return Liste des cours correspondants
     */
    @Query("SELECT c FROM Course c WHERE " +
            "LOWER(c.courseName) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
            "LOWER(c.courseCode) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
            "LOWER(c.description) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
            "LOWER(c.department) LIKE LOWER(CONCAT('%', :searchTerm, '%'))")
    List<Course> searchCourses(@Param("searchTerm") String searchTerm);

    /**
     * Recherche avancée avec filtres multiples combinés.
     * Permet de filtrer par niveau, prix, langue et mode d'enseignement.
     *
     * Les paramètres NULL sont ignorés (filtre optionnel).
     *
     * Usage:
     *   // Cours Master en français, moins de 8000€
     *   List<Course> results = courseRepository.searchWithFilters(
     *       "Informatique",          // searchTerm
     *       Course.CourseLevel.MASTER, // level
     *       null,                     // type
     *       "Français",              // language
     *       null,                     // minPrice
     *       new BigDecimal("8000"),  // maxPrice
     *       "OPEN_FOR_REGISTRATION"  // status
     *   );
     *
     * @param searchTerm Terme de recherche (optionnel)
     * @param level      Niveau d'études (optionnel)
     * @param type       Type de cours (optionnel)
     * @param language   Langue d'enseignement (optionnel)
     * @param minPrice   Prix minimum (optionnel)
     * @param maxPrice   Prix maximum (optionnel)
     * @param status     Statut du cours (optionnel)
     * @return Liste filtrée des cours
     */
    @Query("SELECT c FROM Course c WHERE " +
            "(:searchTerm IS NULL OR " +
            "  LOWER(c.courseName) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
            "  LOWER(c.courseCode) LIKE LOWER(CONCAT('%', :searchTerm, '%'))) AND " +
            "(:level IS NULL OR c.level = :level) AND " +
            "(:type IS NULL OR c.type = :type) AND " +
            "(:language IS NULL OR LOWER(c.language) = LOWER(:language)) AND " +
            "(:minPrice IS NULL OR c.tuitionFees >= :minPrice) AND " +
            "(:maxPrice IS NULL OR c.tuitionFees <= :maxPrice) AND " +
            "(:status IS NULL OR c.status = :status) " +
            "ORDER BY c.featured DESC, c.currentEnrollments DESC")
    List<Course> searchWithFilters(
            @Param("searchTerm") String searchTerm,
            @Param("level") Course.CourseLevel level,
            @Param("type") Course.CourseType type,
            @Param("language") String language,
            @Param("minPrice") BigDecimal minPrice,
            @Param("maxPrice") BigDecimal maxPrice,
            @Param("status") Course.CourseStatus status);

    // ==================== VÉRIFICATION DE DISPONIBILITÉ ====================

    /**
     * Vérifie si un cours a encore de la place.
     * Utile avant d'accepter une nouvelle inscription.
     *
     * @param courseId L'ID du cours
     * @return true si des places sont disponibles
     */
    @Query("SELECT CASE WHEN " +
            "(c.maxCapacity IS NULL OR c.currentEnrollments < c.maxCapacity) " +
            "THEN true ELSE false END " +
            "FROM Course c WHERE c.id = :courseId")
    boolean hasAvailableSeats(@Param("courseId") Long courseId);

    // ==================== STATISTIQUES ====================

    /**
     * Compte les cours par statut.
     *
     * @param status Le statut
     * @return Nombre de cours
     */
    long countByStatus(Course.CourseStatus status);

    /**
     * Statistiques pour le tableau de bord.
     * Retourne: [total, publiés, ouverts, en_cours, total_inscrits]
     *
     * @return Tableau de statistiques
     */
    @Query("SELECT " +
            "COUNT(c), " +
            "SUM(CASE WHEN c.status = 'PUBLISHED' THEN 1 ELSE 0 END), " +
            "SUM(CASE WHEN c.status = 'OPEN_FOR_REGISTRATION' THEN 1 ELSE 0 END), " +
            "SUM(CASE WHEN c.status = 'IN_PROGRESS' THEN 1 ELSE 0 END), " +
            "SUM(c.currentEnrollments) " +
            "FROM Course c")
    Object[] getDashboardStats();

    /**
     * Revenus potentiels par cours (frais × nombre d'inscrits).
     * Utile pour les rapports financiers.
     *
     * @return Liste [courseName, revenue]
     */
    @Query("SELECT c.courseName, (c.tuitionFees * c.currentEnrollments) " +
            "FROM Course c WHERE c.currentEnrollments > 0 " +
            "ORDER BY (c.tuitionFees * c.currentEnrollments) DESC")
    List<Object[]> getRevenuePerCourse();

    // ==================== MISES À JOUR ====================

    /**
     * Met à jour le nombre d'inscriptions d'un cours.
     * Appelé après chaque inscription ou désinscription.
     *
     * @param courseId           L'ID du cours
     * @param enrollmentsCount   Le nouveau nombre d'inscriptions
     */
    @Modifying
    @Transactional
    @Query("UPDATE Course c SET c.currentEnrollments = :count WHERE c.id = :courseId")
    void updateEnrollmentsCount(@Param("courseId") Long courseId, @Param("count") int count);

    /**
     * Incrémente le compteur d'inscriptions d'un cours.
     *
     * @param courseId L'ID du cours
     */
    @Modifying
    @Transactional
    @Query("UPDATE Course c SET c.currentEnrollments = c.currentEnrollments + 1 " +
            "WHERE c.id = :courseId")
    void incrementEnrollmentsCount(@Param("courseId") Long courseId);

    /**
     * Décrémente le compteur d'inscriptions d'un cours.
     *
     * @param courseId L'ID du cours
     */
    @Modifying
    @Transactional
    @Query("UPDATE Course c SET c.currentEnrollments = " +
            "CASE WHEN c.currentEnrollments > 0 THEN c.currentEnrollments - 1 ELSE 0 END " +
            "WHERE c.id = :courseId")
    void decrementEnrollmentsCount(@Param("courseId") Long courseId);

    /**
     * Met à jour le statut d'un cours.
     *
     * @param courseId L'ID du cours
     * @param status   Le nouveau statut
     */
    @Modifying
    @Transactional
    @Query("UPDATE Course c SET c.status = :status WHERE c.id = :courseId")
    void updateStatus(@Param("courseId") Long courseId, @Param("status") Course.CourseStatus status);
}