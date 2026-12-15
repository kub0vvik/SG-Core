package me.kub0vvik.sgcore.utils.handlers;

import org.bukkit.command.CommandSender;

public abstract class CommandBase {
    private String name;
    private String description;
    private String usage;
    private String[] aliases;
    private String permission;
    private Boolean player_only;
    private int minArgs;
    private int maxArgs;

    public CommandBase(String name, String description, String usage, String permission, Boolean player_only, int minArgs, int maxArgs, String... aliases) {
        this.name = name;
        this.description = description;
        this.usage = usage;
        this.permission = permission;
        this.player_only = player_only;
        this.minArgs = minArgs;
        this.maxArgs = maxArgs;
        this.aliases = aliases;
    }

    public String getName() {
        return name;
    }

    public Boolean onlyPlayer() {
        return player_only;
    }

    public String getDescription() {
        return description;
    }

    public String getUsage() {
        return usage;
    }

    public String getPermission() {
        return permission;
    }

    public String[] getAliases() {
        return aliases;
    }

    public boolean hasPermission(CommandSender sender) {
        if (permission.isEmpty()) return true;
        return sender.hasPermission(permission);
    }

    public Boolean checkArgs(CommandSender sender, String[] args) {
        return args.length >= minArgs && args.length <= maxArgs;
    }

    public abstract void onCommand(CommandSender sender, String[] args);
}
