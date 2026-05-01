package com.topserveur.minecraft.storage;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.topserveur.minecraft.config.PluginConfig;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import org.bukkit.plugin.java.JavaPlugin;

public final class PluginStorage {
  private final JavaPlugin plugin;
  private final PluginConfig config;
  private final Gson gson;
  private StorageData data;

  public PluginStorage(JavaPlugin plugin, PluginConfig config) {
    this.plugin = plugin;
    this.config = config;
    this.gson = new GsonBuilder().setPrettyPrinting().create();
    this.data = new StorageData();
  }

  public synchronized void load() {
    Path path = config.getStorageFile().toPath();
    if (!Files.exists(path.getParent())) {
      try {
        Files.createDirectories(path.getParent());
      } catch (IOException exception) {
        plugin.getLogger().warning("Impossible de créer le dossier de stockage: " + exception.getMessage());
      }
    }

    if (!Files.exists(path)) {
      data = new StorageData();
      return;
    }

    try (Reader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
      StorageData loaded = gson.fromJson(reader, StorageData.class);
      if (loaded == null) {
        data = new StorageData();
      } else {
        data = loaded;
      }
    } catch (Exception exception) {
      plugin.getLogger().warning("Lecture du stockage échouée: " + exception.getMessage());
      data = new StorageData();
    }
  }

  public synchronized void save() {
    Path path = config.getStorageFile().toPath();
    if (!Files.exists(path.getParent())) {
      try {
        Files.createDirectories(path.getParent());
      } catch (IOException exception) {
        plugin.getLogger().warning("Impossible de créer le dossier de stockage: " + exception.getMessage());
        return;
      }
    }

    try (Writer writer = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
      gson.toJson(data, writer);
    } catch (IOException exception) {
      plugin.getLogger().warning("Sauvegarde du stockage échouée: " + exception.getMessage());
    }
  }

  public synchronized boolean isTrackedVote(String voteKey) {
    return data.getTrackedVotes().containsKey(voteKey);
  }

  public synchronized boolean trackVote(String voteKey, long atEpochMilli) {
    if (voteKey == null || voteKey.isBlank()) {
      return false;
    }
    if (data.getTrackedVotes().containsKey(voteKey)) {
      return false;
    }

    data.getTrackedVotes().put(voteKey, atEpochMilli);
    while (data.getTrackedVotes().size() > config.getStorageRetentionSize()) {
      String oldest = data.getTrackedVotes().keySet().iterator().next();
      data.getTrackedVotes().remove(oldest);
    }
    save();
    return true;
  }

  public synchronized void addPending(String normalizedPlayerName, String voteKey) {
    Set<String> pending = data.getPendingByPlayer()
      .computeIfAbsent(normalizedPlayerName, (ignored) -> new HashSet<>());
    if (pending.add(voteKey)) {
      save();
    }
  }

  public synchronized Set<String> getPending(String normalizedPlayerName) {
    Set<String> pending = data.getPendingByPlayer().getOrDefault(normalizedPlayerName, Collections.emptySet());
    return Set.copyOf(pending);
  }

  public synchronized Set<String> getAllPendingPlayers() {
    return Set.copyOf(data.getPendingByPlayer().keySet());
  }

  public synchronized boolean hasPending(String normalizedPlayerName) {
    return data.getPendingByPlayer()
      .getOrDefault(normalizedPlayerName, Collections.emptySet())
      .size() > 0;
  }

  public synchronized void clearPending(String normalizedPlayerName) {
    data.getPendingByPlayer().remove(normalizedPlayerName);
    save();
  }

  public synchronized void clearPendingVote(String normalizedPlayerName, String voteKey) {
    Set<String> pending = data.getPendingByPlayer().get(normalizedPlayerName);
    if (pending == null || !pending.remove(voteKey)) {
      return;
    }
    if (pending.isEmpty()) {
      data.getPendingByPlayer().remove(normalizedPlayerName);
    }
    save();
  }

  public synchronized long getCommandCooldownUntil(String normalizedPlayerName) {
    return data.getCommandCooldownUntil().getOrDefault(normalizedPlayerName, 0L);
  }

  public synchronized void setCommandCooldownUntil(String normalizedPlayerName, long epochMilli) {
    data.getCommandCooldownUntil().put(normalizedPlayerName, epochMilli);
    save();
  }

  public synchronized long getLastRewardedAt(String normalizedPlayerName) {
    return data.getLastRewardedAt().getOrDefault(normalizedPlayerName, 0L);
  }

  public synchronized void setLastRewardedAt(String normalizedPlayerName, long epochMilli) {
    data.getLastRewardedAt().put(normalizedPlayerName, epochMilli);
    save();
  }

  public synchronized void markPlayerSeen(String normalizedPlayerName) {
    addSeenPlayerName(normalizedPlayerName);
  }

  private void addSeenPlayerName(String normalizedPlayerName) {
    if (normalizedPlayerName == null || normalizedPlayerName.isBlank()) {
      return;
    }
    data.getSeenPlayerNames().add(normalizedPlayerName);
    while (data.getSeenPlayerNames().size() > config.getStorageRetentionSize()) {
      String first = data.getSeenPlayerNames().iterator().next();
      data.getSeenPlayerNames().remove(first);
    }
  }
}
