# Coworking Booking · API de réservation

[Interface Angular et captures](https://github.com/Thierno-224/coworking-frontend) · [Règles de réservation](src/main/java/com/tmb/coworking/reservation/BookingSchedule.java) · [Tests du parcours](src/test/java/com/tmb/coworking/BookingFlowTest.java)

L’application permet de réserver une salle de coworking à Lyon. Spring Boot fournit les créneaux libres, calcule le prix à la minute et contrôle les droits de chaque utilisateur. Un administrateur gère les salles, leurs photos et les réservations.

**Java 17 · Spring Boot 3.5 · Spring Security · Spring Data JPA · MySQL 8 · JUnit 5**

## Deux demandes pour une même salle

Une salle occupée de 9 h à 11 h peut être réservée à partir de 11 h. À 0,25 € la minute, une réservation de 11 h à 12 h 30 revient à 22,50 €.

1. Le [calendrier](src/main/java/com/tmb/coworking/reservation/BookingSchedule.java) calcule les plages libres du lundi au vendredi de 8 h à 20 h, heure de Paris. Il exclut les dates passées, huit jours fériés fixes et les intervalles de moins d’une heure.
2. À la confirmation, le [service](src/main/java/com/tmb/coworking/reservation/ReservationService.java) pose un verrou d’écriture sur la salle dans une transaction. Il relit les réservations confirmées avant de calculer le tarif. Deux demandes pour des salles différentes peuvent être traitées en parallèle.
3. Si le créneau vient d’être pris, l’API refuse la seconde demande. Angular actualise les horaires. La modification d’une réservation exclut son propre créneau de la recherche des conflits.

## Vérifier l’API sans installer MySQL

Avec un JDK 17 ou 21, utiliser le wrapper Maven fourni. Sous Windows, remplacer `./mvnw` par `mvnw.cmd`.

```bash
./mvnw -B verify
```

Les tests JUnit utilisent H2 en mémoire. Ils couvrent notamment les limites horaires, la tarification, l’accès aux réservations personnelles, le changement d’adresse e-mail et la validation des images. Le [scénario Playwright](https://github.com/Thierno-224/coworking-frontend#tests) vérifie aussi la concurrence sur MySQL.

## Lancer le projet en local

Préparer une base MySQL 8 nommée `coworking` et un compte dédié disposant des droits de création de tables et de lecture/écriture sur cette base. Hibernate initialise le schéma en mode `update`. Les photos sont stockées dans `uploads/rooms`.

Dans Bash, à la racine du dépôt, saisir le mot de passe MySQL à l’invite. Conserver la clé JWT dans un gestionnaire de secrets pour maintenir les sessions entre deux lancements.

```bash
export SPRING_DATASOURCE_URL='jdbc:mysql://127.0.0.1:3306/coworking'
export SPRING_DATASOURCE_USERNAME='coworking'
read -rs -p 'Mot de passe MySQL ' SPRING_DATASOURCE_PASSWORD
export SPRING_DATASOURCE_PASSWORD
export JWT_SECRET="$(openssl rand -base64 32)"
./mvnw spring-boot:run
```

Vérifier la réponse sur [localhost:8080/api/room](http://localhost:8080/api/room). Une base vide renvoie `[]`. Lancer ensuite le [frontend](https://github.com/Thierno-224/coworking-frontend) sur `http://localhost:4200`. La variable `FRONTEND_ORIGIN` permet de modifier l’origine autorisée.

### Préparer une démonstration

Sur une installation locale neuve, créer son compte depuis Angular. Pour donner les droits d’administration au premier compte, le propriétaire de la base peut exécuter la commande suivante en remplaçant l’adresse par celle de son compte.

```sql
UPDATE users SET role = 'ROLE_ADMIN' WHERE username = 'votre-adresse@example.test';
```

Se reconnecter, ouvrir **Accueil → Ajouter une salle**, saisir un prix à la minute et joindre une photo. Créer ensuite un compte utilisateur pour réserver. Un changement de rôle prend effet côté API à la requête suivante. La reconnexion actualise le menu.

### Profil de test de bout en bout

Utiliser une **base jetable** nommée `coworking_e2e`, accessible au compte MySQL de test. Dans un terminal où les variables précédentes sont définies, remplacer l’URL, définir un mot de passe de test distinct et lancer le profil dédié à la place du serveur normal.

```bash
export SPRING_DATASOURCE_URL='jdbc:mysql://127.0.0.1:3306/coworking_e2e'
read -rs -p 'Mot de passe de démonstration ' E2E_ADMIN_PASSWORD
export E2E_ADMIN_PASSWORD
./mvnw spring-boot:run -Dspring-boot.run.profiles=e2e
```

Ce profil écoute sur l’interface locale, utilise `target/e2e-rooms` et crée `admin-e2e@example.test` si nécessaire. Choisir au moins 12 caractères et utiliser le même mot de passe dans le terminal Playwright. Relancer le profil conserve le compte déjà créé. Réserver ce profil aux tests.

## Contrat HTTP

Les requêtes authentifiées utilisent `Authorization: Bearer <jeton>`. La connexion renvoie un champ `token`. Les dates suivent le format `AAAA-MM-JJ` et les horaires locaux le format `AAAA-MM-JJTHH:mm:ss`.

| Accès | Méthodes et routes |
| --- | --- |
| Public | `POST /api/auth/register`, `POST /api/auth/login` |
| Public | `GET /api/room`, `GET /api/room/{id}`, `GET /api/room/search`, `GET /uploads/rooms/{nom}` |
| Membre | `GET /api/reservation/availability/{roomId}?date=AAAA-MM-JJ` |
| Membre | `POST /api/reservation`, `GET /api/reservation/me`, `PUT /api/reservation/{reference}` |
| Membre | `GET` et `PUT /api/user/me`, `GET /api/review`, `POST /api/review/{roomId}`, `DELETE /api/review/{id}` |
| Admin | `POST /api/room`, `PUT` et `DELETE /api/room/{id}` |
| Admin | `GET /api/admin/reservation`, filtres `/by-date?date=…`, `/room/{roomId}?date=…` et `/reference/{ref}` |
| Admin | `PUT /api/admin/reservation/reference/{ref}`, `DELETE /api/admin/reservation/{id}`, gestion des comptes sous `/api/admin/user` |

Exemple de corps pour `POST /api/reservation` avec un identifiant de salle et une date à adapter.

```json
{
  "roomId": 1,
  "startTime": "2027-06-07T11:00:00",
  "endTime": "2027-06-07T12:30:00"
}
```

Pour une salle, utiliser `multipart/form-data` avec une partie `room` de type `application/json` (`name`, `description`, `pricePerMinutes`, `available`) et une partie `image` obligatoire à la création. L’API accepte les formats PNG, JPEG et WebP jusqu’à 5 Mo et 12 mégapixels. Elle décode puis réencode l’image sous un nom généré.

## Sécurité et limites

- L’inscription crée un compte membre. Spring Security contrôle les accès et recharge les droits depuis la base. Le JWT signé identifie le compte par son identifiant et expire après huit heures.
- Utiliser des secrets distincts par environnement. La rotation de la clé invalide les sessions en cours. Les mots de passe sont hachés avec BCrypt.
- Pour une mise en ligne, prévoir HTTPS, une limitation des tentatives de connexion, des migrations de schéma versionnées et un stockage persistant pour les photos. Le calendrier actuel ne tient pas compte des jours fériés mobiles.
