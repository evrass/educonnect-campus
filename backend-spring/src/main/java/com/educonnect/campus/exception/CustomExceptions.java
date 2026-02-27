package com.educonnect.campus.exception;

/**
 * EXCEPTION - Ressource non trouvée (404)
 *
 * Lancée quand une entité n'existe pas en base de données.
 *
 * Exemple:
 *   throw new NotFoundException("Étudiant non trouvé avec l'ID: " + id);
 *
 * @author EduConnect Team
 */
public class NotFoundException extends RuntimeException {
    public NotFoundException(String message) {
        super(message);
    }
}

/**
 * EXCEPTION - Requête invalide (400)
 *
 * Lancée quand les données fournies sont invalides.
 *
 * Exemple:
 *   throw new BadRequestException("Le mot de passe ne correspond pas");
 *
 * @author EduConnect Team
 */
class BadRequestException extends RuntimeException {
    public BadRequestException(String message) {
        super(message);
    }
}

/**
 * EXCEPTION - Conflit (409)
 *
 * Lancée quand il y a un conflit de données (doublon, etc.).
 *
 * Exemple:
 *   throw new ConflictException("Cet email est déjà utilisé");
 *
 * @author EduConnect Team
 */
class ConflictException extends RuntimeException {
    public ConflictException(String message) {
        super(message);
    }
}

/**
 * EXCEPTION - Non autorisé (401)
 *
 * Lancée quand l'authentification a échoué.
 *
 * Exemple:
 *   throw new UnauthorizedException("Identifiants invalides");
 *
 * @author EduConnect Team
 */
class UnauthorizedException extends RuntimeException {
    public UnauthorizedException(String message) {
        super(message);
    }
}

/**
 * EXCEPTION - Accès refusé (403)
 *
 * Lancée quand l'utilisateur n'a pas les permissions.
 *
 * Exemple:
 *   throw new ForbiddenException("Vous n'avez pas accès à cette ressource");
 *
 * @author EduConnect Team
 */
class ForbiddenException extends RuntimeException {
    public ForbiddenException(String message) {
        super(message);
    }
}