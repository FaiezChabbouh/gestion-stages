# Gestion des stages (IIT, mini-projet Spring)

## Lancer
JDK 17 ou 21, puis `mvn spring-boot:run` (ou exécuter `App` dans IntelliJ). Ouvrir http://localhost:8080

## Structure
`model` (entités), `repository`, `service`, `web` (contrôleurs MVC), `templates` (Thymeleaf).

## Fait : étudiant 1 (SSR)
Pages et formulaires des trois acteurs, navigation, validation des contacts. Pas d'authentification.

## À faire : étudiant 2 (API REST + CSR), branche `feature/rest-csr`
- `tn.iit.stages.api` : `@RestController` sous `/api`, DTO (ne pas renvoyer les entités), validation, `@RestControllerAdvice`
- Interface CSR dans `src/main/resources/static/app/` (fetch ou React)
- Réutiliser `GestionService`

## À faire : étudiant 3 (métier, persistance, intégration), branche `feature/persistence-docker`
- Revoir les entités (contraintes ; `Suivi` peut être scindé par héritage) et découper `GestionService`
- PostgreSQL ou MySQL, `Dockerfile`, `docker-compose.yml`
- Tests (`spring-boot-starter-test`, `@DataJpaTest`)

## Ensemble
Rapport (15 à 20 pages, diagrammes UML) et vidéo.
