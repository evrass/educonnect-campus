package com.educonnect.campus.repository;

import com.educonnect.campus.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * REPOSITORY USER - Accès aux données des utilisateurs
 *
 * Ce repository permet d'effectuer toutes les opérations
 * en base de données sur la table 'users'.
 *
 * En étendant JpaRepository<User, Long>, on hérite
 * GRATUITEMENT de ces méthodes :
 *   - save(user)           → Créer ou modifier un utilisateur
 *   - findById(id)         → Trouver par ID
 *   - findAll()            → Tous les utilisateurs
 *   - delete(user)         → Supprimer
 *   - count()              → Compter
 *   - existsById(id)       → Vérifier si existe
 *   - ... et bien plus!
 *
 * @author EduConnect Team
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    // ==================== RECHERCHE PAR EMAIL ====================

    /**
     * Trouve un utilisateur par son adresse email.
     * Utilisé principalement pour l'authentification.
     *
     * Usage:
     *   Optional<User> user = userRepository.findByEmail("john@example.com");
     *   user.ifPresent(u -> System.out.println(u.getFullName()));
     *
     * @param email L'adresse email à rechercher
     * @return Optional<User> (vide si non trouvé)
     */
    Optional<User> findByEmail(String email);

    /**
     * Vérifie si un email existe déjà en base.
     * Utilisé lors de l'inscription pour éviter les doublons.
     *
     * Usage:
     *   if (userRepository.existsByEmail("john@example.com")) {
     *       throw new BadRequestException("Email déjà utilisé");
     *   }
     *
     * @param email L'email à vérifier
     * @return true si existe, false sinon
     */
    boolean existsByEmail(String email);

    /**
     * Trouve un utilisateur par email (insensible à la casse).
     * Exemple: "John@EXAMPLE.COM" trouvera "john@example.com"
     *
     * @param email L'email (toute casse)
     * @return Optional<User>
     */
    Optional<User> findByEmailIgnoreCase(String email);

    // ==================== RECHERCHE PAR RÔLE ====================

    /**
     * Trouve tous les utilisateurs ayant un rôle spécifique.
     *
     * Usage:
     *   List<User> admins = userRepository.findByRole(User.Role.ADMIN);
     *   List<User> students = userRepository.findByRole(User.Role.STUDENT);
     *
     * @param role Le rôle à filtrer (STUDENT, ADMIN, STAFF)
     * @return Liste des utilisateurs ayant ce rôle
     */
    List<User> findByRole(User.Role role);

    /**
     * Compte le nombre d'utilisateurs par rôle.
     *
     * Usage:
     *   long studentCount = userRepository.countByRole(User.Role.STUDENT);
     *
     * @param role Le rôle à compter
     * @return Nombre d'utilisateurs
     */
    long countByRole(User.Role role);

    // ==================== RECHERCHE PAR STATUT ====================

    /**
     * Trouve tous les utilisateurs actifs.
     *
     * @param enabled true = actif, false = inactif
     * @return Liste des utilisateurs
     */
    List<User> findByEnabled(boolean enabled);

    /**
     * Trouve tous les utilisateurs avec email vérifié.
     *
     * @param emailVerified true = vérifié
     * @return Liste des utilisateurs
     */
    List<User> findByEmailVerified(boolean emailVerified);

    /**
     * Trouve les utilisateurs avec un rôle et un statut donnés.
     *
     * Usage:
     *   List<User> activeStudents = userRepository.findByRoleAndEnabled(User.Role.STUDENT, true);
     *
     * @param role    Le rôle
     * @param enabled Le statut
     * @return Liste des utilisateurs
     */
    List<User> findByRoleAndEnabled(User.Role role, boolean enabled);

    // ==================== RECHERCHE PAR NOM ====================

    /**
     * Trouve les utilisateurs par prénom (insensible à la casse).
     *
     * @param firstName Le prénom
     * @return Liste des utilisateurs
     */
    List<User> findByFirstNameIgnoreCase(String firstName);

    /**
     * Trouve les utilisateurs par nom de famille (insensible à la casse).
     *
     * @param lastName Le nom
     * @return Liste des utilisateurs
     */
    List<User> findByLastNameIgnoreCase(String lastName);

    /**
     * Recherche d'utilisateurs par nom ou email (LIKE).
     * Utilisé pour la barre de recherche dans l'administration.
     *
     * Usage:
     *   List<User> results = userRepository.searchByNameOrEmail("john");
     *   // Trouve: "John Doe", "john@example.com", etc.
     *
     * @param searchTerm Le terme de recherche
     * @return Liste des utilisateurs correspondants
     */
    @Query("SELECT u FROM User u WHERE " +
            "LOWER(u.firstName) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
            "LOWER(u.lastName) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
            "LOWER(u.email) LIKE LOWER(CONCAT('%', :searchTerm, '%'))")
    List<User> searchByNameOrEmail(@Param("searchTerm") String searchTerm);

    // ==================== RECHERCHE PAR TOKEN ====================

    /**
     * Trouve un utilisateur par son token de vérification d'email.
     * Utilisé lors de la confirmation d'email.
     *
     * @param token Le token de vérification
     * @return Optional<User>
     */
    Optional<User> findByEmailVerificationToken(String token);

    // ==================== STATISTIQUES ====================

    /**
     * Compte les utilisateurs créés après une date donnée.
     * Utile pour les statistiques d'inscription.
     *
     * Usage:
     *   LocalDateTime lastMonth = LocalDateTime.now().minusMonths(1);
     *   long newUsers = userRepository.countByCreatedAtAfter(lastMonth);
     *
     * @param date La date de début
     * @return Nombre d'utilisateurs
     */
    long countByCreatedAtAfter(LocalDateTime date);

    /**
     * Compte les utilisateurs actifs d'un rôle donné.
     *
     * @param role    Le rôle
     * @param enabled Le statut
     * @return Nombre d'utilisateurs
     */
    long countByRoleAndEnabled(User.Role role, boolean enabled);

    // ==================== REQUÊTES AVANCÉES ====================

    /**
     * Trouve les utilisateurs qui ne se sont pas connectés depuis X jours.
     * Utile pour les rappels et la maintenance.
     *
     * @param date La date limite (utilisateurs sans connexion depuis cette date)
     * @return Liste des utilisateurs inactifs
     */
    @Query("SELECT u FROM User u WHERE u.lastLoginAt < :date OR u.lastLoginAt IS NULL")
    List<User> findInactiveUsersSince(@Param("date") LocalDateTime date);

    /**
     * Récupère les utilisateurs avec pagination et filtre par rôle.
     * Utile pour les tableaux de bord admin.
     *
     * @param role Le rôle à filtrer
     * @return Liste des utilisateurs
     */
    @Query("SELECT u FROM User u WHERE u.role = :role ORDER BY u.createdAt DESC")
    List<User> findByRoleOrderByCreatedAtDesc(@Param("role") User.Role role);

    // ==================== MISES À JOUR ====================

    /**
     * Met à jour la date de dernière connexion.
     * Appelé automatiquement lors d'un login réussi.
     *
     * @param userId L'ID de l'utilisateur
     * @param loginTime La date/heure de connexion
     */
    @Modifying
    @Transactional
    @Query("UPDATE User u SET u.lastLoginAt = :loginTime WHERE u.id = :userId")
    void updateLastLoginAt(@Param("userId") Long userId,
                           @Param("loginTime") LocalDateTime loginTime);

    /**
     * Vérifie l'email d'un utilisateur.
     * Appelé après confirmation du lien de vérification.
     *
     * @param userId L'ID de l'utilisateur
     */
    @Modifying
    @Transactional
    @Query("UPDATE User u SET u.emailVerified = true, " +
            "u.emailVerificationToken = null WHERE u.id = :userId")
    void verifyEmail(@Param("userId") Long userId);

    /**
     * Désactive un compte utilisateur.
     *
     * @param userId L'ID de l'utilisateur
     */
    @Modifying
    @Transactional
    @Query("UPDATE User u SET u.enabled = false WHERE u.id = :userId")
    void disableUser(@Param("userId") Long userId);

    /**
     * Réactive un compte utilisateur.
     *
     * @param userId L'ID de l'utilisateur
     */
    @Modifying
    @Transactional
    @Query("UPDATE User u SET u.enabled = true WHERE u.id = :userId")
    void enableUser(@Param("userId") Long userId);
}
