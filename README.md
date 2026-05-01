# topserveur-minecraft-plugin

Plugin Minecraft (Paper / Spigot / Purpur) pour TopServeur : récompenses automatiques après vote.

## Fonctionnalités

- Récupération automatique des votes via l’API TopServeur (`/api/public/v1/votes/last`)
- Anti-doublon local (cache JSON persistant)
- Récompense automatique si le joueur est connecté
- Réclamation manuelle via `/vote claim`
- Commande d’aide `/vote info`
- Notification des récompenses en attente à la connexion

## Installation

1. Télécharger `topserveur-minecraft-plugin-1.0.0.jar`.
2. Placer le fichier dans le dossier `plugins/` de votre serveur.
3. Démarrer le serveur.
4. Configurer `plugins/TopServeurMinecraft/config.yml` :
   - `api.server-token`
   - `rewards.commands`
5. Redémarrer le serveur.

## Utilisation en jeu

- `/vote` : affiche le lien de vote configuré.
- `/vote claim` : réclame les récompenses d’un vote disponible.
- `/vote info` : affiche l’aide rapide.

## Compilation locale

```bash
mvn clean package
```

Le JAR généré sera `target/topserveur-minecraft-plugin-1.0.0.jar`.

## Docs

- [INSTALL](docs/INSTALL.md)
- [CONFIGURATION](docs/CONFIGURATION.md)
- [SECURITY](docs/SECURITY.md)
