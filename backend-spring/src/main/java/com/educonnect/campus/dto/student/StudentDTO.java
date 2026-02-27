package com.educonnect.campus.dto.student;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * DTO STUDENT - Représentation d'un étudiant pour l'API
 *
 * Ce DTO est renvoyé par l'API REST.
 * Il ne contient PAS les données sensibles (passeport, visa) non chiffrées.
 *
 * Exemple de réponse:
 * {
 *   "id": 1,
 *   "studentNumber": "STU-2024-00001",
 *   "email": "john.doe@example.com",
 *   "firstName": "John",
 *   "lastName": "Doe",
 *   "fullName": "John Doe",
 *   "dateOfBirth": "2000-05-15",
 *   "age": 24,
 *   "gender": "MALE",
 *   "nationality": "Sénégalaise",
 *   "countryOfResidence": "Sénégal",
 *   "city": "Dakar",
 *   "phoneNumber": "+221771234567",
 *   "status": "ACTIVE",
 *   "currentStudyLevel": "BACHELOR",
 *   "currentYear": 1,
 *   "specialization": "Informatique",
 *   "profilePhotoUrl": "/uploads/photos/john-doe.jpg",
 *   "emailVerified": true,
 *   "createdAt": "2024-01-15T10:30:00"
 * }
 *
 * @author EduConnect Team
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StudentDTO {

    // ==================== IDENTIFIANTS ====================

    private Long id;
    private String studentNumber;

    // ==================== INFORMATIONS UTILISATEUR ====================

    private String email;
    private String firstName;
    private String lastName;
    private String fullName;  // Calculé: firstName + lastName
    private String phoneNumber;
    private boolean emailVerified;

    // ==================== INFORMATIONS PERSONNELLES ====================

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate dateOfBirth;

    private Integer age;  // Calculé à partir de dateOfBirth
    private String gender;  // MALE, FEMALE, OTHER, PREFER_NOT_TO_SAY
    private String nationality;
    private String countryOfResidence;
    private String city;
    private String address;
    private String postalCode;

    // ==================== DOCUMENTS (INFO NON-SENSIBLE) ====================

    /**
     * Indique si le passeport est expiré
     * (on ne retourne PAS le numéro de passeport)
     */
    private Boolean hasValidPassport;

    /**
     * Date d'expiration du passeport (sans le numéro)
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate passportExpiryDate;

    /**
     * Indique si le visa est expiré
     */
    private Boolean hasValidVisa;

    /**
     * Type de visa (sans le numéro)
     */
    private String visaType;

    /**
     * Date d'expiration du visa
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate visaExpiryDate;

    // ==================== STATUT ACADÉMIQUE ====================

    private String status;  // PENDING, APPROVED, ACTIVE, etc.
    private String currentStudyLevel;  // BACHELOR, MASTER, PHD, etc.
    private Integer currentYear;
    private String specialization;
    private String previousUniversity;

    // ==================== CONTACT D'URGENCE ====================

    private String emergencyContactName;
    private String emergencyContactPhone;
    private String emergencyContactRelation;

    // ==================== AUTRES ====================

    private String profilePhotoUrl;

    /**
     * Notes administratives (visible seulement par les admins)
     */
    private String adminNotes;

    // ==================== DATES ====================

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime createdAt;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime updatedAt;
}
