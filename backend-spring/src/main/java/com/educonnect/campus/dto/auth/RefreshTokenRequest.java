package com.educonnect.campus.dto.auth;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO REFRESHTOKENREQUEST - Rafraîchir le token JWT
 *
 * Utilisé pour obtenir un nouveau token d'accès
 * sans avoir à se reconnecter.
 *
 * Exemple d'utilisation:
 * POST /api/auth/refresh
 * {
 *   "refreshToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
 * }
 *
 * @author EduConnect Team
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RefreshTokenRequest {

    /**
     * Token de rafraîchissement
     */
    @NotBlank(message = "Le refresh token est obligatoire")
    private String refreshToken;
}