package com.educonnect.campus.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * FILTRE JWT - Intercepte les requêtes et valide les tokens
 *
 * Ce filtre s'exécute à CHAQUE requête HTTP et:
 * 1. Extrait le token JWT du header Authorization
 * 2. Valide le token
 * 3. Charge l'utilisateur depuis la DB
 * 4. Configure le contexte de sécurité Spring
 *
 * Format du header Authorization:
 *   Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
 *
 * IMPORTANT:
 * - Ce filtre s'exécute AVANT tous les autres filtres Spring Security
 * - OncePerRequestFilter garantit une seule exécution par requête
 *
 * @author EduConnect Team
 */
@Component
@RequiredArgsConstructor
@Slf4j  // Pour les logs (SLF4J avec Lombok)
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final UserDetailsService userDetailsService;

    /**
     * Méthode principale du filtre.
     * S'exécute pour chaque requête HTTP entrante.
     *
     * @param request     La requête HTTP
     * @param response    La réponse HTTP
     * @param filterChain La chaîne de filtres Spring Security
     */
    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain
    ) throws ServletException, IOException {

        // 1. Extraire le header Authorization
        final String authHeader = request.getHeader("Authorization");
        final String jwt;
        final String userEmail;

        // 2. Vérifier que le header existe et commence par "Bearer "
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            // Pas de token → Continuer sans authentification
            // (les endpoints publics fonctionneront)
            filterChain.doFilter(request, response);
            return;
        }

        // 3. Extraire le token JWT (enlever "Bearer ")
        jwt = authHeader.substring(7);  // "Bearer " fait 7 caractères

        try {
            // 4. Extraire l'email (username) du token
            userEmail = jwtService.extractUsername(jwt);

            // 5. Si on a un email ET que l'utilisateur n'est pas déjà authentifié
            if (userEmail != null && SecurityContextHolder.getContext().getAuthentication() == null) {

                // 6. Charger l'utilisateur depuis la base de données
                UserDetails userDetails = this.userDetailsService.loadUserByUsername(userEmail);

                // 7. Valider le token
                if (jwtService.isTokenValid(jwt, userDetails)) {

                    // 8. Créer un objet Authentication
                    UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                            userDetails,
                            null,  // Pas de credentials (déjà authentifié par JWT)
                            userDetails.getAuthorities()  // Rôles de l'utilisateur
                    );

                    // 9. Ajouter les détails de la requête
                    authToken.setDetails(
                            new WebAuthenticationDetailsSource().buildDetails(request)
                    );

                    // 10. Mettre à jour le contexte de sécurité
                    SecurityContextHolder.getContext().setAuthentication(authToken);

                    log.debug("Utilisateur authentifié: {} avec rôle: {}",
                            userEmail,
                            userDetails.getAuthorities());
                } else {
                    log.warn("Token JWT invalide pour l'utilisateur: {}", userEmail);
                }
            }
        } catch (Exception e) {
            // Si le token est mal formé ou expiré, on log l'erreur
            // mais on continue le traitement (l'erreur sera gérée par Spring Security)
            log.error("Erreur lors du traitement du JWT: {}", e.getMessage());
        }

        // 11. Continuer la chaîne de filtres
        filterChain.doFilter(request, response);
    }

    /**
     * Définit les URLs à ignorer (endpoints publics).
     * Ces URLs ne seront pas filtrées par ce filtre.
     *
     * @param request La requête HTTP
     * @return true pour ignorer, false pour filtrer
     */
    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getServletPath();

        // Liste des chemins publics (pas besoin de JWT)
        return path.startsWith("/api/auth/") ||           // Endpoints d'authentification
                path.startsWith("/api/public/") ||         // Endpoints publics
                path.startsWith("/actuator/") ||           // Health checks
                path.startsWith("/swagger-ui") ||          // Documentation Swagger
                path.startsWith("/v3/api-docs") ||         // OpenAPI docs
                path.startsWith("/h2-console");            // Console H2 (dev only)
    }
}