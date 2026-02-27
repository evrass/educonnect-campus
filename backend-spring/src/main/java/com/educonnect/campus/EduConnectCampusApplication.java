package com.educonnect.campus;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.scheduling.annotation.EnableAsync;

/**
 * CLASSE PRINCIPALE DE L'APPLICATION EDUCONNECT CAMPUS
 *
 * Cette classe démarre l'application Spring Boot.
 *
 * @SpringBootApplication: Active la configuration automatique de Spring Boot
 * @EnableJpaAuditing: Active l'audit automatique des entités (createdAt, updatedAt)
 * @EnableCaching: Active le système de cache avec Redis
 * @EnableAsync: Active l'exécution asynchrone de méthodes
 *
 * @author EduConnect Team
 * @version 1.0.0
 */
@SpringBootApplication
@EnableJpaAuditing
@EnableCaching
@EnableAsync
public class EduConnectCampusApplication {

    /**
     * Point d'entrée de l'application
     *
     * Exécuter avec: mvn spring-boot:run
     * Ou via IDE: Run cette classe
     *
     * L'application démarre sur: http://localhost:8080
     *
     * @param args Arguments en ligne de commande
     */
    public static void main(String[] args) {
        // Démarrer l'application Spring Boot
        SpringApplication.run(EduConnectCampusApplication.class, args);

        // Message de bienvenue dans la console
        System.out.println("\n" +
                "╔═══════════════════════════════════════════════════════╗\n" +
                "║                                                       ║\n" +
                "║     🎓 EDUCONNECT CAMPUS - Backend Started 🎓       ║\n" +
                "║                                                       ║\n" +
                "║  API:     http://localhost:8080                      ║\n" +
                "║  Swagger: http://localhost:8080/swagger-ui.html      ║\n" +
                "║  Health:  http://localhost:8080/actuator/health      ║\n" +
                "║                                                       ║\n" +
                "╚═══════════════════════════════════════════════════════╝\n"
        );
    }
}