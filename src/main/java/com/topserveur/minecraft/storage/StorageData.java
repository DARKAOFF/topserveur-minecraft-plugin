package com.topserveur.minecraft.storage;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

public final class StorageData {
  private final Map<String, Long> trackedVotes = new LinkedHashMap<>();
  private final Map<String, Set<String>> pendingByPlayer = new HashMap<>();
  private final Map<String, Long> commandCooldownUntil = new HashMap<>();
  private final Map<String, Long> lastRewardedAt = new HashMap<>();
  private final Set<String> seenPlayerNames = new LinkedHashSet<>();
  private long schemaVersion = 1;

  public Map<String, Long> getTrackedVotes() {
    return trackedVotes;
  }

  public Set<String> getSeenPlayerNames() {
    return seenPlayerNames;
  }

  public Map<String, Set<String>> getPendingByPlayer() {
    return pendingByPlayer;
  }

  public Map<String, Long> getCommandCooldownUntil() {
    return commandCooldownUntil;
  }

  public Map<String, Long> getLastRewardedAt() {
    return lastRewardedAt;
  }

  public long getSchemaVersion() {
    return schemaVersion;
  }

  public void setSchemaVersion(long schemaVersion) {
    this.schemaVersion = schemaVersion;
  }
}
