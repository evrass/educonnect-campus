detailsserviceimpl · JAVA
        Copier

        package com.educonnect.campus.security;

import com.educonnect.campus.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

/**
 * SERVICE USERDETAILS - Charge les utilisateurs depuis la DB
 *
 * Implémente l'interface UserDetailsService de Spring Security.
 * Cette interface a une seule méthode: loadUserByUsername()
 *
 * Spring Security appelle automatiquement ce service pour:
 * - Charger l'utilisateur lors du login
 * - Valider le JWT (vérifier que l'utilisateur existe toujours)
 *
 * @author EduConnect Team
 */
@Service
@RequiredArgsConstructor
public class UserDetailsServiceImpl implements UserDetailsService {

    private final UserRepository userRepository;

    /**
     * Charge un utilisateur par son username (email dans notre cas).
     *
     * Appelé automatiquement par Spring Security:
     * 1. Lors du login (AuthenticationProvider)
     * 2. Par le JwtAuthenticationFilter pour valider le token
     *
     * @param username L'email de l'utilisateur
     * @return UserDetails (notre entité User implémente cette interface)
     * @throws UsernameNotFoundException Si l'utilisateur n'existe pas
     */
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        return userRepository.findByEmail(username)
                .orElseThrow(() -> new UsernameNotFoundException(
                        "Utilisateur non trouvé avec l'email: " + username
                ));
    }
}