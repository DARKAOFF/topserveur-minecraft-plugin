package com.topserveur.minecraft.api.dto;

public final class VoteRecord {
  private final String playerName;
  private final String playerIdentifier;
  private final String voteId;
  private final String createdAt;

  public VoteRecord(String playerName, String playerIdentifier, String voteId, String createdAt) {
    this.playerName = playerName;
    this.playerIdentifier = playerIdentifier;
    this.voteId = voteId;
    this.createdAt = createdAt;
  }

  public String getPlayerName() {
    return playerName;
  }

  public String getPlayerIdentifier() {
    return playerIdentifier;
  }

  public String getVoteId() {
    return voteId;
  }

  public String getCreatedAt() {
    return createdAt;
  }

  public String getVoteKey() {
    if (voteId != null && !voteId.isBlank()) {
      return voteId;
    }
    return playerName + "#" + createdAt;
  }
}

