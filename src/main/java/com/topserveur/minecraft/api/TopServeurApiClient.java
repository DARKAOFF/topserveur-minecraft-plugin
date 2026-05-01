package com.topserveur.minecraft.api;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.topserveur.minecraft.api.dto.VoteClaimResult;
import com.topserveur.minecraft.api.dto.VoteCheckResult;
import com.topserveur.minecraft.api.dto.VoteRecord;
import com.topserveur.minecraft.config.PluginConfig;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.logging.Logger;
import org.bukkit.plugin.java.JavaPlugin;

public final class TopServeurApiClient {
  private static final String USER_AGENT = "TopServeurMinecraft/1.0";
  private final JavaPlugin plugin;
  private final PluginConfig config;

  public TopServeurApiClient(JavaPlugin plugin, PluginConfig config) {
    this.plugin = plugin;
    this.config = config;
  }

  public List<VoteRecord> fetchRecentVotes(int limit) {
    String token = config.getServerToken();
    if (token == null || token.isBlank()) {
      log("Token serveur manquant, appel /votes/last désactivé.");
      return Collections.emptyList();
    }

    String endpoint = String.format(
      "%s/api/public/v1/votes/last?server_token=%s&limit=%d",
      trimTrailingSlash(config.getApiBaseUrl()),
      encode(token),
      Math.max(1, limit)
    );

    JsonElement raw = call(endpoint, "GET", null);
    if (raw == null) {
      return Collections.emptyList();
    }

    JsonArray votes = extractArray(raw);
    if (votes == null) {
      return Collections.emptyList();
    }

    List<VoteRecord> records = new ArrayList<>();
    for (JsonElement element : votes) {
      if (!element.isJsonObject()) {
        continue;
      }
      JsonObject vote = element.getAsJsonObject();
      records.add(new VoteRecord(
        getAsString(vote, "playerName", "username", "nickname"),
        getAsString(vote, "playerIdentifier", "player_id", "identifier"),
        getAsString(vote, "id", "voteId"),
        getAsString(vote, "datetime", "createdAt", "date")
      ));
    }
    return records;
  }

  public VoteCheckResult checkVote(String playerIdentifier) {
    String token = config.getServerToken();
    if (token == null || token.isBlank() || playerIdentifier == null || playerIdentifier.isBlank()) {
      return new VoteCheckResult(false, "missing token or player", null);
    }

    String endpoint = String.format(
      "%s/api/public/v1/votes/check?server_token=%s&player=%s&player_id=%s",
      trimTrailingSlash(config.getApiBaseUrl()),
      encode(token),
      encode(playerIdentifier),
      encode(playerIdentifier)
    );

    JsonElement raw = call(endpoint, "GET", null);
    if (raw == null) {
      return new VoteCheckResult(false, "api_unreachable", null);
    }

    JsonElement data = extractData(raw);
    if (data == null || !data.isJsonObject()) {
      return new VoteCheckResult(false, "api_error", null);
    }

    JsonObject payload = data.getAsJsonObject();
    boolean voted = payload.has("voted") && payload.get("voted").getAsBoolean();
    String message = getAsString(payload, "message", "reason");
    String nextVoteAt = getAsString(payload, "nextVoteAt", "nextVote");
    return new VoteCheckResult(voted, message, nextVoteAt);
  }

  public VoteClaimResult claimVote(String playerName) {
    String token = config.getServerToken();
    if (token == null || token.isBlank() || playerName == null || playerName.isBlank()) {
      return new VoteClaimResult(false, false, "missing token or player");
    }

    String endpoint = String.format(
      "%s/api/public/v1/votes/claim-username?server_token=%s&player=%s&player_id=%s",
      trimTrailingSlash(config.getApiBaseUrl()),
      encode(token),
      encode(playerName),
      encode(playerName)
    );

    JsonElement raw = call(endpoint, "GET", null);
    if (raw == null) {
      return new VoteClaimResult(false, false, "api_unreachable");
    }

    JsonElement data = extractData(raw);
    if (data != null && data.isJsonObject()) {
      JsonObject response = data.getAsJsonObject();
      boolean claimed = response.has("claimed") && response.get("claimed").getAsBoolean();
      String message = getAsString(response, "message", "error");
      return new VoteClaimResult(true, claimed, message);
    }

    VoteCheckResult fallback = checkVote(playerName);
    if (fallback != null && fallback.isVoted()) {
      return new VoteClaimResult(true, true, "Récompense disponible à la réclamation");
    }
    return new VoteClaimResult(false, false, "api_error");
  }

  private JsonElement call(String endpoint, String method, String body) {
    try {
      HttpURLConnection connection = (HttpURLConnection) URI.create(endpoint).toURL().openConnection();
      connection.setRequestMethod(method);
      connection.setConnectTimeout((int) config.getRequestTimeoutMs());
      connection.setReadTimeout((int) config.getRequestTimeoutMs());
      connection.setRequestProperty("User-Agent", USER_AGENT);
      connection.setRequestProperty("Accept", "application/json");
      connection.setRequestProperty("Content-Type", "application/json");

      if (body != null && !body.isBlank()) {
        connection.setDoOutput(true);
        connection.getOutputStream().write(body.getBytes(StandardCharsets.UTF_8));
      }

      int code = connection.getResponseCode();
      if (code < 200 || code >= 300) {
        log("Réponse API non OK " + code + " pour " + endpoint);
        return null;
      }

      try (BufferedReader reader = new BufferedReader(
        new InputStreamReader(connection.getInputStream(), StandardCharsets.UTF_8)
      )) {
        return JsonParser.parseReader(reader);
      } finally {
        connection.disconnect();
      }
    } catch (IOException exception) {
      log("Erreur API " + endpoint + ": " + exception.getMessage());
      return null;
    }
  }

  private JsonElement extractData(JsonElement root) {
    if (root == null) {
      return null;
    }
    if (!root.isJsonObject()) {
      return null;
    }

    JsonObject rootObject = root.getAsJsonObject();
    if (rootObject.has("data")) {
      return rootObject.get("data");
    }
    return rootObject;
  }

  private JsonArray extractArray(JsonElement root) {
    JsonElement data = extractData(root);
    if (data == null || !data.isJsonArray()) {
      return null;
    }
    return data.getAsJsonArray();
  }

  private String getAsString(JsonObject object, String... keys) {
    for (String key : keys) {
      if (object.has(key) && !object.get(key).isJsonNull()) {
        return object.get(key).getAsString();
      }
    }
    return "";
  }

  private String trimTrailingSlash(String url) {
    return url == null ? "" : url.replaceAll("/+$", "");
  }

  private void log(String message) {
    Logger logger = plugin.getLogger();
    if (config.isVerboseLogging()) {
      logger.info("[TopServeur][API] " + message);
    } else {
      logger.warning("[TopServeur][API] " + message);
    }
  }

  private String encode(String text) {
    return URLEncoder.encode(text, StandardCharsets.UTF_8);
  }

  public boolean hasConfiguredToken() {
    return config.hasToken();
  }
}
