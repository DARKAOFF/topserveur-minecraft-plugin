package com.upserveur.minecraft;

import com.upserveur.minecraft.api.UpServeurApiClient;
import com.upserveur.minecraft.commands.VoteCommand;
import com.upserveur.minecraft.config.PluginConfig;
import com.upserveur.minecraft.listeners.PlayerJoinListener;
import com.upserveur.minecraft.rewards.RewardManager;
import com.upserveur.minecraft.services.RewardService;
import com.upserveur.minecraft.services.VotePoller;
import com.upserveur.minecraft.storage.PluginStorage;
import org.bukkit.ChatColor;
import org.bukkit.plugin.java.JavaPlugin;

public final class UpServeurPlugin extends JavaPlugin {
  private static final String ADMIN_PERMISSION = "upserveur.admin";
  private static final String LEGACY_ADMIN_PERMISSION = "topserveur.admin";
  private PluginConfig config;
  private PluginStorage storage;
  private UpServeurApiClient apiClient;
  private RewardService rewardService;
  private RewardManager rewardManager;
  private VotePoller votePoller;

  @Override
  public void onEnable() {
    config = PluginConfig.load(this);
    storage = new PluginStorage(this, config);
    storage.load();

    apiClient = new UpServeurApiClient(this, config);
    rewardManager = new RewardManager(this, config);
    rewardService = new RewardService(this, config, apiClient, storage, rewardManager);
    votePoller = new VotePoller(this, config, apiClient, storage, rewardService);

    registerCommands();
    registerListeners();
    votePoller.start();

    getLogger().info("UpServeur vote plugin activé.");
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
      .filter(
        player -> player.hasPermission(ADMIN_PERMISSION) || player.hasPermission(LEGACY_ADMIN_PERMISSION)
      )
      .forEach(player -> player.sendMessage(ChatColor.YELLOW + message));
  }
}
