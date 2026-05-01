package com.topserveur.minecraft.api.dto;

public final class VoteClaimResult {
  private final boolean success;
  private final boolean claimed;
  private final String message;

  public VoteClaimResult(boolean success, boolean claimed, String message) {
    this.success = success;
    this.claimed = claimed;
    this.message = message;
  }

  public boolean isSuccess() {
    return success;
  }

  public boolean isClaimed() {
    return claimed;
  }

  public String getMessage() {
    return message;
  }
}

