
package me.kub0vvik.sgcore.commands.player;

import me.kub0vvik.sgcore.Sgcore;
import me.kub0vvik.sgcore.shop.ShopManager;
import me.kub0vvik.sgcore.utils.handlers.CommandBase;
import me.kub0vvik.sgcore.utils.Utils;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public final class SellAllCmd extends CommandBase {

    private final ShopManager shop;

    public SellAllCmd(Sgcore plugin) {
        super(
                "sellall",
                "Sprzedaje wszystkie możliwe przedmioty",
                "/sellall",
                "",
                true,
                0,
                0
        );

        this.shop = plugin.getShopManager();
    }

    @Override
    public void onCommand(CommandSender sender, String[] args) {

        if (!(sender instanceof Player player)) return;

        if (!shop.enabled()) {
            player.sendMessage(shop.msg("disabled"));
            return;
        }

        double earned = shop.sellAll(player);

        if (earned <= 0) {
            player.sendMessage(Utils.color(
                    "&8[&6Sklep&8] &cNie masz żadnych przedmiotów do sprzedania!"
            ));
            return;
        }

        player.sendMessage(Utils.color(
                "&8[&6Sklep&8] &aSprzedano wszystkie kwalifikujące się przedmioty!"
        ));

        player.sendMessage(Utils.color(
                "&8[&6Sklep&8] &7Otrzymano: &e+" + shop.money(earned)
        ));
    }
}
