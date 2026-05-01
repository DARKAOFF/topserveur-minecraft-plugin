package com.topserveur.minecraft.services;

import com.topserveur.minecraft.TopServeurPlugin;
import com.topserveur.minecraft.api.TopServeurApiClient;
import com.topserveur.minecraft.api.dto.VoteRecord;
import com.topserveur.minecraft.config.PluginConfig;
import com.topserveur.minecraft.storage.PluginStorage;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import org.bukkit.Bukkit;

public final class VotePoller {
  private final TopServeurPlugin plugin;
  private final PluginConfig config;
  private final TopServeurApiClient apiClient;
  private final PluginStorage storage;
  private final RewardService rewardService;
  private int taskId = -1;

  public VotePoller(
    TopServeurPlugin plugin,
    PluginConfig config,
    TopServeurApiClient apiClient,
    PluginStorage storage,
    RewardService rewardService
  ) {
    this.plugin = plugin;
    this.config = config;
    this.apiClient = apiClient;
    this.storage = storage;
    this.rewardService = rewardService;
  }

  public void start() {
    if (taskId != -1) {
      stop();
    }
    long interval = Math.max(15L, config.getPollingIntervalSeconds()) * 20L;
    taskId = Bukkit.getScheduler().runTaskTimerAsynchronously(
      plugin,
      this::poll,
      20L,
      interval
    ).getTaskId();
    plugin.getLogger().info("Vote poller démarré (toutes les " + config.getPollingIntervalSeconds() + " sec).");
  }

  public void stop() {
    if (taskId == -1) {
      return;
    }
    Bukkit.getScheduler().cancelTask(taskId);
    taskId = -1;
  }

  private void poll() {
    if (!apiClient.hasConfiguredToken()) {
      plugin.getLogger().warning("TopServeur: token manquant, poll ignoré.");
      return;
    }
    List<VoteRecord> votes = apiClient.fetchRecentVotes(Math.max(1, config.getPollBatchSize()));
    if (votes.isEmpty()) {
      return;
    }

    AtomicInteger newVotes = new AtomicInteger(0);
    for (VoteRecord vote : votes) {
      String voteKey = vote.getVoteKey();
      long createdAt = parseDate(vote.getCreatedAt());

      if (!storage.trackVote(voteKey, createdAt)) {
        continue;
      }
      String playerName = normalizePlayerName(vote.getPlayerName());
      if (playerName.isBlank()) {
        playerName = normalizePlayerName(vote.getPlayerIdentifier());
      }
      if (playerName.isBlank()) {
        continue;
      }

      storage.addPending(playerName, voteKey);
      storage.markPlayerSeen(playerName);
      newVotes.incrementAndGet();
      rewardService.applyPendingVote(playerName, voteKey, "poller");
    }

    if (newVotes.get() > 0) {
      plugin.getLogger().info(config.getDebugLogPrefix() + " " + newVotes.get() + " nouveau(x) vote(s) reçu(s).");
    }
  }

  private long parseDate(String raw) {
    if (raw == null || raw.isBlank()) {
      return System.currentTimeMillis();
    }
    try {
      return java.time.Instant.parse(raw).toEpochMilli();
    } catch (Exception exception) {
      return System.currentTimeMillis();
    }
  }

  private String normalizePlayerName(String playerName) {
    return playerName == null ? "" : playerName.toLowerCase(java.util.Locale.ROOT);
  }
}
