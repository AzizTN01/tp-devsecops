# Réponses courtes aux questions des TP

## Gitleaks
- **Que fait-il ?** Il cherche des secrets (jetons, clés, mots de passe) dans le code et l'historique Git.
- **Pourquoi le pipeline échoue-t-il ?** Un motif de secret a été trouvé. Cela évite de publier des identifiants.
- **Si la ligne est seulement commentée ?** Le secret est toujours écrit dans le code et dans l'historique : il reste exposé.
- **Que montre le rapport ?** La règle déclenchée, le fichier, la ligne et le commit.
- **Que faire si un secret est détecté ?** Le révoquer et le remplacer, le retirer du code et de l'historique, utiliser les secrets GitHub.

## Test de l'image Docker
- **Que vérifie-t-il ?** Que le conteneur démarre et que l'application répond (`/actuator/health`).
- **Pourquoi avant de pousser ?** Pour ne pas publier une image cassée sur Docker Hub.

## Trivy : paramètres
- `image-ref` : l'image analysée.
- `format` et `output` : le format du rapport et le fichier produit.
- `severity` : les niveaux pris en compte (`CRITICAL,HIGH`).
- `exit-code: '1'` : le pipeline échoue si une faille de ces niveaux est trouvée.

## SonarCloud
- **Rôle :** analyse statique du code (bugs, failles, mauvaises pratiques, couverture) avec un Quality Gate.
- **Règles à ajouter au Quality Gate :** aucune nouvelle vulnérabilité, aucun nouveau bug bloquant,
  100 % des points sensibles revus, couverture du nouveau code d'au moins 80 %, duplication sous 3 %.

## Différence entre les trois outils
| Outil | Analyse | Trouve |
|---|---|---|
| Gitleaks | code et historique Git | secrets |
| Trivy | image Docker | vulnérabilités connues des paquets et bibliothèques |
| SonarCloud | code source | bugs, failles de code, dette technique |

## À remplir après la première exécution
- Statut SonarCloud (Passed / Failed) :
- Notes Security / Reliability / Maintainability :
- Nom, tag et taille de l'image Docker :
