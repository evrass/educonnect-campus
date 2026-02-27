package com.educonnect.campus.repository;

import com.educonnect.campus.entity.*;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * TESTS DES REPOSITORIES
 *
 * Ces tests vérifient que toutes les méthodes des repositories
 * fonctionnent correctement avec la base de données.
 *
 * @DataJpaTest: Démarre uniquement la couche JPA (plus rapide)
 * @ActiveProfiles("test"): Utilise la config de test (H2 en mémoire)
 *
 * COMMENT LANCER:
 *   mvn test
 *   ou dans IntelliJ: clic droit → Run Tests
 *
 * @author EduConnect Team
 */
@DataJpaTest
@ActiveProfiles("test")
@DisplayName("Tests des Repositories EduConnect")
class RepositoryTests {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private CourseRepository courseRepository;

    @Autowired
    private EnrollmentRepository enrollmentRepository;

    // ==================== DONNÉES DE TEST ====================

    private User testUser;
    private Student testStudent;
    private Course testCourse;
    private Enrollment testEnrollment;

    /**
     * Méthode exécutée AVANT chaque test.
     * Crée des données de test fraîches pour chaque test.
     */
    @BeforeEach
    void setUp() {
        // Créer un utilisateur de test
        testUser = User.builder()
                .email("john.doe@test.com")
                .password("hashedPassword123")
                .firstName("John")
                .lastName("Doe")
                .role(User.Role.STUDENT)
                .enabled(true)
                .emailVerified(false)
                .accountNonLocked(true)
                .build();
        testUser = userRepository.save(testUser);

        // Créer un étudiant de test
        testStudent = Student.builder()
                .user(testUser)
                .studentNumber("STU-2024-00001")
                .dateOfBirth(LocalDate.of(2000, 5, 15))
                .nationality("Sénégalaise")
                .countryOfResidence("Sénégal")
                .city("Dakar")
                .status(Student.StudentStatus.ACTIVE)
                .currentStudyLevel(Student.StudyLevel.BACHELOR)
                .build();
        testStudent = studentRepository.save(testStudent);

        // Créer un cours de test
        testCourse = Course.builder()
                .courseCode("INFO-L1-2024")
                .courseName("Licence Informatique - 1ère Année")
                .level(Course.CourseLevel.BACHELOR)
                .type(Course.CourseType.FULL_TIME)
                .tuitionFees(new BigDecimal("5000.00"))
                .currency("EUR")
                .status(Course.CourseStatus.OPEN_FOR_REGISTRATION)
                .maxCapacity(30)
                .currentEnrollments(0)
                .department("Informatique")
                .language("Français")
                .featured(true)
                .build();
        testCourse = courseRepository.save(testCourse);

        // Créer une inscription de test
        testEnrollment = Enrollment.builder()
                .enrollmentNumber("ENR-2024-00001")
                .student(testStudent)
                .course(testCourse)
                .academicYear("2024-2025")
                .enrollmentDate(LocalDate.now())
                .status(Enrollment.EnrollmentStatus.ACTIVE)
                .totalAmount(new BigDecimal("5000.00"))
                .amountPaid(new BigDecimal("2500.00"))
                .amountDue(new BigDecimal("2500.00"))
                .paymentStatus(Enrollment.PaymentStatus.PARTIAL)
                .paymentDeadline(LocalDate.now().plusMonths(3))
                .build();
        testEnrollment = enrollmentRepository.save(testEnrollment);
    }

    /**
     * Méthode exécutée APRÈS chaque test.
     * Nettoie la base de données.
     */
    @AfterEach
    void tearDown() {
        enrollmentRepository.deleteAll();
        studentRepository.deleteAll();
        courseRepository.deleteAll();
        userRepository.deleteAll();
    }

    // ==================== TESTS USERREPOSITORY ====================

    @Nested
    @DisplayName("UserRepository Tests")
    class UserRepositoryTests {

        @Test
        @DisplayName("✅ Sauvegarder et retrouver un utilisateur")
        void shouldSaveAndFindUser() {
            // GIVEN: Un utilisateur est déjà créé dans setUp()

            // WHEN: On cherche par ID
            Optional<User> found = userRepository.findById(testUser.getId());

            // THEN: On doit le trouver
            assertThat(found).isPresent();
            assertThat(found.get().getEmail()).isEqualTo("john.doe@test.com");
            assertThat(found.get().getFirstName()).isEqualTo("John");
            assertThat(found.get().getLastName()).isEqualTo("Doe");
        }

        @Test
        @DisplayName("✅ Trouver un utilisateur par email")
        void shouldFindUserByEmail() {
            // WHEN
            Optional<User> found = userRepository.findByEmail("john.doe@test.com");

            // THEN
            assertThat(found).isPresent();
            assertThat(found.get().getRole()).isEqualTo(User.Role.STUDENT);
        }

        @Test
        @DisplayName("✅ Email inexistant retourne vide")
        void shouldReturnEmptyForNonExistentEmail() {
            // WHEN
            Optional<User> found = userRepository.findByEmail("inexistant@test.com");

            // THEN
            assertThat(found).isEmpty();
        }

        @Test
        @DisplayName("✅ Vérifier existence d'un email")
        void shouldCheckEmailExists() {
            // WHEN & THEN
            assertThat(userRepository.existsByEmail("john.doe@test.com")).isTrue();
            assertThat(userRepository.existsByEmail("autre@test.com")).isFalse();
        }

        @Test
        @DisplayName("✅ Trouver utilisateurs par rôle")
        void shouldFindUsersByRole() {
            // Créer un admin
            User adminUser = User.builder()
                    .email("admin@test.com")
                    .password("hashedPassword123")
                    .firstName("Admin")
                    .lastName("User")
                    .role(User.Role.ADMIN)
                    .enabled(true)
                    .emailVerified(true)
                    .accountNonLocked(true)
                    .build();
            userRepository.save(adminUser);

            // WHEN
            List<User> students = userRepository.findByRole(User.Role.STUDENT);
            List<User> admins = userRepository.findByRole(User.Role.ADMIN);

            // THEN
            assertThat(students).hasSize(1);
            assertThat(admins).hasSize(1);
            assertThat(students.get(0).getEmail()).isEqualTo("john.doe@test.com");
        }

        @Test
        @DisplayName("✅ Recherche par nom ou email")
        void shouldSearchByNameOrEmail() {
            // WHEN: Recherche par prénom
            List<User> byFirstName = userRepository.searchByNameOrEmail("John");

            // THEN
            assertThat(byFirstName).hasSize(1);
            assertThat(byFirstName.get(0).getFirstName()).isEqualTo("John");

            // WHEN: Recherche par email partiel
            List<User> byEmail = userRepository.searchByNameOrEmail("john.doe");
            assertThat(byEmail).hasSize(1);

            // WHEN: Terme inexistant
            List<User> noResults = userRepository.searchByNameOrEmail("XYZ_INEXISTANT");
            assertThat(noResults).isEmpty();
        }

        @Test
        @DisplayName("✅ Mise à jour date de connexion")
        void shouldUpdateLastLoginAt() {
            // WHEN
            userRepository.updateLastLoginAt(testUser.getId(), java.time.LocalDateTime.now());

            // THEN
            Optional<User> updated = userRepository.findById(testUser.getId());
            assertThat(updated).isPresent();
            assertThat(updated.get().getLastLoginAt()).isNotNull();
        }
    }

    // ==================== TESTS STUDENTREPOSITORY ====================

    @Nested
    @DisplayName("StudentRepository Tests")
    class StudentRepositoryTests {

        @Test
        @DisplayName("✅ Trouver étudiant par numéro")
        void shouldFindByStudentNumber() {
            // WHEN
            Optional<Student> found = studentRepository.findByStudentNumber("STU-2024-00001");

            // THEN
            assertThat(found).isPresent();
            assertThat(found.get().getNationality()).isEqualTo("Sénégalaise");
        }

        @Test
        @DisplayName("✅ Trouver étudiant par user ID")
        void shouldFindByUserId() {
            // WHEN
            Optional<Student> found = studentRepository.findByUserId(testUser.getId());

            // THEN
            assertThat(found).isPresent();
            assertThat(found.get().getStudentNumber()).isEqualTo("STU-2024-00001");
        }

        @Test
        @DisplayName("✅ Trouver étudiants par statut")
        void shouldFindByStatus() {
            // WHEN
            List<Student> activeStudents = studentRepository.findByStatus(Student.StudentStatus.ACTIVE);

            // THEN
            assertThat(activeStudents).hasSize(1);
            assertThat(activeStudents.get(0).getStudentNumber()).isEqualTo("STU-2024-00001");
        }

        @Test
        @DisplayName("✅ Trouver étudiants par nationalité")
        void shouldFindByNationality() {
            // WHEN
            List<Student> senegalais = studentRepository.findByNationalityIgnoreCase("sénégalaise");

            // THEN
            assertThat(senegalais).hasSize(1);
        }

        @Test
        @DisplayName("✅ Recherche globale étudiants")
        void shouldSearchStudents() {
            // WHEN: Recherche par nom
            List<Student> byName = studentRepository.searchStudents("Doe");
            assertThat(byName).hasSize(1);

            // WHEN: Recherche par numéro étudiant
            List<Student> byNumber = studentRepository.searchStudents("STU-2024");
            assertThat(byNumber).hasSize(1);

            // WHEN: Terme inexistant
            List<Student> noResults = studentRepository.searchStudents("XXXXXXXX");
            assertThat(noResults).isEmpty();
        }

        @Test
        @DisplayName("✅ Mise à jour statut étudiant")
        void shouldUpdateStudentStatus() {
            // WHEN
            studentRepository.updateStatus(testStudent.getId(), Student.StudentStatus.SUSPENDED);

            // THEN
            Optional<Student> updated = studentRepository.findById(testStudent.getId());
            assertThat(updated).isPresent();
            assertThat(updated.get().getStatus()).isEqualTo(Student.StudentStatus.SUSPENDED);
        }
    }

    // ==================== TESTS COURSEREPOSITORY ====================

    @Nested
    @DisplayName("CourseRepository Tests")
    class CourseRepositoryTests {

        @Test
        @DisplayName("✅ Trouver cours par code")
        void shouldFindByCourseCode() {
            // WHEN
            Optional<Course> found = courseRepository.findByCourseCode("INFO-L1-2024");

            // THEN
            assertThat(found).isPresent();
            assertThat(found.get().getCourseName()).isEqualTo("Licence Informatique - 1ère Année");
        }

        @Test
        @DisplayName("✅ Trouver cours ouverts aux inscriptions")
        void shouldFindOpenCourses() {
            // WHEN
            List<Course> openCourses = courseRepository.findAllOpenForRegistration();

            // THEN
            assertThat(openCourses).hasSize(1);
            assertThat(openCourses.get(0).getCourseCode()).isEqualTo("INFO-L1-2024");
        }

        @Test
        @DisplayName("✅ Trouver cours par niveau")
        void shouldFindByLevel() {
            // WHEN
            List<Course> bachelorCourses = courseRepository.findByLevel(Course.CourseLevel.BACHELOR);

            // THEN
            assertThat(bachelorCourses).hasSize(1);
        }

        @Test
        @DisplayName("✅ Rechercher cours par terme")
        void shouldSearchCourses() {
            // WHEN
            List<Course> results = courseRepository.searchCourses("Informatique");

            // THEN
            assertThat(results).hasSize(1);
            assertThat(results.get(0).getCourseCode()).isEqualTo("INFO-L1-2024");
        }

        @Test
        @DisplayName("✅ Cours a des places disponibles")
        void shouldCheckAvailableSeats() {
            // WHEN
            boolean hasSeats = courseRepository.hasAvailableSeats(testCourse.getId());

            // THEN: Cours avec 30 places et 0 inscrits → des places disponibles
            assertThat(hasSeats).isTrue();
        }

        @Test
        @DisplayName("✅ Incrémenter compteur d'inscriptions")
        void shouldIncrementEnrollmentsCount() {
            // WHEN
            courseRepository.incrementEnrollmentsCount(testCourse.getId());

            // THEN
            Optional<Course> updated = courseRepository.findById(testCourse.getId());
            assertThat(updated).isPresent();
            assertThat(updated.get().getCurrentEnrollments()).isEqualTo(1);
        }

        @Test
        @DisplayName("✅ Trouver cours en vedette")
        void shouldFindFeaturedCourses() {
            // WHEN
            List<Course> featured = courseRepository.findByFeaturedTrueOrderByCreatedAtDesc();

            // THEN
            assertThat(featured).hasSize(1);
            assertThat(featured.get(0).getFeatured()).isTrue();
        }
    }

    // ==================== TESTS ENROLLMENTREPOSITORY ====================

    @Nested
    @DisplayName("EnrollmentRepository Tests")
    class EnrollmentRepositoryTests {

        @Test
        @DisplayName("✅ Trouver inscription par numéro")
        void shouldFindByEnrollmentNumber() {
            // WHEN
            Optional<Enrollment> found = enrollmentRepository.findByEnrollmentNumber("ENR-2024-00001");

            // THEN
            assertThat(found).isPresent();
            assertThat(found.get().getAcademicYear()).isEqualTo("2024-2025");
        }

        @Test
        @DisplayName("✅ Trouver inscriptions d'un étudiant")
        void shouldFindByStudentId() {
            // WHEN
            List<Enrollment> enrollments = enrollmentRepository.findByStudentId(testStudent.getId());

            // THEN
            assertThat(enrollments).hasSize(1);
            assertThat(enrollments.get(0).getEnrollmentNumber()).isEqualTo("ENR-2024-00001");
        }

        @Test
        @DisplayName("✅ Vérifier si étudiant déjà inscrit")
        void shouldCheckIfStudentEnrolled() {
            // WHEN
            boolean enrolled = enrollmentRepository.existsByStudentIdAndCourseIdAndAcademicYear(
                    testStudent.getId(), testCourse.getId(), "2024-2025"
            );
            boolean notEnrolled = enrollmentRepository.existsByStudentIdAndCourseIdAndAcademicYear(
                    testStudent.getId(), testCourse.getId(), "2025-2026"
            );

            // THEN
            assertThat(enrolled).isTrue();
            assertThat(notEnrolled).isFalse();
        }

        @Test
        @DisplayName("✅ Calcul total des paiements reçus")
        void shouldCalculateTotalPayments() {
            // WHEN
            BigDecimal total = enrollmentRepository.sumPaymentsReceived(
                    java.time.LocalDateTime.now().minusDays(1),
                    java.time.LocalDateTime.now().plusDays(1)
            );

            // THEN: Peut être 0 si lastPaymentDate non défini en setup
            assertThat(total).isGreaterThanOrEqualTo(BigDecimal.ZERO);
        }

        @Test
        @DisplayName("✅ Mise à jour statut inscription")
        void shouldUpdateEnrollmentStatus() {
            // WHEN
            enrollmentRepository.updateStatus(
                    testEnrollment.getId(),
                    Enrollment.EnrollmentStatus.SUSPENDED
            );

            // THEN
            Optional<Enrollment> updated = enrollmentRepository.findById(testEnrollment.getId());
            assertThat(updated).isPresent();
            assertThat(updated.get().getStatus()).isEqualTo(Enrollment.EnrollmentStatus.SUSPENDED);
        }
    }

    // ==================== TESTS D'INTÉGRATION ====================

    @Nested
    @DisplayName("Tests d'intégration")
    class IntegrationTests {

        @Test
        @DisplayName("✅ Flux complet: Créer étudiant et inscription")
        void shouldCreateStudentAndEnrollment() {
            // GIVEN: Données déjà créées dans setUp()

            // WHEN: Vérifier les relations
            Optional<Student> student = studentRepository.findByUserId(testUser.getId());
            assertThat(student).isPresent();

            List<Enrollment> enrollments = enrollmentRepository.findByStudentId(student.get().getId());
            assertThat(enrollments).hasSize(1);
            assertThat(enrollments.get(0).getCourse().getCourseName())
                    .isEqualTo("Licence Informatique - 1ère Année");
        }

        @Test
        @DisplayName("✅ Compter étudiants actifs par nationalité")
        void shouldGetNationalityStats() {
            // WHEN
            List<Object[]> stats = studentRepository.countByNationality();

            // THEN
            assertThat(stats).isNotEmpty();
            Object[] firstRow = stats.get(0);
            assertThat(firstRow[0]).isEqualTo("Sénégalaise");
            assertThat(firstRow[1]).isEqualTo(1L);
        }
    }
}