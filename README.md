# democyber

Petite application Spring Boot (liste d'incidents de sécurité) pour les TP1 à TP4 DevSecOps.

## Lancer le projet

Il suffit d'avoir Docker Desktop démarré.

```bash
docker compose -f monitoring/docker-compose.yml up -d --build
```

| Service | Adresse |
|---|---|
| Application | http://localhost:8080 |
| Métriques | http://localhost:8080/actuator/prometheus |
| Prometheus | http://localhost:9090 |
| Grafana (admin / admin) | http://localhost:3001 |

Dans Grafana, la source Prometheus est déjà configurée. Importer le dashboard une fois :
**Dashboards → New → Import → 11378 → Load**, choisir `Prometheus`, puis **Import**.

Arrêter :

```bash
docker compose -f monitoring/docker-compose.yml down
```

## Mettre le pipeline en ligne (TP1 à TP3)

1. Créer un dépôt GitHub vide, un jeton Docker Hub et un projet SonarCloud.
2. Dans SonarCloud : **Administration → Analysis Method**, désactiver **Automatic Analysis**.
3. Dans GitHub : **Settings → Secrets and variables → Actions**, ajouter :
   `DOCKERHUB_USERNAME`, `DOCKERHUB_TOKEN`, `SONAR_TOKEN`, `SONAR_ORGANIZATION`, `SONAR_PROJECT_KEY`.
4. Envoyer le code (remplacer `UTILISATEUR` et `DEPOT`) :

```bash
git init -b main
git add .
git commit -m "feat: democyber avec pipeline DevSecOps et supervision"
git remote add origin https://github.com/UTILISATEUR/DEPOT.git
git push -u origin main
```

Le pipeline : Gitleaks → tests → SonarCloud → image Docker → Trivy → Docker Hub.
Il s'arrête à la première étape qui échoue.

Récupérer l'image publiée (sur un Mac Apple Silicon, `--platform` est nécessaire) :

```bash
docker run --platform linux/amd64 -p 8080:8080 UTILISATEUR_DOCKERHUB/democyber:latest
```

## Démo Gitleaks (facultatif)

Sur une branche à part, ajouter dans `DemocyberApplication.java` le faux jeton donné dans le TP2,
pousser la branche et ouvrir une pull request vers `main` : le pipeline échoue.
Ne pas fusionner, puis supprimer la branche.

Les réponses aux questions des TP sont dans [REPONSES.md](REPONSES.md).
