package com.educonnect.campus.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import java.security.Key;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

/**
 * SERVICE JWT - Génération et validation des tokens JWT
 *
 * Ce service gère:
 * - Génération de tokens d'accès
 * - Génération de refresh tokens
 * - Validation des tokens
 * - Extraction des informations (email, expiration, etc.)
 *
 * IMPORTANT:
 * - Les tokens sont signés avec HS256 (HMAC-SHA256)
 * - La clé secrète doit faire au moins 256 bits (32 caractères)
 * - Les tokens expirent après 24h par défaut
 *
 * @author EduConnect Team
 */
@Service
public class JwtService {

    /**
     * Clé secrète pour signer les tokens
     * Chargée depuis application.properties
     *
     * IMPORTANT EN PRODUCTION:
     * - Utiliser une clé forte (au moins 32 caractères aléatoires)
     * - Stocker dans des variables d'environnement, pas en dur
     * - Générer avec: openssl rand -base64 64
     */
    @Value("${jwt.secret}")
    private String secretKey;

    /**
     * Durée de validité du token d'accès (en millisecondes)
     * Par défaut: 86400000 ms = 24 heures
     */
    @Value("${jwt.expiration}")
    private Long jwtExpiration;

    /**
     * Durée de validité du refresh token (en millisecondes)
     * Par défaut: 604800000 ms = 7 jours
     */
    @Value("${jwt.refresh.expiration:604800000}")
    private Long refreshExpiration;

    // ==================== GÉNÉRATION DE TOKENS ====================

    /**
     * Génère un token JWT pour un utilisateur.
     *
     * Usage:
     *   String token = jwtService.generateToken(userDetails);
     *
     * @param userDetails L'utilisateur (Spring Security UserDetails)
     * @return Token JWT
     */
    public String generateToken(UserDetails userDetails) {
        return generateToken(new HashMap<>(), userDetails);
    }

    /**
     * Génère un token avec des claims personnalisés.
     *
     * Usage:
     *   Map<String, Object> claims = new HashMap<>();
     *   claims.put("role", "STUDENT");
     *   claims.put("userId", 123L);
     *   String token = jwtService.generateToken(claims, userDetails);
     *
     * @param extraClaims Claims additionnels à inclure
     * @param userDetails L'utilisateur
     * @return Token JWT
     */
    public String generateToken(
            Map<String, Object> extraClaims,
            UserDetails userDetails
    ) {
        return buildToken(extraClaims, userDetails, jwtExpiration);
    }

    /**
     * Génère un refresh token.
     *
     * @param userDetails L'utilisateur
     * @return Refresh token JWT
     */
    public String generateRefreshToken(UserDetails userDetails) {
        return buildToken(new HashMap<>(), userDetails, refreshExpiration);
    }

    /**
     * Construit un token JWT.
     *
     * @param extraClaims Claims personnalisés
     * @param userDetails Utilisateur
     * @param expiration  Durée de validité
     * @return Token JWT
     */
    private String buildToken(
            Map<String, Object> extraClaims,
            UserDetails userDetails,
            long expiration
    ) {
        return Jwts
                .builder()
                .setClaims(extraClaims)
                .setSubject(userDetails.getUsername())  // Email de l'utilisateur
                .setIssuedAt(new Date(System.currentTimeMillis()))
                .setExpiration(new Date(System.currentTimeMillis() + expiration))
                .signWith(getSignInKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    // ==================== VALIDATION ====================

    /**
     * Vérifie si un token est valide pour un utilisateur donné.
     *
     * Usage:
     *   boolean isValid = jwtService.isTokenValid(token, userDetails);
     *
     * @param token       Le token JWT
     * @param userDetails L'utilisateur à vérifier
     * @return true si valide, false sinon
     */
    public boolean isTokenValid(String token, UserDetails userDetails) {
        final String username = extractUsername(token);
        return (username.equals(userDetails.getUsername())) && !isTokenExpired(token);
    }

    /**
     * Vérifie si un token est expiré.
     *
     * @param token Le token JWT
     * @return true si expiré
     */
    public boolean isTokenExpired(String token) {
        return extractExpiration(token).before(new Date());
    }

    // ==================== EXTRACTION DES INFORMATIONS ====================

    /**
     * Extrait le nom d'utilisateur (email) du token.
     *
     * Usage:
     *   String email = jwtService.extractUsername(token);
     *
     * @param token Le token JWT
     * @return Email de l'utilisateur
     */
    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    /**
     * Extrait la date d'expiration du token.
     *
     * @param token Le token JWT
     * @return Date d'expiration
     */
    public Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }

    /**
     * Extrait un claim spécifique du token.
     *
     * @param token          Le token JWT
     * @param claimsResolver Fonction pour extraire le claim
     * @param <T>            Type du claim
     * @return Valeur du claim
     */
    public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }

    /**
     * Extrait tous les claims du token.
     *
     * @param token Le token JWT
     * @return Tous les claims
     */
    private Claims extractAllClaims(String token) {
        return Jwts
                .parserBuilder()
                .setSigningKey(getSignInKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    /**
     * Récupère la clé de signature.
     *
     * @return Clé de signature
     */
    private Key getSignInKey() {
        byte[] keyBytes = Decoders.BASE64.decode(secretKey);
        return Keys.hmacShaKeyFor(keyBytes);
    }

    /**
     * Calcule le temps restant avant expiration (en secondes).
     *
     * @param token Le token JWT
     * @return Secondes restantes avant expiration
     */
    public long getTokenRemainingTime(String token) {
        Date expiration = extractExpiration(token);
        long now = System.currentTimeMillis();
        long expirationTime = expiration.getTime();
        return (expirationTime - now) / 1000;  // Convertir en secondes
    }
}