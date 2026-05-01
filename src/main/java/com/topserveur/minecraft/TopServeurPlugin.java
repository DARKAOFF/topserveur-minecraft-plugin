package com.topserveur.minecraft;

import com.topserveur.minecraft.api.TopServeurApiClient;
import com.topserveur.minecraft.commands.VoteCommand;
import com.topserveur.minecraft.config.PluginConfig;
import com.topserveur.minecraft.listeners.PlayerJoinListener;
import com.topserveur.minecraft.rewards.RewardManager;
import com.topserveur.minecraft.services.RewardService;
import com.topserveur.minecraft.services.VotePoller;
import com.topserveur.minecraft.storage.PluginStorage;
import org.bukkit.ChatColor;
import org.bukkit.plugin.java.JavaPlugin;

public final class TopServeurPlugin extends JavaPlugin {
  private PluginConfig config;
  private PluginStorage storage;
  private TopServeurApiClient apiClient;
  private RewardService rewardService;
  private RewardManager rewardManager;
  private VotePoller votePoller;

  @Override
  public void onEnable() {
    config = PluginConfig.load(this);
    storage = new PluginStorage(this, config);
    storage.load();

    apiClient = new TopServeurApiClient(this, config);
    rewardManager = new RewardManager(this, config);
    rewardService = new RewardService(this, config, apiClient, storage, rewardManager);
    votePoller = new VotePoller(this, config, apiClient, storage, rewardService);

    registerCommands();
    registerListeners();
    votePoller.start();

    getLogger().info("TopServeur vote plugin activé.");
    if (!config.hasToken()) {
      getLogger().warning("Aucun token serveur configuré. Configure api.server-token dans config.yml.");
    }
  }

  @Override
  public void onDisable() {
    if (votePoller != null) {
      votePoller.stop();
    }
    if (storage != null) {
      storage.save();
    }
  }

  public void sendMessage(org.bukkit.command.CommandSender sender, String message) {
    sender.sendMessage(ChatColor.translateAlternateColorCodes('&', message));
  }

  private void registerCommands() {
    var voteCommandObj = getCommand("vote");
    if (voteCommandObj == null) {
      getLogger().warning("La commande /vote n'est pas déclarée dans plugin.yml");
      return;
    }
    VoteCommand voteCommand = new VoteCommand(config, rewardService);
    voteCommandObj.setExecutor(voteCommand);
    voteCommandObj.setTabCompleter(voteCommand);
  }

  private void registerListeners() {
    getServer().getPluginManager().registerEvents(
      new PlayerJoinListener(this, config, storage, rewardService),
      this
    );
  }

  public void broadcastAdmin(String message) {
    getServer().getOnlinePlayers().stream()
      .filter(player -> player.hasPermission("topserveur.admin"))
      .forEach(player -> player.sendMessage(ChatColor.YELLOW + message));
  }
}
