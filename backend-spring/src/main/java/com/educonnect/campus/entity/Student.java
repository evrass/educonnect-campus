package com.educonnect.campus.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Past;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * ENTITÉ STUDENT - Profil étudiant
 *
 * Cette classe contient toutes les informations spécifiques à un étudiant:
 * - Informations personnelles étendues
 * - Numéro d'étudiant unique
 * - Nationalité et statut international
 * - Documents administratifs (passeport, visa, etc.)
 * - Historique des inscriptions
 *
 * Relation ONE-TO-ONE avec User
 *
 * @author EduConnect Team
 */
@Entity
@Table(name = "students")
@EntityListeners(AuditingEntityListener.class)
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Student {

    /**
     * ID unique de l'étudiant
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Relation ONE-TO-ONE avec User
     * Un étudiant = un utilisateur
     *
     * @JoinColumn: Crée une colonne user_id dans la table students
     * @OneToOne: Relation 1-1
     * cascade = ALL: Les opérations se propagent (save, delete, etc.)
     */
    @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    /**
     * Numéro d'étudiant unique
     * Format: STU-YYYY-XXXXX
     * Exemple: STU-2024-00001
     *
     * @Column: unique = true pour éviter les doublons
     */
    @Column(unique = true, nullable = false)
    @NotBlank(message = "Le numéro d'étudiant est obligatoire")
    private String studentNumber;

    /**
     * Date de naissance
     * @Past: Doit être dans le passé
     */
    @Column(nullable = false)
    @Past(message = "La date de naissance doit être dans le passé")
    private LocalDate dateOfBirth;

    /**
     * Sexe / Genre
     */
    @Enumerated(EnumType.STRING)
    @Column
    private Gender gender;

    /**
     * Nationalité
     * Exemple: "Sénégalaise", "Française", "Camerounaise"
     */
    @Column(nullable = false)
    @NotBlank(message = "La nationalité est obligatoire")
    private String nationality;

    /**
     * Pays de résidence actuel
     */
    @Column
    private String countryOfResidence;

    /**
     * Ville de résidence
     */
    @Column
    private String city;

    /**
     * Adresse complète
     */
    @Column(columnDefinition = "TEXT")
    private String address;

    /**
     * Code postal
     */
    @Column
    private String postalCode;

    /**
     * Numéro de passeport
     * CHIFFRÉ avec AES-256 (donnée sensible)
     */
    @Column
    private String passportNumber;

    /**
     * Date d'expiration du passeport
     */
    @Column
    private LocalDate passportExpiryDate;

    /**
     * Numéro de visa (si applicable)
     * CHIFFRÉ avec AES-256
     */
    @Column
    private String visaNumber;

    /**
     * Type de visa
     * Exemple: "Étudiant", "Travail", "Visiteur"
     */
    @Column
    private String visaType;

    /**
     * Date d'expiration du visa
     */
    @Column
    private LocalDate visaExpiryDate;

    /**
     * Statut de l'étudiant
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private StudentStatus status = StudentStatus.PENDING;

    /**
     * Niveau d'études actuel
     */
    @Enumerated(EnumType.STRING)
    @Column
    private StudyLevel currentStudyLevel;

    /**
     * Année d'études actuelle
     * Exemple: 1ère année, 2ème année, etc.
     */
    @Column
    private Integer currentYear;

    /**
     * Spécialisation / Filière
     * Exemple: "Informatique", "Médecine", "Commerce"
     */
    @Column
    private String specialization;

    /**
     * Université précédente (pour transferts)
     */
    @Column
    private String previousUniversity;

    /**
     * Contact d'urgence - Nom
     */
    @Column
    private String emergencyContactName;

    /**
     * Contact d'urgence - Téléphone
     */
    @Column
    private String emergencyContactPhone;

    /**
     * Contact d'urgence - Relation
     * Exemple: "Père", "Mère", "Tuteur"
     */
    @Column
    private String emergencyContactRelation;

    /**
     * Notes / Commentaires administratifs
     */
    @Column(columnDefinition = "TEXT")
    private String adminNotes;

    /**
     * Photo de profil (URL ou chemin)
     */
    @Column
    private String profilePhotoUrl;

    /**
     * Liste des inscriptions de l'étudiant
     * Relation ONE-TO-MANY avec Enrollment
     *
     * @OneToMany: Un étudiant peut avoir plusieurs inscriptions
     * mappedBy = "student": Le champ dans Enrollment qui fait le lien
     * cascade = ALL: Les opérations se propagent
     */
    @OneToMany(mappedBy = "student", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @Builder.Default
    private List<Enrollment> enrollments = new ArrayList<>();

    /**
     * Date de création du profil
     */
    @CreatedDate
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    /**
     * Date de dernière modification
     */
    @LastModifiedDate
    @Column(nullable = false)
    private LocalDateTime updatedAt;

    // ==================== ÉNUMÉRATIONS ====================

    /**
     * Genre / Sexe
     */
    public enum Gender {
        MALE("Masculin"),
        FEMALE("Féminin"),
        OTHER("Autre"),
        PREFER_NOT_TO_SAY("Préfère ne pas dire");

        private final String displayName;

        Gender(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }
    }

    /**
     * Statut de l'étudiant
     */
    public enum StudentStatus {
        /**
         * En attente de validation administrative
         */
        PENDING("En attente"),

        /**
         * Dossier complet, validé
         */
        APPROVED("Approuvé"),

        /**
         * Dossier rejeté
         */
        REJECTED("Rejeté"),

        /**
         * Étudiant actif (inscrit et payé)
         */
        ACTIVE("Actif"),

        /**
         * Compte suspendu temporairement
         */
        SUSPENDED("Suspendu"),

        /**
         * Études terminées / diplômé
         */
        GRADUATED("Diplômé"),

        /**
         * A abandonné les études
         */
        WITHDRAWN("Retiré");

        private final String displayName;

        StudentStatus(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }
    }

    /**
     * Niveau d'études
     */
    public enum StudyLevel {
        BACHELOR("Licence"),
        MASTER("Master"),
        PHD("Doctorat"),
        DIPLOMA("Diplôme"),
        CERTIFICATE("Certificat");

        private final String displayName;

        StudyLevel(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }
    }

    // ==================== MÉTHODES UTILITAIRES ====================

    /**
     * Calcule l'âge de l'étudiant
     *
     * @return Âge en années
     */
    public int getAge() {
        if (dateOfBirth == null) {
            return 0;
        }
        return LocalDate.now().getYear() - dateOfBirth.getYear();
    }

    /**
     * Vérifie si le passeport est expiré
     *
     * @return true si expiré, false sinon
     */
    public boolean isPassportExpired() {
        if (passportExpiryDate == null) {
            return false;
        }
        return passportExpiryDate.isBefore(LocalDate.now());
    }

    /**
     * Vérifie si le visa est expiré
     *
     * @return true si expiré, false sinon
     */
    public boolean isVisaExpired() {
        if (visaExpiryDate == null) {
            return false;
        }
        return visaExpiryDate.isBefore(LocalDate.now());
    }

    /**
     * Vérifie si l'étudiant est actif
     *
     * @return true si ACTIVE, false sinon
     */
    public boolean isActive() {
        return status == StudentStatus.ACTIVE;
    }

    /**
     * Ajoute une inscription à la liste
     *
     * @param enrollment L'inscription à ajouter
     */
    public void addEnrollment(Enrollment enrollment) {
        enrollments.add(enrollment);
        enrollment.setStudent(this);
    }

    /**
     * Retourne le nom complet de l'étudiant
     *
     * @return Prénom + Nom (du User associé)
     */
    public String getFullName() {
        if (user != null) {
            return user.getFullName();
        }
        return "N/A";
    }
}