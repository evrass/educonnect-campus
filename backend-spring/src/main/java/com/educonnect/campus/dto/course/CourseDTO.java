package com.educonnect.campus.dto.course;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * DTO COURSE - Représentation d'un cours pour l'API
 *
 * Exemple de réponse:
 * {
 *   "id": 1,
 *   "courseCode": "INFO-L1-2024",
 *   "courseName": "Licence Informatique - 1ère Année",
 *   "description": "Formation complète en informatique...",
 *   "level": "BACHELOR",
 *   "type": "FULL_TIME",
 *   "tuitionFees": 5000.00,
 *   "currency": "EUR",
 *   "durationMonths": 12,
 *   "credits": 60,
 *   "maxCapacity": 30,
 *   "currentEnrollments": 15,
 *   "availableSeats": 15,
 *   "status": "OPEN_FOR_REGISTRATION",
 *   "language": "Français",
 *   "deliveryMode": "ON_CAMPUS",
 *   "department": "Informatique",
 *   "instructor": "Dr. Marie Diop",
 *   "campus": "Campus Principal - Dakar",
 *   "startDate": "2024-09-15",
 *   "registrationDeadline": "2024-08-31",
 *   "featured": true,
 *   "popular": false,
 *   "imageUrl": "/uploads/courses/info-l1.jpg"
 * }
 *
 * @author EduConnect Team
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CourseDTO {

    // ==================== IDENTIFIANTS ====================

    private Long id;
    private String courseCode;
    private String courseName;

    // ==================== DESCRIPTION ====================

    private String description;
    private String objectives;
    private String prerequisites;

    // ==================== CARACTÉRISTIQUES ====================

    private String level;          // BACHELOR, MASTER, PHD, etc.
    private String type;           // FULL_TIME, PART_TIME, ONLINE, etc.
    private String deliveryMode;   // ON_CAMPUS, ONLINE, HYBRID
    private String language;       // Français, Anglais, Bilingue

    private Integer durationMonths;
    private Integer credits;

    // ==================== TARIFS ====================

    private BigDecimal tuitionFees;
    private String currency;

    // ==================== CAPACITÉ ====================

    private Integer maxCapacity;
    private Integer currentEnrollments;
    private Integer availableSeats;  // Calculé: maxCapacity - currentEnrollments
    private Boolean isFull;          // true si capacité atteinte

    // ==================== STATUT ====================

    private String status;  // DRAFT, PUBLISHED, OPEN_FOR_REGISTRATION, etc.
    private Boolean isRegistrationOpen;  // true si status = OPEN_FOR_REGISTRATION

    // ==================== DATES ====================

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate startDate;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate endDate;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate registrationDeadline;

    private Boolean isRegistrationDeadlinePassed;

    // ==================== ORGANISATION ====================

    private String instructor;
    private String department;
    private String campus;

    // ==================== MÉDIAS ====================

    private String imageUrl;
    private String brochureUrl;

    // ==================== MISE EN AVANT ====================

    private Boolean featured;  // Mis en avant sur le site
    private Boolean popular;   // Cours populaire

    // ==================== NOTES ADMIN ====================

    private String adminNotes;  // Visible uniquement par les admins

    // ==================== DATES SYSTÈME ====================

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime createdAt;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime updatedAt;
}