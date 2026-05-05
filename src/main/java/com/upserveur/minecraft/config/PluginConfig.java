package com.upserveur.minecraft.config;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

public final class PluginConfig {
  private final JavaPlugin plugin;
  private final String apiBaseUrl;
  private final String serverToken;
  private final String votePageTemplate;
  private final String voteServerSlug;
  private final boolean autoRedeem;
  private final int pollingIntervalSeconds;
  private final int pollBatchSize;
  private final int voteCooldownMinutes;
  private final long requestTimeoutMs;
  private final int storageRetentionSize;
  private final boolean notifyOnJoin;
  private final boolean logVerbose;
  private final List<String> rewardCommands;

  private PluginConfig(
    JavaPlugin plugin,
    String apiBaseUrl,
    String serverToken,
    String votePageTemplate,
    String voteServerSlug,
    boolean autoRedeem,
    int pollingIntervalSeconds,
    int pollBatchSize,
    int voteCooldownMinutes,
    long requestTimeoutMs,
    int storageRetentionSize,
    boolean notifyOnJoin,
    boolean logVerbose,
    List<String> rewardCommands
  ) {
    this.plugin = plugin;
    this.apiBaseUrl = apiBaseUrl;
    this.serverToken = serverToken;
    this.votePageTemplate = votePageTemplate;
    this.voteServerSlug = voteServerSlug;
    this.autoRedeem = autoRedeem;
    this.pollingIntervalSeconds = pollingIntervalSeconds;
    this.pollBatchSize = pollBatchSize;
    this.voteCooldownMinutes = voteCooldownMinutes;
    this.requestTimeoutMs = requestTimeoutMs;
    this.storageRetentionSize = storageRetentionSize;
    this.notifyOnJoin = notifyOnJoin;
    this.logVerbose = logVerbose;
    this.rewardCommands = rewardCommands;
  }

  public static PluginConfig load(JavaPlugin plugin) {
    migrateLegacyConfig(plugin);
    plugin.saveDefaultConfig();
    plugin.reloadConfig();
    FileConfiguration config = plugin.getConfig();
    return new PluginConfig(
      plugin,
      config.getString("api.base-url", "https://upserveur.fr"),
      config.getString("api.server-token", "CHANGE_ME"),
      config.getString("links.vote", "https://upserveur.fr/vote/%slug%"),
      config.getString("links.server-slug", ""),
      config.getBoolean("rewards.auto-redeem", true),
      Math.max(15, config.getInt("polling.interval-seconds", 45)),
      Math.max(1, config.getInt("polling.batch-size", 20)),
      Math.max(1, config.getInt("rewards.command-cooldown-minutes", 1)),
      Math.max(1000L, config.getLong("api.request-timeout-ms", 9000)),
      Math.max(100, config.getInt("storage.max-tracked-votes", 2000)),
      config.getBoolean("rewards.notify-on-join", true),
      config.getBoolean("logging.verbose", false),
      config.getStringList("rewards.commands").stream()
        .filter(command -> command != null && !command.isBlank())
        .toList()
    );
  }

  public String getApiBaseUrl() {
    return this.apiBaseUrl;
  }

  public String getServerToken() {
    return this.serverToken;
  }

  public String getVotePageTemplate() {
    return this.votePageTemplate;
  }

  public String getVoteServerSlug() {
    return this.voteServerSlug == null || this.voteServerSlug.isBlank()
      ? ""
      : this.voteServerSlug;
  }

  public boolean isAutoRedeem() {
    return this.autoRedeem;
  }

  public int getPollingIntervalSeconds() {
    return this.pollingIntervalSeconds;
  }

  public int getPollBatchSize() {
    return this.pollBatchSize;
  }

  public long getVoteCooldownMinutes() {
    return this.voteCooldownMinutes;
  }

  public long getVoteCooldownMillis() {
    return this.voteCooldownMinutes * 60L * 1000L;
  }

  public long getRequestTimeoutMs() {
    return this.requestTimeoutMs;
  }

  public int getStorageRetentionSize() {
    return this.storageRetentionSize;
  }

  public boolean shouldNotifyOnJoin() {
    return notifyOnJoin;
  }

  public boolean isVerboseLogging() {
    return this.logVerbose;
  }

  public List<String> getRewardCommands() {
    return Collections.unmodifiableList(new ArrayList<>(this.rewardCommands));
  }

  public File getStorageFile() {
    File primary = new File(this.plugin.getDataFolder(), "data.json");
    if (primary.exists()) {
      return primary;
    }

    File legacy = new File(new File(this.plugin.getDataFolder().getParentFile(), "TopServeurMinecraft"), "data.json");
    return legacy.exists() ? legacy : primary;
  }

  public String formatVotePage(String serverSlug) {
    if (votePageTemplate == null || votePageTemplate.isBlank()) {
      return "https://upserveur.fr";
    }
    String safeSlug = serverSlug != null && !serverSlug.isBlank()
      ? serverSlug
      : (getVoteServerSlug().isBlank() ? "server" : getVoteServerSlug());
    return votePageTemplate.replace("%slug%", safeSlug);
  }

  public String getDebugLogPrefix() {
    return "[UpServeur]";
  }

  public boolean hasToken() {
    return serverToken != null && !serverToken.isBlank() && !"CHANGE_ME".equalsIgnoreCase(serverToken);
  }

  private static void migrateLegacyConfig(JavaPlugin plugin) {
    File newConfig = new File(plugin.getDataFolder(), "config.yml");
    if (newConfig.exists()) {
      return;
    }

    File pluginsFolder = plugin.getDataFolder().getParentFile();
    if (pluginsFolder == null) {
      return;
    }

    File legacyConfig = new File(new File(pluginsFolder, "TopServeurMinecraft"), "config.yml");
    if (!legacyConfig.exists()) {
      return;
    }

    try {
      Files.createDirectories(plugin.getDataFolder().toPath());
      Files.copy(legacyConfig.toPath(), newConfig.toPath(), StandardCopyOption.REPLACE_EXISTING);
      plugin.getLogger().info("Ancienne configuration TopServeur importee dans le dossier UpServeur.");
    } catch (IOException exception) {
      plugin.getLogger().warning(
        "Impossible d'importer l'ancienne configuration TopServeur: " + exception.getMessage()
      );
    }
  }
}
