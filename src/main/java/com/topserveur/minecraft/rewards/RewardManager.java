package com.topserveur.minecraft.rewards;

import com.topserveur.minecraft.config.PluginConfig;
import java.util.List;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

public final class RewardManager {
  private final JavaPlugin plugin;
  private final PluginConfig config;

  public RewardManager(JavaPlugin plugin, PluginConfig config) {
    this.plugin = plugin;
    this.config = config;
  }

  public void applyRewards(Player player, String origin) {
    List<String> commands = config.getRewardCommands();
    if (commands.isEmpty()) {
      plugin.getLogger().warning("Configuration de récompense vide, aucune action à exécuter.");
      return;
    }

    for (String commandTemplate : commands) {
      String command = commandTemplate
        .replace("{player}", player.getName())
        .replace("%player%", player.getName());
      boolean accepted = Bukkit.dispatchCommand(Bukkit.getConsoleSender(), command);
      if (!accepted) {
        plugin.getLogger().warning("Commande de récompense refusée (" + origin + "): " + command);
      }
    }
  }
}
