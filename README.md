# E-Bank : parcours sécurisé de demande de crédit

Application bancaire en microservices. Un client dépose une demande de crédit depuis **Angular** ou depuis un **chatbot** (Telegram, Discord) au moyen du protocole **MCP**. Un conseiller l’accepte ou la refuse avec un motif, et le client est notifié grâce à **Apache Kafka**. Les accès sont protégés par **Keycloak**.

**Module :** Systèmes Distribués et DevOps 2026

## Sommaire
1. [Vidéo demo de l'application](#Vidéo-demo-de-l'application)
2. [Fonctionnalités](#fonctionnalités)
3. [Technologies](#technologies)
4. [Architecture](#architecture)
5. [Diagrammes](#diagrammes)
6. [Structure du projet](#structure-du-projet)
7. [Lancement](#lancement)
8. [Comptes de démonstration](#comptes-de-démonstration)
9. [Chatbots](#chatbots)
10. [API](#api)
11. [Kafka](#kafka)
12. [Sécurité](#sécurité)
13. [Captures d’écran](#captures-décran)
14. [Scénarios de test](#scénarios-de-test)
15. [Dépannage](#dépannage)
16. [Limites et perspectives](#limites-et-perspectives)

## Vidéo demo de l'application

https://github.com/user-attachments/assets/eafe4214-11d4-4ea4-9a37-46cdafebc8d6

## Fonctionnalités

| Client | Conseiller |
|---|---|
| Déposer une demande (formulaire avec confirmation) | Voir toutes les demandes |
| Déposer par Telegram ou Discord | Accepter ou refuser avec un motif |
| Lier son compte de messagerie par code | Tableau de bord : compteurs, délai moyen, filtre par période |
| Suivre ses demandes, y compris avec `/statut` | Diagrammes par statut et par canal |
| Recevoir des notifications | Consulter les comptes et interroger l’assistant IA |

**Extension choisie :** suivi des demandes par le chatbot.

**Règles métier :** montant de 1 000 à 1 000 000 MAD, durée de 6 à 360 mois, statut initial « En attente », référence `CR-XXXXXXXX`, décision définitive.

## Technologies

| Domaine | Outils |
|---|---|
| Backend | Java 21, Spring Boot 4.0.8, Spring Cloud (Gateway, Eureka, OpenFeign), Spring Data JPA, H2 |
| IA et MCP | Spring AI 2.0, Groq (`openai/gpt-oss-20b`) |
| Frontend | Angular 19, Bootstrap 5, keycloak-js, ngx-markdown |
| Sécurité | Keycloak 26.4.5, OpenID Connect, OAuth 2.0, Spring Security |
| Messagerie | Apache Kafka 4.0.0 (KRaft) |
| Environnement | Docker Compose, Maven Wrapper |

## Architecture

![Architecture de la solution](docs/architecture.png)

*Architecture de la solution*

| Service | Port | Rôle |
|---|---|---|
| `discoveryservice` | 8761 | Annuaire Eureka |
| `gatewayservice` | 9999 | Point d’entrée unique et CORS |
| `customerservice` | 8056 | Clients, outils MCP |
| `ebankservice` | 8057 | Comptes bancaires, appel Feign, outils MCP |
| `ebankbot` | 8058 | Assistant IA, Telegram, Discord, client MCP |
| `creditservice` | 8059 | Demandes, décisions, tableau de bord, liaisons, serveur MCP |
| `notificationservice` | 8060 | Consommation Kafka, notifications |
| Keycloak | 8081 | Authentification et rôles |
| Kafka | 9092 | Événements de crédit |
| Angular | 4200 | Interface web |

### Parcours de dépôt
**Angular :** connexion Keycloak → formulaire → récapitulatif → confirmation → Gateway → `creditservice` → référence.

**Chatbot :** code généré dans Angular → `/lier CODE` → `/credit` → montant → durée → `CONFIRMER` → outil MCP `deposer_demande_credit` → `creditservice` → référence.

Les deux parcours utilisent les mêmes règles de validation. L’identité vient du jeton Keycloak ou de la liaison vérifiée, jamais d’une saisie.

## Diagrammes

### Cas d’utilisation
![Diagramme de cas d’utilisation](docs/cas-utilisation.png)

*Diagramme de cas d’utilisation*

### Classes
![Diagramme de classes](docs/classes.png)

*Diagramme de classes*

`version` dans `DemandeCredit` empêche deux décisions simultanées. `eventId` est unique dans `Notification`.

### Séquence : dépôt par chatbot et décision
![Diagramme de séquence](docs/sequence.png)

*Diagramme de séquence*

## Structure du projet
```text
e-bank-ms-app/
├── angular-front/          Interface Angular
├── discoveryservice/       Eureka
├── gatewayservice/         API Gateway
├── customerservice/        Clients
├── ebankservice/           Comptes
├── ebankbot/               Assistant et chatbots
├── creditservice/          Demandes de crédit
├── notificationservice/    Notifications
├── infrastructure/         Realm et thème Keycloak
├── docs/                   Diagrammes
├── imgs/                   Captures d’écran
├── docker-compose.yaml     Keycloak et Kafka
└── .env.example            Modèle de configuration
```

## Lancement

### Prérequis
Java 21, Node.js avec npm, Docker Desktop. Une clé API Groq. Des tokens de bot Telegram (BotFather) et Discord.

### 1. Configuration
```bash
git clone https://github.com/Abdessamad-PRO/e-bank-ms-app.git
cd e-bank-ms-app
cp .env.example .env
```
| Variable | Utilité |
|---|---|
| `KEYCLOAK_ADMIN`, `KEYCLOAK_ADMIN_PASSWORD` | Console d’administration Keycloak |
| `GROQ_API_KEY` | Modèle de langage |
| `TELEGRAM_TOKEN`, `DISCORD_TOKEN` | Bots |
| `MCP_KEY` | Clé secrète des appels MCP et internes |

Le fichier `.env` ne doit jamais être versionné.

### 2. Infrastructure
```bash
docker compose up -d
```

### 3. Services (un terminal par service, dans cet ordre)
`discoveryservice`, `gatewayservice`, `customerservice`, `ebankservice`, `creditservice`, `notificationservice`, `ebankbot`.
```bash
cd discoveryservice
./mvnw spring-boot:run       # Windows : .\mvnw spring-boot:run
```

### 4. Interface
```bash
cd angular-front
npm install
npm start
```
Ouvrir <http://localhost:4200>. Eureka : <http://localhost:8761>.

## Comptes de démonstration
Données fictives, à usage local uniquement.

| Utilisateur | Mot de passe | Rôle |
|---|---|---|
| `client1` | `Client123!` | CLIENT |
| `client2` | `Client123!` | CLIENT |
| `conseiller1` | `Conseiller123!` | CONSEILLER |

Le realm n’est importé que s’il n’existe pas encore. Sinon, créer les utilisateurs manquants dans la console Keycloak.

## Chatbots

| Commande | Effet |
|---|---|
| `/lier CODE` | Associe la messagerie au client (code à usage unique, 5 minutes) |
| `/credit` | Démarre une demande |
| `CONFIRMER` | Dépose la demande |
| `/annuler` | Abandonne sans rien enregistrer |
| `/statut` | Liste les demandes du client |

**Telegram :** créer le bot avec BotFather et renseigner `TELEGRAM_TOKEN`.

**Discord :** activer *Message Content Intent*, inviter le bot sur un serveur avec le scope `bot`, puis lui écrire **en message privé**.

**Outils MCP de `creditservice` :** `lier_compte_telegram`, `deposer_demande_credit`, `consulter_mes_demandes`, `lister_demandes_credit`, `statistiques_demandes_credit`. L’assistant IA n’accède qu’aux deux derniers en lecture.

## API
Via la Gateway, avec l’en-tête `Authorization: Bearer <token>`.

| Requête | Accès |
|---|---|
| `POST /CREDITSERVICE/credits` | Client |
| `GET /CREDITSERVICE/credits/mes-demandes` | Client |
| `GET /CREDITSERVICE/credits` | Conseiller |
| `GET /CREDITSERVICE/credits/{reference}` | Propriétaire ou conseiller |
| `PUT /CREDITSERVICE/credits/{reference}/decision` | Conseiller |
| `GET /CREDITSERVICE/credits/tableau-de-bord?du=&au=` | Conseiller |
| `POST /CREDITSERVICE/telegram/code` | Client |
| `GET /NOTIFICATIONSERVICE/notifications` | Client |

Pour obtenir un token de test : se connecter dans Angular, ouvrir F12 → Réseau et copier l’en-tête `Authorization` d’une requête.

## Kafka

| Élément | Valeur |
|---|---|
| Broker | `localhost:9092` |
| Topic | `credit-events` (créé automatiquement) |
| Clé | Référence de la demande |
| Événements | `DEPOT`, `DECISION` |
| Producteur | `creditservice`, après validation de la transaction |
| Consommateur | `notificationservice`, groupe `notificationservice` |
| Idempotence | `eventId` unique |

Lire puis rejouer un événement :
```bash
docker exec -it ebank-kafka /opt/kafka/bin/kafka-console-consumer.sh --bootstrap-server localhost:9092 --topic credit-events --from-beginning --property print.key=true --property "key.separator=|"
docker exec -it ebank-kafka /opt/kafka/bin/kafka-console-producer.sh --bootstrap-server localhost:9092 --topic credit-events --property parse.key=true --property "key.separator=|"
```
Sous Git Bash, préfixer par `MSYS_NO_PATHCONV=1`.

## Sécurité
- Les API valident les jetons JWT de Keycloak et appliquent les rôles côté serveur.
- Un client ne voit que ses propres demandes et notifications.
- Les points `/mcp` et les appels internes exigent `MCP_KEY`.
- L’assistant IA est réservé au conseiller.
- Les chatbots ne répondent au crédit qu’en conversation privée.

## Captures d’écran

### Découverte et Keycloak
![Services enregistrés dans Eureka](imgs/subsciption_discovery.png)

*Services enregistrés dans Eureka*

![Rôles du realm](imgs/roles_keycloak.png)

*Rôles du realm*

![Les trois utilisateurs](imgs/users.png)

*Les trois utilisateurs*


### Connexion
![Page d’accueil](imgs/page_vitrine.png)

*Page d’accueil*

![Connexion Keycloak personnalisée](imgs/page_login.png)

*Connexion Keycloak personnalisée*


### Espace client
![Espace du client](imgs/dashboad_client.png)

*Espace du client*

![Code de liaison et liste des demandes](imgs/Liaison_tegram_discord_liste_mes_credits_client.png)

*Code de liaison et liste des demandes*

![Cloche de notifications](imgs/button_notif_gauche_haut_client.png)

*Cloche de notifications*

![Page des notifications](imgs/liste_notifs_client.png)

*Page des notifications*


### Telegram
![Liaison et dépôt par Telegram](imgs/bot_telegram_et_demande_credit.png)

*Liaison et dépôt par Telegram*

![Extension : commande /statut](imgs/extension_statut_consulter_credit_client1.png)

*Extension : commande /statut*


### Discord
![Bot en message privé](imgs/Creation_bot_discord.png)

*Bot en message privé*

![Dépôt par Discord](imgs/compte_liee_et_demande_credit_discord.png)

*Dépôt par Discord*


### Espace conseiller
![Tableau de bord](imgs/Dashboard_assisstant.png)

*Tableau de bord*

![Traitement des demandes](imgs/traitement_demandes_Angular_et_Telegram.png)

*Traitement des demandes*

![Assistant IA](imgs/Page_assisstant_reponse_liste_comptes_conseiller.png)

*Assistant IA*


## Scénarios de test

| N° | Scénario | Résultat attendu |
|---|---|---|
| 1 | `client1` dépose depuis Angular puis depuis Telegram | Deux références distinctes |
| 2 | `conseiller1` traite la demande Telegram | Tableau de bord et statut à jour |
| 3 | `client2` consulte la demande de `client1` | 403 |
| 4 | Un client appelle le tableau de bord ou une décision | 403 |
| 5 | `/annuler` avant confirmation | Aucune demande |
| 6 | Arrêt du service de notifications, décision, redémarrage | Notification reçue |
| 7 | Rejeu du même événement | Aucun doublon |
| 8 | `/statut` | Demandes du client et leur statut |

### Scénarios 3 et 4 : accès refusés
![Un autre client consulte la demande : 403](imgs/demande_cree_par_client1_traitee_par_client2_403.png)

*Un autre client consulte la demande : 403*

![Un client accède au tableau de bord : 403](imgs/acceder_dashboard_conseiller_par_client1_403_forbidden.png)

*Un client accède au tableau de bord : 403*

![Un client tente de décider : 403](imgs/client1_traiter_demande_insteadOf_conseiller_403.png)

*Un client tente de décider : 403*


### Scénario 5 : dépôt interrompu
![Annulation sans enregistrement](imgs/demande_cree_par_client1_annuler_n%27est_pas_enregistre_dans_dashboard.jpeg)

*Annulation sans enregistrement*


### Scénario 6 : arrêt et redémarrage du consommateur
![Service arrêté](imgs/service_notification_service_arret%C3%A9.png)

*Service arrêté*

![Décision prise pendant l’arrêt](imgs/Demande_traitee_par_conseiller_est_acceptee_dossier_valide_notifService_arret%C3%A9e.png)

*Décision prise pendant l’arrêt*

![Notification reçue après redémarrage](imgs/notif_recupere_client1_apres_demarrage_CR-EA37CB04_acceptee.png)

*Notification reçue après redémarrage*


### Scénario 7 : idempotence
![Rejeu de l’événement](imgs/verification_idempotence_kafka.jpeg)

*Rejeu de l’événement*

![Aucun doublon](imgs/notif_pas_recu_preuve_idempotence_kafka_apres_test_bach_kafka.png)

*Aucun doublon*


## Dépannage

| Problème | Solution |
|---|---|
| 401 | Se reconnecter et vérifier que Keycloak est démarré |
| 403 | Vérifier le rôle de l’utilisateur |
| 503 ou 404 sur la Gateway | Attendre l’enregistrement dans Eureka |
| Pas de notification | Vérifier Kafka et `notificationservice` |
| Bot Discord : `disallowed intents` | Activer Message Content Intent |
| Modification du thème invisible | Recharger avec Ctrl+F5 |

## Limites et perspectives
- Un événement peut être perdu si Kafka est indisponible à la publication (le modèle *outbox* corrigerait ce point).
- Les appels MCP reposent sur une clé partagée plutôt que sur OAuth 2.0 entre services.
- La saisie en cours du chatbot est perdue au redémarrage.
- Les bases H2 sont destinées à la démonstration.
- L’intégration continue, les tests automatisés et la conteneurisation de tous les services restent à ajouter.
