# Configuration

Le fichier `config.yml` est généré au premier démarrage du plugin.

## Variables utiles

- `api.base-url` : base URL de l'API TopServeur.
- `api.server-token` : **obligatoire**, identifiant du serveur.
- `polling.interval-seconds` : fréquence de synchronisation des votes.
- `polling.batch-size` : nombre de votes récupérés par appel.
- `rewards.auto-redeem` : `true` pour appliquer automatiquement.
- `rewards.command-cooldown-minutes` : anti-spam de `/vote`.
- `rewards.notify-on-join` : notifier en connexion quand un vote attend.
- `storage.max-tracked-votes` : limite d'historique anti-doublon.
- `links.vote` : URL du lien de vote. Le marqueur `%slug%` est remplacé.
- `links.server-slug` : slug optionnel si votre page de vote en dépend (sinon vide).
- `rewards.commands` : liste des commandes à exécuter (`{player}` ou `%player%`).

## Commandes

- `/vote`  
  Affiche le lien de vote configuré.
- `/vote claim`  
  Vérifie et réclame les récompenses de vote disponibles.
- `/vote info`  
  Affiche des informations utiles sur la configuration et le mode de récompense.

## Exemple

```yml
api:
  base-url: "https://topserveur.fr"
  server-token: "VOTRE_TOKEN"
links:
  vote: "https://topserveur.fr/vote/%slug%"
  server-slug: "mon-serveur"

rewards:
  auto-redeem: true
  command-cooldown-minutes: 1
  notify-on-join: true
  commands:
    - "lp user {player} permission settemp essentials.fly true 2h"
    - "give {player} diamond 5"
```

## Sécurité

- Les placeholders `%` et `{}` sont remplacés par le nom du joueur.
- Aucune clé secret n'est codée dans le source, tout passe par `config.yml`.
