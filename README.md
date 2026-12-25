# E-Bank : demande de crédit

## Architecture
```mermaid
flowchart LR
    C[Client / Conseiller] --> A[Angular :4200]
    C --> T[Telegram]
    A <-->|OpenID Connect| K[Keycloak :8081]
    A -->|JWT| G[API Gateway :9999]
    G --> CR[creditservice :8059]
    G --> N[notificationservice :8060]
    G --> B[ebankbot :8058]
    G --> E[ebankservice :8057]
    E -->|Feign| CU[customerservice :8056]
    T --> B
    B -->|MCP : depot, liaison, statut| CR
    B -->|MCP| E
    B -->|MCP| CU
    CR --> DB1[(base credits)]
    CR -->|credit-events, cle = reference| KF[Kafka :9092]
    KF -->|evenements DECISION| N
    N --> DB2[(base notifications)]
    CR -. valide les JWT .-> K
    N -. valide les JWT .-> K
```
Eureka (:8761) : annuaire utilisé par la Gateway et les services.

Parcours Angular : connexion Keycloak, formulaire, confirmation, Gateway, creditservice.

Parcours Telegram : code généré dans Angular, `/lier CODE`, `/credit`, `CONFIRMER`, outil MCP, creditservice.

## Lancement
Prérequis : Java 21, Node.js, Docker.

1. Copier `.env.example` vers `.env` et renseigner les valeurs (ne jamais le committer).
2. `docker compose up -d` (Keycloak et Kafka).
3. Dans un terminal par service, `./mvnw spring-boot:run` (Windows : `.\mvnw spring-boot:run`), dans l'ordre :
   discoveryservice, gatewayservice, customerservice, ebankservice, creditservice, notificationservice, ebankbot.
4. `cd angular-front && npm install && npm start`, puis ouvrir http://localhost:4200.

## Configuration Kafka
- Broker : `localhost:9092` (image `apache/kafka`, mode KRaft).
- Topic `credit-events`, créé automatiquement ; clé : référence de la demande.
- Producteur : creditservice, après commit en base. Consommateur : notificationservice (groupe `notificationservice`).
- Idempotence : contrainte unique sur `eventId`.

## Comptes de démonstration (données fictives)
| Utilisateur | Mot de passe | Rôle |
|---|---|---|
| client1 | Client123! | CLIENT |
| client2 | Client123! | CLIENT |
| conseiller1 | Conseiller123! | CONSEILLER |

Le realm n'est importé que s'il n'existe pas : sinon, créer client2 dans la console Keycloak.

## Sécurité
JWT Keycloak sur les API, droits par rôle. Les points `/mcp` exigent la clé `MCP_KEY`.

## Extension choisie : suivi des demandes via Telegram
Outil MCP `consulter_mes_demandes`, commande `/statut`.

## Scénarios de test
1. client1 dépose une demande depuis Angular.
2. client1 lie Telegram et dépose une seconde demande.
3. conseiller1 voit les deux, traite celle de Telegram ; vérifier tableau de bord, statut et notification.
4. client2 appelle `GET /CREDITSERVICE/credits/{reference}` de client1 : 403.
5. client1 appelle le tableau de bord ou la décision : 403.
6. `/credit` puis `/annuler` avant confirmation : aucune demande.
7. Arrêter notificationservice, traiter une demande, redémarrer : la notification arrive.
8. Rejouer le même événement : aucun doublon.

Rejeu :
```bash
docker exec -it ebank-kafka /opt/kafka/bin/kafka-console-consumer.sh --bootstrap-server localhost:9092 --topic credit-events --from-beginning --property print.key=true --property "key.separator=|"
docker exec -it ebank-kafka /opt/kafka/bin/kafka-console-producer.sh --bootstrap-server localhost:9092 --topic credit-events --property parse.key=true --property "key.separator=|"
```

## Limite connue
Si Kafka est indisponible au moment de la publication, l'événement peut être perdu (pas d'outbox).

## Captures d'écran
À placer dans `imgs/`, puis à insérer ici : connexion, formulaire et confirmation, Mes crédits, conversation Telegram, tableau de bord, notification, refus 403.
