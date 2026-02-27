package com.educonnect.campus.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * ENTITÉ COURSE - Cours ou Programme Universitaire
 *
 * Représente un cours, une formation ou un programme académique
 * auquel les étudiants peuvent s'inscrire.
 *
 * Exemples:
 * - Licence en Informatique
 * - Master en Business Administration
 * - Cours de langue française
 * - Certificat en Data Science
 *
 * @author EduConnect Team
 */
@Entity
@Table(name = "courses")
@EntityListeners(AuditingEntityListener.class)
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Course {

    /**
     * ID unique du cours
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Code du cours (unique)
     * Format: CSE-101, MBA-2024, LANG-FR-B1
     */
    @Column(unique = true, nullable = false)
    @NotBlank(message = "Le code du cours est obligatoire")
    private String courseCode;

    /**
     * Nom du cours
     * Exemple: "Introduction à la Programmation"
     */
    @Column(nullable = false)
    @NotBlank(message = "Le nom du cours est obligatoire")
    private String courseName;

    /**
     * Description détaillée du cours
     */
    @Column(columnDefinition = "TEXT")
    private String description;

    /**
     * Objectifs pédagogiques
     */
    @Column(columnDefinition = "TEXT")
    private String objectives;

    /**
     * Niveau du cours
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @NotNull(message = "Le niveau du cours est obligatoire")
    private CourseLevel level;

    /**
     * Type de cours
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @NotNull(message = "Le type de cours est obligatoire")
    private CourseType type;

    /**
     * Durée en mois
     * Exemple: 6 mois, 12 mois, 24 mois
     */
    @Column
    private Integer durationMonths;

    /**
     * Nombre de crédits ECTS
     * (European Credit Transfer System)
     */
    @Column
    private Integer credits;

    /**
     * Frais de scolarité (montant de base)
     * Stocké en décimal pour précision
     */
    @Column(nullable = false, precision = 10, scale = 2)
    @NotNull(message = "Les frais de scolarité sont obligatoires")
    @DecimalMin(value = "0.0", message = "Les frais doivent être positifs")
    private BigDecimal tuitionFees;

    /**
     * Devise des frais de scolarité
     * Par défaut: EUR
     */
    @Column(nullable = false)
    @Builder.Default
    private String currency = "EUR";

    /**
     * Capacité maximale d'étudiants
     * null = illimité
     */
    @Column
    private Integer maxCapacity;

    /**
     * Nombre actuel d'étudiants inscrits
     * Calculé automatiquement
     */
    @Column
    @Builder.Default
    private Integer currentEnrollments = 0;

    /**
     * Prérequis académiques
     * Exemple: "Baccalauréat requis", "Niveau B2 en anglais"
     */
    @Column(columnDefinition = "TEXT")
    private String prerequisites;

    /**
     * Langue d'enseignement
     * Exemple: "Français", "Anglais", "Bilingue"
     */
    @Column
    private String language;

    /**
     * Mode d'enseignement
     */
    @Enumerated(EnumType.STRING)
    @Column
    private DeliveryMode deliveryMode;

    /**
     * Date de début des cours
     */
    @Column
    private LocalDate startDate;

    /**
     * Date de fin des cours
     */
    @Column
    private LocalDate endDate;

    /**
     * Date limite d'inscription
     */
    @Column
    private LocalDate registrationDeadline;

    /**
     * Statut du cours
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private CourseStatus status = CourseStatus.DRAFT;

    /**
     * URL de l'image du cours
     */
    @Column
    private String imageUrl;

    /**
     * URL de la brochure PDF
     */
    @Column
    private String brochureUrl;

    /**
     * Professeur responsable
     */
    @Column
    private String instructor;

    /**
     * Département / Faculté
     */
    @Column
    private String department;

    /**
     * Campus où se déroule le cours
     */
    @Column
    private String campus;

    /**
     * Cours en vedette (mis en avant sur le site)
     */
    @Column
    @Builder.Default
    private Boolean featured = false;

    /**
     * Cours populaire
     */
    @Column
    @Builder.Default
    private Boolean popular = false;

    /**
     * Notes administratives
     */
    @Column(columnDefinition = "TEXT")
    private String adminNotes;

    /**
     * Liste des inscriptions à ce cours
     * Relation ONE-TO-MANY avec Enrollment
     */
    @OneToMany(mappedBy = "course", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @Builder.Default
    private List<Enrollment> enrollments = new ArrayList<>();

    /**
     * Date de création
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
     * Niveau du cours
     */
    public enum CourseLevel {
        BACHELOR("Licence"),
        MASTER("Master"),
        PHD("Doctorat"),
        DIPLOMA("Diplôme"),
        CERTIFICATE("Certificat"),
        SHORT_COURSE("Formation courte");

        private final String displayName;

        CourseLevel(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }
    }

    /**
     * Type de cours
     */
    public enum CourseType {
        FULL_TIME("Temps plein"),
        PART_TIME("Temps partiel"),
        ONLINE("En ligne"),
        HYBRID("Hybride"),
        INTENSIVE("Intensif"),
        EVENING("Soirée"),
        WEEKEND("Week-end");

        private final String displayName;

        CourseType(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }
    }

    /**
     * Mode de délivrance
     */
    public enum DeliveryMode {
        ON_CAMPUS("Sur campus"),
        ONLINE("En ligne"),
        HYBRID("Hybride"),
        BLENDED("Mixte");

        private final String displayName;

        DeliveryMode(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }
    }

    /**
     * Statut du cours
     */
    public enum CourseStatus {
        DRAFT("Brouillon"),
        PUBLISHED("Publié"),
        OPEN_FOR_REGISTRATION("Ouvert aux inscriptions"),
        CLOSED_FOR_REGISTRATION("Inscriptions fermées"),
        IN_PROGRESS("En cours"),
        COMPLETED("Terminé"),
        CANCELLED("Annulé"),
        ARCHIVED("Archivé");

        private final String displayName;

        CourseStatus(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }
    }

    // ==================== MÉTHODES UTILITAIRES ====================

    /**
     * Vérifie si le cours est complet (capacité atteinte)
     *
     * @return true si complet, false sinon
     */
    public boolean isFull() {
        if (maxCapacity == null) {
            return false; // Capacité illimitée
        }
        return currentEnrollments >= maxCapacity;
    }

    /**
     * Vérifie si les inscriptions sont ouvertes
     *
     * @return true si ouvert, false sinon
     */
    public boolean isRegistrationOpen() {
        return status == CourseStatus.OPEN_FOR_REGISTRATION;
    }

    /**
     * Vérifie si la date limite d'inscription est passée
     *
     * @return true si passée, false sinon
     */
    public boolean isRegistrationDeadlinePassed() {
        if (registrationDeadline == null) {
            return false;
        }
        return LocalDate.now().isAfter(registrationDeadline);
    }

    /**
     * Calcule le nombre de places restantes
     *
     * @return Nombre de places ou -1 si illimité
     */
    public int getAvailableSeats() {
        if (maxCapacity == null) {
            return -1; // Illimité
        }
        return Math.max(0, maxCapacity - currentEnrollments);
    }

    /**
     * Incrémente le nombre d'inscriptions
     */
    public void incrementEnrollments() {
        if (currentEnrollments == null) {
            currentEnrollments = 0;
        }
        currentEnrollments++;
    }

    /**
     * Décrémente le nombre d'inscriptions
     */
    public void decrementEnrollments() {
        if (currentEnrollments != null && currentEnrollments > 0) {
            currentEnrollments--;
        }
    }

    /**
     * Ajoute une inscription à la liste
     *
     * @param enrollment L'inscription à ajouter
     */
    public void addEnrollment(Enrollment enrollment) {
        enrollments.add(enrollment);
        enrollment.setCourse(this);
        incrementEnrollments();
    }

    /**
     * Calcule le taux de remplissage (en pourcentage)
     *
     * @return Pourcentage ou -1 si capacité illimitée
     */
    public double getOccupancyRate() {
        if (maxCapacity == null || maxCapacity == 0) {
            return -1.0;
        }
        return (currentEnrollments.doubleValue() / maxCapacity) * 100;
    }
}
