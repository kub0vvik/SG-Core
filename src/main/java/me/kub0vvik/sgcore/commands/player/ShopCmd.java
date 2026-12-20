package me.kub0vvik.sgcore.commands.player;

import me.kub0vvik.sgcore.Sgcore;
import me.kub0vvik.sgcore.shop.ShopManager;
import me.kub0vvik.sgcore.utils.handlers.CommandBase;
import me.kub0vvik.sgcore.utils.Utils;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import java.util.Locale;

public final class ShopCmd extends CommandBase {
    private final Sgcore plugin; private final ShopManager shop;
    public ShopCmd(Sgcore plugin){super("sklep","Sklep, ekonomia i rynek graczy","/sklep [saldo|plac|wystaw|top|reload]","",false,0,3,"shop","rynek");this.plugin=plugin;this.shop=plugin.getShopManager();}
    @Override public void onCommand(CommandSender sender,String[] args){if(args.length==0){if(sender instanceof Player p)plugin.getShopGUI().open(p);else sender.sendMessage("Ta komenda wymaga gracza.");return;}String sub=args[0].toLowerCase(Locale.ROOT);
        if(sub.equals("saldo")||sub.equals("bal")){if(!(sender instanceof Player p)){sender.sendMessage("Tylko gracz.");return;}p.sendMessage(shop.msg("balance",java.util.Map.of("BALANCE",shop.money(shop.balance(p.getUniqueId())))));return;}
        if(sub.equals("plac")||sub.equals("pay")){if(!(sender instanceof Player p)||args.length!=3){sender.sendMessage("/sklep plac <gracz> <kwota>");return;}Player target=Bukkit.getPlayerExact(args[1]);double amount=parse(args[2]);if(target==null||amount<=0){p.sendMessage(shop.msg("invalid-payment"));return;}if(!shop.pay(p,target,amount)){p.sendMessage(shop.msg("not-enough-money"));return;}p.sendMessage(shop.msg("paid",java.util.Map.of("PLAYER",target.getName(),"AMOUNT",shop.money(amount))));target.sendMessage(shop.msg("received",java.util.Map.of("PLAYER",p.getName(),"AMOUNT",shop.money(amount))));return;}
        if(sub.equals("wystaw")||sub.equals("sell")){if(!(sender instanceof Player p)||args.length!=2){sender.sendMessage("/sklep wystaw <cena>");return;}double price=parse(args[1]);long id=shop.createListing(p,price);if(id<0)p.sendMessage(shop.msg("listing-failed"));else p.sendMessage(shop.msg("listing-created",java.util.Map.of("ID",String.valueOf(id),"PRICE",shop.money(price))));return;}
        if(sub.equals("anuluj")||sub.equals("cancel")){if(!(sender instanceof Player p)||args.length!=2){sender.sendMessage("/sklep anuluj <id>");return;}try{boolean ok=shop.cancelListing(p,Long.parseLong(args[1]));p.sendMessage(shop.msg(ok?"listing-cancelled":"listing-cancel-failed"));}catch(NumberFormatException ex){p.sendMessage(shop.msg("invalid-number"));}return;}
        if(sub.equals("top")){sender.sendMessage(Utils.color("&6&lTOP BALANSU"));int i=1;for(String row:shop.topBalances(10)){String[] a=row.split("=",2);sender.sendMessage(Utils.color("&e"+(i++)+". &f"+a[0]+" &8- &6"+shop.money(Double.parseDouble(a[1]))));}return;}
        if(sub.equals("reload")&&sender.hasPermission("sgcore.shop.admin")){shop.load();sender.sendMessage(shop.msg("reloaded"));return;}
        sender.sendMessage(Utils.color("&c/sklep | saldo | plac <gracz> <kwota> | wystaw <cena> | anuluj <id> | top"));
    }
    private double parse(String s){try{return Double.parseDouble(s.replace(",","."));}catch(NumberFormatException e){return -1;}}
}
