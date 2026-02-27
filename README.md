EduConnect Campus - Plateforme SaaS Éducative

Système complet de gestion universitaire pour étudiants internationaux

Afficher l'image
Afficher l'image
Afficher l'image
Afficher l'image
📖 Table des Matières

Vue d'ensemble
Fonctionnalités
Architecture
Technologies
Installation
Documentation
Progression
Contribution

🎯 Vue d'ensemble
EduConnect Campus est une plateforme SaaS moderne conçue pour digitaliser et automatiser les processus universitaires pour les étudiants internationaux. Le système couvre l'ensemble du parcours étudiant, de l'inscription au paiement des frais de scolarité.
Problèmes Résolus
✅ Inscription simplifiée - Formulaires en ligne, upload de documents, validation automatique
✅ Paiements multidevises - Support EUR, USD, GBP, CAD, XOF avec conversion automatique
✅ Notifications temps réel - Email, SMS, push notifications pour chaque étape
✅ Sécurité renforcée - Chiffrement AES-256 pour documents sensibles, JWT pour authentification
✅ Gestion centralisée - Dashboard admin pour gérer étudiants, cours, paiements
⚡ Fonctionnalités
Pour les Étudiants

📝 Inscription en ligne avec upload de documents
💳 Paiement sécurisé multidevise (Stripe, PayPal)
📚 Consultation des cours disponibles et inscription
📄 Téléchargement de documents officiels (attestations, relevés)
🔔 Notifications en temps réel (email, SMS, push)
📊 Tableau de bord personnel

Pour l'Administration

👥 Gestion complète des étudiants
📚 Gestion des cours et programmes
✅ Validation des documents et inscriptions
💰 Suivi des paiements et facturation
📈 Statistiques et rapports
🔐 Contrôle d'accès par rôles (RBAC)

Sécurité

🔐 Authentification JWT avec refresh tokens
🔒 Chiffrement AES-256 des données sensibles (passeports, relevés)
🛡️ Protection CORS et CSRF
📝 Audit trail complet
🚫 Rate limiting et protection DDoS

🏗
Composants Principaux
ComposantTechnologieRôleBackend APISpring Boot 3.2API REST, authentification, CRUDNotification ServiceNode.js + ExpressEmails, SMS, WebSocketPayment ServiceNode.js + ExpressStripe, PayPal, multidevisesMessage BrokerRabbitMQCommunication inter-servicesBase PrincipalePostgresSQL 15Données étudiants, coursBase LogsMongoDB 6Notifications, transactionsCacheRedis 7Sessions, rate limiting
🛠️ Technologies
Backend

Spring Boot 3.2.2 - Framework Java principal
Spring Security - Authentification et autorisation
Spring Data JPA - ORM et accès aux données
Hibernate - Mapping objet-relationnel
Lombok - Réduction du code boilerplate
MapStruct - Mapping DTO ↔ Entity

Microservices

Node.js 18+ - Runtime JavaScript
Express.js - Framework web
Socket.io - WebSocket temps réel
NodeMailer - Envoi d'emails
Twilio - Envoi de SMS
Stripe SDK - Intégration paiements
PayPal SDK - Alternative paiements

Bases de Données

PostgresSQL 15 - Base relationnelle principale
MongoDB 6 - Base NoSQL pour logs
Redis 7 - Cache en mémoire

Infrastructure

RabbitMQ - Message broker AMQP
Docker - Conteneurisation
Nginx - Reverse proxy et load balancer
Git - Contrôle de version

Sécurité

JWT (JSON Web Tokens) - Authentification stateless
BCrypt - Hashing des mots de passe
AES-256 - Chiffrement des documents
HTTPS/TLS - Chiffrement des communications

Frontend (à venir)

Next.js 14 - Framework React
TypeScript - Typage statique
Tailwind CSS - Styling
Axios - Requêtes HTTP

Mobile (à venir)

Swift - iOS natif
SwiftUI - Interface déclarative

📦 Installation
Prérequis

Make sure you have installed:

Java JDK 17+
Maven 3.8+
Node.js 18+
PostgresSQL 15+
MongoDB 6+
Redis 7+
RabbitMQ 3.12+

Installation Rapide (Docker)
bash# Cloner le repository
git clone https://github.com/votre-username/educonnect-campus.git
cd educonnect-campus

# Démarrer tous les services avec Docker Compose
docker-compose up -d

# L'application sera disponible sur:
# - Backend API: http://localhost:8080
# - Swagger UI: http://localhost:8080/swagger-ui.html
# - Notification Service: http://localhost:3001
# - Payment Service: http://localhost:3002
Installation Manuelle
1. Backend Spring Boot
   bashed backend-spring

# Éditer application.properties avec vos configurations
nano src/main/resources/application.properties

# Compiler et lancer
mvn clean install
mvn spring-boot:run
1. Microservice Notifications
   bashed microservices/notification-service

# Installer les dépendances
npm install

# Configurer les variables d'environnement
cp .env.example .env
nano .env

# Démarrer
npm run dev
1. Microservice Paiements
   bashed microservices/payment-service

npm install
cp .env.example .env
nano .env
npm run dev
Variables d'Environnement
Créer un fichier .env à la racine avec:
env# Base de données
DB_HOST=localhost
DB_PORT=5432
DB_NAME=educonnect_db
DB_USER=educonnect_user
DB_PASSWORD=VotreMotDePasse123!

# JWT
JWT_SECRET=VotreCleSecreteTresFortePourJWT
JWT_EXPIRATION=86400000

# Chiffrement
AES_ENCRYPTION_KEY=VotreCleAES256TresForte

# Email (Gmail exemple)
SMTP_HOST=smtp.gmail.com
SMTP_PORT=587
SMTP_USER=votre-email@gmail.com
SMTP_PASSWORD=votre-mot-de-passe-app

# SMS (Twilio)
TWILIO_ACCOUNT_SID=votre-account-sid
TWILIO_AUTH_TOKEN=votre-auth-token
TWILIO_PHONE_NUMBER=+1234567890

# Paiements
STRIPE_SECRET_KEY=sk_test_...
STRIPE_PUBLISHABLE_KEY=pk_test_...
PAYPAL_CLIENT_ID=votre-client-id
PAYPAL_SECRET=votre-secret

# RabbitMQ
RABBITMQ_HOST=localhost
RABBITMQ_PORT=5672
RABBITMQ_USER=guest
RABBITMQ_PASSWORD=guest
📚 Documentation
Consultez les guides détaillés dans l'ordre:

01-ARCHITECTURE.md - Architecture complète du système
02-INSTALLATION.md - Guide d'installation pas à pas
03-GUIDE-DEMARRAGE.md - Démarrage et prochaines étapes
API Documentation - Swagger UI: http://localhost:8080/swagger-ui.html

Service Paiements

Stripe
PayPal
Multidevises


🧪 Tests
Backend
bashed backend-spring
mvn test
Microservices
bashed microservices/notification-service
npm test

cd ../payment-service
npm test
Coverage
bushman clean test jacoco:report
🚀 Déploiement
Docker Compose (Production)
bash docker-compose -f docker-compose.prod.yml up -d
Kubernetes (Future)
bashfulness apply -f k8s/
🤝 Contribution
Les contributions sont les bienvenues! Pour contribuer:

Fork le projet
Créer une branche (git checkout -b feature/AmazingFeature)
Commit les changements (git commit -m 'Add some AmazingFeature')
Push vers la branche (git push origin feature/AmazingFeature)
Ouvrir une Pull Request

📄 Licence
Ce projet est sous licence MIT. Voir le fichier LICENSE pour plus de détails.
👥 Équipe

Lead Developer - Backend & Architecture
Frontend Developer - Next.js & UI/UX
DevOps - Infrastructure & Déploiement

📞 Contact

Email: contact@educonnect.campus
Website: https://educonnect.campus
GitHub: https://github.com/educonnect-campus

🙏 Remerciements

Spring Boot
Node.js
PostgresSQL
RabbitMQ
Tous les contributeurs open-source# educonnect-campus
# evrass-educonnect-campus
