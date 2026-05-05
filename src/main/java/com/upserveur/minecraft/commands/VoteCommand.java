package com.upserveur.minecraft.commands;

import com.upserveur.minecraft.config.PluginConfig;
import com.upserveur.minecraft.services.RewardService;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabExecutor;
import org.bukkit.entity.Player;
import java.util.Arrays;
import java.util.List;

public final class VoteCommand implements CommandExecutor, TabExecutor {
  private static final String MAIN_PERMISSION = "upserveur.vote";
  private static final String LEGACY_PERMISSION = "topserveur.vote";
  private final PluginConfig config;
  private final RewardService rewardService;

  public VoteCommand(PluginConfig config, RewardService rewardService) {
    this.config = config;
    this.rewardService = rewardService;
  }

  @Override
  public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
    if (!(sender instanceof Player)) {
      sender.sendMessage("§cCette commande doit être utilisée par un joueur.");
      return true;
    }

    if (!sender.hasPermission(MAIN_PERMISSION) && !sender.hasPermission(LEGACY_PERMISSION)) {
      sender.sendMessage("§cPermission refusée.");
      return true;
    }

    Player player = (Player) sender;
    if (args.length == 1 && args[0].equalsIgnoreCase("claim")) {
      rewardService.redeemForPlayer(player, "command.claim");
      return true;
    }
    if (args.length == 1 && args[0].equalsIgnoreCase("info")) {
      sender.sendMessage("§6UpServeur - Informations vote");
      sender.sendMessage("§7Tu peux réclamer avec §6/vote claim§7 après avoir voté.");
      return true;
    }

    String voteUrl = config.formatVotePage(config.getVoteServerSlug());
    sender.sendMessage("§6UpServeur - Commande de vote");
    sender.sendMessage("§7Voter ton serveur ici: " + voteUrl);
    sender.sendMessage("§7Utilise §6/vote claim§7 pour réclamer une récompense en attente.");
    return true;
  }

  @Override
  public List<String> onTabComplete(
    CommandSender sender,
    Command command,
    String alias,
    String[] args
  ) {
    if (
      !(sender instanceof Player player) ||
      (!player.hasPermission(MAIN_PERMISSION) && !player.hasPermission(LEGACY_PERMISSION))
    ) {
      return List.of();
    }
    if (args.length <= 1) {
      return Arrays.asList("claim", "info").stream()
        .filter(sub -> sub.startsWith(args.length == 0 ? "" : args[0].toLowerCase()))
        .toList();
  }
    return List.of();
  }
}
