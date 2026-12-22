# Coworking Booking

API REST pour réserver une salle de coworking. L’utilisateur choisit une salle et un créneau. L’API vérifie la disponibilité, calcule le prix et renvoie une référence de réservation.

**Java 17 · Spring Boot 3.5.7 · Spring Security · JWT · Spring Data JPA · MySQL**

[Exemple de réservation](#exemple-de-réservation) · [Démarrage local](#démarrage-local) · [Parcours avec curl](#parcours-avec-curl) · [Routes de l’API](#routes-de-lapi)

## Exemple de réservation

Prenons une salle disponible à 0,25 € la minute, déjà réservée de 9 h à 11 h. Voici comment l’API traite trois demandes de création indépendantes pour la même journée.

| Créneau demandé | Réponse | Explication |
| --- | --- | --- |
| 10 h – 12 h | `400 Bad Request` | La salle est occupée entre 10 h et 11 h. |
| 11 h – 12 h 30 | `201 Created` | Les créneaux se touchent sans se chevaucher. Le prix est de 90 × 0,25 € = **22,50 €**. |
| 13 h – 13 h 30 | `400 Bad Request` | La durée minimale est d’une heure. |

À la création, le [service de réservation](src/main/java/com/tmb/coworking/reservation/ReservationService.java) vérifie que le début précède la fin et que la salle est disponible. La [requête Spring Data](src/main/java/com/tmb/coworking/reservation/ReservationRepository.java) cherche ensuite, pour la même salle, une réservation qui commence avant la fin demandée et se termine après le début demandé. Les deux comparaisons sont strictes.

Le prix se calcule en minutes entières. La salle se configure avec `pricePerMinutes`, sa fiche affiche `pricePerHour` et la réservation renvoie `totalPrice`.

## Démarrage local

Le dépôt contient le serveur Spring Boot. Prévoir un JDK 17 ou 21, MySQL 8 avec son client en ligne de commande et OpenSSL. Le [Maven Wrapper](mvnw) est inclus. Les commandes ci-dessous utilisent Bash.

```bash
git clone https://github.com/Thierno-224/coworking.git
cd coworking
```

Créer une base de développement vide et un compte MySQL local disposant des droits de création et de modification des tables dans cette base. Par exemple, avec un compte d’administration MySQL, choisir un mot de passe unique avant d’exécuter ce bloc.

```sql
CREATE DATABASE coworking CHARACTER SET utf8mb4;
CREATE USER 'coworking'@'localhost' IDENTIFIED BY 'REMPLACER_PAR_UN_MOT_DE_PASSE_LOCAL';
GRANT ALL PRIVILEGES ON coworking.* TO 'coworking'@'localhost';
```

Dans le terminal du projet, fournir les paramètres de connexion et générer une clé de signature dédiée à cette session de développement. Adapter le port MySQL si nécessaire. Conserver les secrets hors du dépôt.

```bash
export SPRING_DATASOURCE_URL='jdbc:mysql://127.0.0.1:3306/coworking'
export SPRING_DATASOURCE_USERNAME=coworking
read -rsp 'Mot de passe MySQL local ? ' SPRING_DATASOURCE_PASSWORD
echo
export SPRING_DATASOURCE_PASSWORD
export APP_SECRET_KEY="$(openssl rand -base64 32)"
export SERVER_ADDRESS=127.0.0.1

./mvnw spring-boot:run
```

Hibernate crée les tables au premier démarrage avec `ddl-auto=update`. L’API écoute par défaut sur `http://127.0.0.1:8080/api`. Sous Windows, le lanceur Maven est `mvnw.cmd`.

## Parcours avec curl

Utiliser un second terminal avec `curl`, `jq` et le client MySQL. Cette démonstration suppose une base de développement neuve. Elle crée une salle de test directement en base, car la création de salles par l’API exige un compte administrateur.

### 1. Préparer une salle de test

```bash
mysql -h 127.0.0.1 -u coworking -p coworking <<'SQL'
INSERT INTO room (name, description, pricePerMinutes, available, image)
VALUES ('Atlas', 'Salle de démonstration', 0.25, TRUE, 'atlas.jpg');
SELECT LAST_INSERT_ID() AS roomId;
SQL
```

### 2. Créer un compte et se connecter

Le champ `username` attend une adresse e-mail. L’inscription ci-dessous utilise un compte fictif et un mot de passe aléatoire. Conserver ce terminal ouvert pour les requêtes suivantes.

```bash
API=http://127.0.0.1:8080/api
PASSWORD=$(openssl rand -hex 16)

curl -fsS -w '\n' "$API/auth/register" -H 'Content-Type: application/json' \
  -d "{\"firstName\":\"Camille\",\"lastName\":\"Test\",\"username\":\"camille@example.org\",\"password\":\"$PASSWORD\"}"

TOKEN=$(curl -fsS "$API/auth/login" -H 'Content-Type: application/json' \
  -d "{\"username\":\"camille@example.org\",\"password\":\"$PASSWORD\"}" | jq -er '.token')
```

### 3. Réserver puis vérifier le conflit

Adapter `ROOM_ID` à l’identifiant obtenu à l’étape 1 et choisir une date future. Les horaires sont des dates et heures locales, sans suffixe de fuseau horaire.

```bash
ROOM_ID=1
DAY=2035-06-15

reserver() {
  curl -sS -i -w '\n' "$API/reservation" \
    -H "Authorization: Bearer $TOKEN" \
    -H 'Content-Type: application/json' \
    -d "{\"roomId\":$ROOM_ID,\"startTime\":\"${DAY}T$1\",\"endTime\":\"${DAY}T$2\"}"
}

reserver 09:00:00 11:00:00
reserver 10:00:00 12:00:00
reserver 11:00:00 12:30:00

curl -fsS "$API/reservation" -H "Authorization: Bearer $TOKEN" | jq
```

La première requête crée une réservation `CONFIRMED` avec une référence `RES-…` et un total de 30 €. La deuxième renvoie `400`. La troisième crée une réservation pour 22,50 €. La dernière requête liste les deux réservations du compte connecté.

## Routes de l’API

Les chemins ci-dessous sont relatifs à `/api`. En dehors de l’inscription et de la connexion, envoyer l’en-tête `Authorization: Bearer <jeton>`.

| Accès | Méthodes et chemins | Usage |
| --- | --- | --- |
| Public | `POST /auth/register`, `POST /auth/login` | Créer un compte et obtenir un JWT |
| Connecté | `GET`, `PUT /user/me` | Consulter ou modifier son profil |
| Connecté | `POST`, `GET /reservation` | Réserver et consulter ses réservations |
| Connecté | `PUT /reservation/{reference}` | Modifier les horaires de sa réservation |
| Connecté | `POST /review/{roomId}` | Laisser un avis sur une salle |
| Admin | `POST`, `GET /admin/room` et `GET`, `PUT`, `DELETE /admin/room/{id}` | Gérer les salles |
| Admin | `GET /admin/room/search?minPrice=0.10&maxPrice=0.50` | Filtrer par tarif à la minute |
| Admin | `GET /admin/reservation`, `GET`, `PUT /admin/reservation/{reference}`, `DELETE /admin/reservation/{id}` | Gérer les réservations |
| Admin | `GET /admin/user`, `GET`, `PUT`, `DELETE /admin/user/{id}` | Gérer les comptes |
| Admin | `PUT /admin/user/{id}/make-admin` | Attribuer le rôle administrateur |

## Organisation du code et tests

Le [code Java](src/main/java/com/tmb/coworking) est organisé par domaine. Les modules `room`, `reservation`, `user` et `review` regroupent contrôleurs HTTP, services métier, accès aux données et DTO. Les règles d’accès sont définies dans [SecurityConfig](src/main/java/com/tmb/coworking/configuration/SecurityConfig.java). Le [gestionnaire d’exceptions](src/main/java/com/tmb/coworking/exceptions/GlobalExceptionHandler.java) traduit les erreurs en réponses HTTP.

Pour exécuter le [test de chargement du contexte Spring](src/test/java/com/tmb/coworking/CoworkingApplicationTests.java), garder MySQL actif et réutiliser les variables du démarrage dans le terminal du projet.

```bash
./mvnw test
```

Le scénario `curl` ci-dessus permet de vérifier manuellement les règles de création de réservation.
