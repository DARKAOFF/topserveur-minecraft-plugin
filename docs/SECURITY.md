# Sécurité

## Bonnes pratiques

- Ne committez pas `config.yml` avec la valeur réelle de `api.server-token`.
- Restreignez les permissions du plugin (op uniquement pour `topserveur.admin`).
- Utilisez un nombre limité de commandes dans `rewards.commands`.
- Gardez une stratégie de logs limitée si vous ne voulez pas exposer les détails.

## Gestion des logs

- `logging.verbose: false` évite le bruit en console.
- Activez `logging.verbose: true` uniquement pour diagnostiquer.

## Anti-fraude vote côté plugin

- Anti-doublon local sur `voteId` / joueur + horodatage.
- Cooldown configuré pour éviter le spam de `/vote`.
