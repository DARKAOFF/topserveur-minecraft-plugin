package com.topserveur.minecraft.listeners;

import com.topserveur.minecraft.TopServeurPlugin;
import com.topserveur.minecraft.config.PluginConfig;
import com.topserveur.minecraft.services.RewardService;
import com.topserveur.minecraft.storage.PluginStorage;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;

public final class PlayerJoinListener implements Listener {
  private final TopServeurPlugin plugin;
  private final PluginConfig config;
  private final PluginStorage storage;
  private final RewardService rewardService;

  public PlayerJoinListener(
    TopServeurPlugin plugin,
    PluginConfig config,
    PluginStorage storage,
    RewardService rewardService
  ) {
    this.plugin = plugin;
    this.config = config;
    this.storage = storage;
    this.rewardService = rewardService;
  }

  @EventHandler
  public void onPlayerJoin(PlayerJoinEvent event) {
    Player player = event.getPlayer();
    String normalized = normalize(player.getName());
    if (!storage.hasPending(normalized)) {
      return;
    }
    if (config.isAutoRedeem()) {
      Bukkit.getScheduler().runTaskLater(plugin, () -> rewardService.redeemForPlayer(player, "join.auto"), 20L);
      return;
    }
    player.sendMessage(ChatColor.YELLOW + "Tu as des récompenses de vote en attente. Utilise §6/vote claim§e pour les récupérer.");
  }

  private String normalize(String value) {
    return value == null ? "" : value.toLowerCase(java.util.Locale.ROOT);
  }
}
