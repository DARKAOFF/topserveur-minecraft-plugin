package com.topserveur.minecraft.services;

import com.topserveur.minecraft.TopServeurPlugin;
import com.topserveur.minecraft.api.TopServeurApiClient;
import com.topserveur.minecraft.api.dto.VoteCheckResult;
import com.topserveur.minecraft.api.dto.VoteClaimResult;
import com.topserveur.minecraft.config.PluginConfig;
import com.topserveur.minecraft.rewards.RewardManager;
import com.topserveur.minecraft.storage.PluginStorage;
import java.util.Set;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

public final class RewardService {
  private final TopServeurPlugin plugin;
  private final PluginConfig config;
  private final TopServeurApiClient apiClient;
  private final PluginStorage storage;
  private final RewardManager rewardManager;

  public RewardService(
    TopServeurPlugin plugin,
    PluginConfig config,
    TopServeurApiClient apiClient,
    PluginStorage storage,
    RewardManager rewardManager
  ) {
    this.plugin = plugin;
    this.config = config;
    this.apiClient = apiClient;
    this.storage = storage;
    this.rewardManager = rewardManager;
  }

  public void redeemForPlayer(Player player, String source) {
    if (player == null) {
      return;
    }
    String normalized = normalizePlayerName(player.getName());
    storage.markPlayerSeen(normalized);

    boolean isManualCommand = source != null && source.startsWith("command.");
    long now = System.currentTimeMillis();
    if (isManualCommand) {
      long cooldownUntil = storage.getCommandCooldownUntil(normalized);
      if (now < cooldownUntil) {
        long remainingSeconds = Math.max(0L, (cooldownUntil - now) / 1000L);
        plugin.sendMessage(player, "&eCommande en attente. Réessaie dans &6" + remainingSeconds + "s&e.");
        return;
      }
      storage.setCommandCooldownUntil(normalized, now + config.getVoteCooldownMillis());
    }

    Bukkit.getScheduler().runTaskAsynchronously(plugin, () -> {
      Set<String> pendingVotes = storage.getPending(normalized);
      if (!pendingVotes.isEmpty()) {
        grantRewards(player, normalized, pendingVotes.size(), source, true);
      } else {
        VoteCheckResult checkResult = apiClient.checkVote(normalized);
        if (!checkResult.isVoted()) {
          String msg = checkResult.getMessage() == null ? "Aucun nouveau vote détecté." : checkResult.getMessage();
          plugin.sendMessage(player, "&c" + msg);
          return;
        }

        VoteClaimResult claimResult = apiClient.claimVote(normalized);
        if (!claimResult.isSuccess()) {
          plugin.sendMessage(player, "&cImpossible de valider le vote: " + safeText(claimResult.getMessage()));
          return;
        }

        grantRewards(player, normalized, 1, source, false);
      }
    });
  }

  public void redeemPendingForOnlinePlayers(String source) {
    for (String normalized : storage.getAllPendingPlayers()) {
      Player player = Bukkit.getPlayerExact(normalized);
      if (player == null) {
        continue;
      }
      redeemForPlayer(player, source);
    }
  }

  public void applyPendingVote(String normalizedPlayerName, String voteKey, String source) {
    String normalized = normalizePlayerName(normalizedPlayerName);
    if (normalized.isBlank() || voteKey == null || voteKey.isBlank()) {
      return;
    }
    storage.addPending(normalized, voteKey);
    plugin.getLogger().info(config.getDebugLogPrefix() + " vote en attente ajouté pour " + normalized + " : " + voteKey);

    if (!config.isAutoRedeem()) {
      return;
    }

    Player player = Bukkit.getPlayerExact(normalized);
    if (player != null) {
      Bukkit.getScheduler().runTask(plugin, () -> redeemForPlayer(player, source));
    }
  }

  private void grantRewards(Player player, String normalizedPlayerName, int voteCount, String source, boolean clearPending) {
    Bukkit.getScheduler().runTask(plugin, () -> {
      if (voteCount <= 0) {
        return;
      }
      for (int i = 0; i < voteCount; i++) {
        rewardManager.applyRewards(player, source);
      }
      storage.clearPending(normalizedPlayerName);
      storage.setLastRewardedAt(normalizedPlayerName, System.currentTimeMillis());
      plugin.sendMessage(player, "&aRécompenses de vote appliquées.");
      if (clearPending) {
        plugin.getLogger().info(config.getDebugLogPrefix() + " Récompense auto-applicable appliquée pour " + normalizedPlayerName);
      }
    });
  }

  private String normalizePlayerName(String playerName) {
    return playerName == null ? "" : playerName.toLowerCase(java.util.Locale.ROOT);
  }

  private String safeText(String text) {
    if (text == null || text.isBlank()) {
      return "erreur inconnue";
    }
    return text;
  }
}
