package com.topserveur.minecraft.api.dto;

public final class VoteCheckResult {
  private final boolean voted;
  private final String message;
  private final String nextVoteAt;

  public VoteCheckResult(boolean voted, String message, String nextVoteAt) {
    this.voted = voted;
    this.message = message;
    this.nextVoteAt = nextVoteAt;
  }

  public boolean isVoted() {
    return voted;
  }

  public String getMessage() {
    return message;
  }

  public String getNextVoteAt() {
    return nextVoteAt;
  }
}

