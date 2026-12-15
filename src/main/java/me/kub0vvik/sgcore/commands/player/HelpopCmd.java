package me.kub0vvik.sgcore.commands.player;

import me.kub0vvik.sgcore.Sgcore;
import me.kub0vvik.sgcore.managers.HelpopManager;
import me.kub0vvik.sgcore.utils.handlers.CommandBase;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.Map;

public class HelpopCmd extends CommandBase {

    private final Sgcore plugin;
    private final HelpopManager manager;

    public HelpopCmd(Sgcore plugin) {
        super(
                "helpop",
                "Wysyła zgłoszenie do administracji",
                "/helpop <wiadomość>",
                "sgcore.helpop",
                true,
                1,
                30
        );

        this.plugin = plugin;
        this.manager = HelpopManager.get(plugin);
    }

    @Override
    public void onCommand(CommandSender sender, String[] args) {

        if (!(sender instanceof Player player)) {
            return;
        }

        if (manager.isOnCooldown(player)) {
            player.sendMessage(
                    plugin.getMainConfig().getMessage(
                            "commands.helpop.cooldown",
                            Map.of(
                                    "TIME",
                                    String.valueOf(
                                            manager.getRemainingCooldown(player)
                                    )
                            )
                    )
            );
            return;
        }

        String message = String.join(" ", args);

        boolean sent = manager.sendReport(player, message);

        if (!sent) {
            String webhook = plugin.getMainConfig().getString(
                    "helpop.webhook-url"
            );

            if (webhook == null || webhook.isBlank()) {
                player.sendMessage(plugin.getMainConfig().getMessage(
                        "commands.helpop.webhook-not-configured"
                ));
            } else {
                player.sendMessage(plugin.getMainConfig().getMessage(
                        "commands.helpop.send-error"
                ));
            }

            return;
        }

        player.sendMessage(plugin.getMainConfig().getMessage(
                "commands.helpop.sent"
        ));
    }
}
