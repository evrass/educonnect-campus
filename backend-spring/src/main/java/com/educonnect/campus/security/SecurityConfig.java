package com.educonnect.campus.security;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * CONFIGURATION SPRING SECURITY
 *
 * Cette classe configure toute la sécurité de l'application:
 * - Authentification JWT (stateless)
 * - Autorisation par rôles
 * - Endpoints publics vs protégés
 * - Chiffrement des mots de passe (BCrypt)
 *
 * IMPORTANT:
 * - JWT = Stateless (pas de session serveur)
 * - CSRF désactivé (car stateless + JWT)
 * - Cors configuré séparément
 *
 * @author EduConnect Team
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity  // Active @PreAuthorize, @Secured, etc.
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthFilter;
    private final UserDetailsService userDetailsService;

    /**
     * Configuration principale de la sécurité.
     *
     * Définit:
     * - Quels endpoints sont publics
     * - Quels endpoints nécessitent une authentification
     * - Les rôles requis par endpoint
     *
     * @param http HttpSecurity builder
     * @return SecurityFilterChain configurée
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // 1. CSRF - Désactivé car on utilise JWT (stateless)
                .csrf(AbstractHttpConfigurer::disable)

                // 2. AUTORISATION DES REQUÊTES
                .authorizeHttpRequests(auth -> auth
                        // ==================== ENDPOINTS PUBLICS ====================
                        // Accessibles sans authentification
                        .requestMatchers(
                                "/api/auth/**",           // Login, register, refresh
                                "/api/public/**",         // Endpoints publics
                                "/actuator/health",       // Health check
                                "/swagger-ui/**",         // Documentation Swagger
                                "/v3/api-docs/**",        // OpenAPI
                                "/swagger-resources/**",
                                "/h2-console/**"          // Console H2 (dev uniquement)
                        ).permitAll()

                        // ==================== ENDPOINTS ADMIN ====================
                        // Accessibles uniquement par les ADMIN
                        .requestMatchers("/api/admin/**").hasRole("ADMIN")

                        // ==================== ENDPOINTS ÉTUDIANTS ====================
                        // Accessibles par les STUDENT et ADMIN
                        .requestMatchers(
                                "/api/students/me",           // Profil de l'étudiant connecté
                                "/api/enrollments/my-enrollments"  // Inscriptions de l'étudiant
                        ).hasAnyRole("STUDENT", "ADMIN")

                        // ==================== COURS ====================
                        // Lecture: Tout le monde authentifié
                        // Création/Modification: ADMIN seulement
                        .requestMatchers("/api/courses").authenticated()
                        .requestMatchers("/api/courses/{id}").authenticated()

                        // ==================== INSCRIPTIONS ====================
                        // Les étudiants peuvent créer leurs inscriptions
                        // Les admins peuvent tout voir et modifier
                        .requestMatchers("/api/enrollments/**").authenticated()

                        // ==================== AUTRES ====================
                        // Tout le reste nécessite une authentification
                        .anyRequest().authenticated()
                )

                // 3. GESTION DES SESSIONS
                // Stateless: pas de session serveur (JWT uniquement)
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )

                // 4. AUTHENTICATION PROVIDER
                // Utilise notre provider personnalisé
                .authenticationProvider(authenticationProvider())

                // 5. FILTRE JWT
                // Ajoute notre filtre AVANT le filtre d'authentification par défaut
                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    /**
     * Provider d'authentification.
     *
     * Utilise:
     * - UserDetailsService pour charger les utilisateurs
     * - PasswordEncoder pour vérifier les mots de passe
     *
     * @return AuthenticationProvider configuré
     */
    @Bean
    public AuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
        authProvider.setUserDetailsService(userDetailsService);
        authProvider.setPasswordEncoder(passwordEncoder());
        return authProvider;
    }

    /**
     * Authentication Manager.
     *
     * Utilisé pour authentifier les utilisateurs manuellement
     * (dans le AuthController lors du login).
     *
     * @param config Configuration
     * @return AuthenticationManager
     */
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    /**
     * Encodeur de mot de passe.
     *
     * Utilise BCrypt avec un "strength" de 10 (par défaut).
     *
     * IMPORTANT:
     * - BCrypt est un algorithme de hashing lent (volontairement)
     * - Résistant aux attaques brute-force
     * - Chaque hash est unique (salt aléatoire)
     *
     * Exemple d'utilisation:
     *   String hashed = passwordEncoder.encode("MyPassword123");
     *   boolean matches = passwordEncoder.matches("MyPassword123", hashed);
     *
     * @return BCryptPasswordEncoder
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}