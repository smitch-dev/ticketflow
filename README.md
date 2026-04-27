# TicketFlow - Microservices Ecosystem

TicketFlow est une architecture microservices robuste conçue pour la gestion de tickets, intégrant une sécurité centralisée, une communication asynchrone et une gestion documentaire cloud-native.

## Architecture du Système

Le système est composé des modules suivants :

* **Discovery Server (Netflix Eureka)** : Service registry pour la localisation dynamique des instances.
* **Config Server** : Gestion centralisée des configurations via Spring Cloud Config.
* **API Gateway** : Point d'entrée unique sécurisé avec Spring Cloud Gateway.
* **User Service** : Gestion des utilisateurs et synchronisation avec **Keycloak**.
* **Ticket Service** : Coeur métier pour la création et le suivi des tickets.
* **Document Service** : Gestion des fichiers via **MinIO** (compatible S3).
* **Notification Service** : Service d'alerte consommant les événements **Kafka**.



---

## Stack Technique

* **Backend** : Java 17, Spring Boot 3.2.4, Spring Cloud
* **Sécurité** : Keycloak (OAuth2, OIDC, RBAC)
* **Base de données** : PostgreSQL (username:postgres, password: jjk)
* **Message Broker** : Zookeper , Apache Kafka
* **Stockage d'objets** : MinIO
* **Observabilité** : Prometheus , zipkin
* **Conteneurisation** : Docker & Docker Compose

---

## Installation et Démarrage

### 1. Prérequis
* Docker engine & Docker Compose installés.
* Java 17 (si exécution locale hors Docker).
* Maven.

### 2. Lancement de l'infrastructure
Depuis la racine du projet, lancez tous les services d'infrastructure (DB, Kafka, Keycloak, MinIO) :
```bash
docker-compose up -d


### 3. contraintes eventuelles
apres avoir lancer l'infrastructure , je recommande de patienter entre 2 a 5min , le temps que tous les services s'accomode parfaitement et demarrent completement.
### 4. test:
postman, jwt.io

au sein de postgreSql, assurez vous au prealable de configurer le schema "postgres" avec le mot de passe "jjk" comme inclu dans le docker-compose. 



3. Configuration de Keycloak
Accédez à http://localhost:8080 (admin/admin).

Importez le fichier keycloak/realm-export.json pour configurer automatiquement le Realm ticketflow-realm, les clients et les rôles (ADMIN, USER).

4. Compilation et lancement des services
### 🚀 Démarrage Ultra-Rapide (One-Shot)

Pour lancer l'intégralité de l'écosystème (Infrastructure + 7 Microservices), une seule commande suffit :

```bash
docker-compose up -d --build


Sécurité & RBAC
Le système implémente un contrôle d'accès basé sur les rôles (RBAC) :

ADMIN : Accès complet à la gestion des utilisateurs et rapports.

USER : Peut créer des tickets et gérer ses propres documents.

L'API Gateway valide les Jetons JWT émis par Keycloak avant de propager l'identité aux services internes.

Flux d'événements (Kafka)
User Created : Le User Service émet un événement vers Kafka.

Notification : Le Notification Service consomme l'événement pour envoyer un email de bienvenue.

Ticket Status : Chaque changement de statut de ticket génère un message pour suivi en temps réel.

Gestion Documentaire
Les documents (pieces jointes des tickets) sont stockés dans MinIO. Le Document Service génère des métadonnées stockées en base de données tout en garantissant que les fichiers physiques sont isolés et sécurisés.

Auteur
Smitch Dev (Java Technical Architect)

GitHub: @smitch-dev

Docker: @smitchdev