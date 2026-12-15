
package me.kub0vvik.sgcore.utils.handlers;

import com.google.common.reflect.ClassPath;
import me.kub0vvik.sgcore.Sgcore;
import me.kub0vvik.sgcore.utils.ChatUtil;
import me.kub0vvik.sgcore.utils.Logger;

import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandMap;
import org.bukkit.command.CommandSender;
import org.bukkit.command.defaults.BukkitCommand;
import org.bukkit.entity.Player;
import org.bukkit.plugin.SimplePluginManager;

import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class CommandHandler {

    private final Sgcore plugin;
    private final List<CommandBase> commands = new ArrayList<>();

    public CommandHandler(Sgcore plugin) {
        this.plugin = plugin;
    }

    // =========================
    // REGISTER COMMANDS
    // =========================

    public void registerCommands() {

        String rootPackageName = "me.kub0vvik.sgcore";

        Bukkit.getConsoleSender().sendMessage(
                ChatUtil.color(Logger.getPrefix() + " &7Rejestrowanie komend...")
        );

        try {
            ClassPath classPath = ClassPath.from(
                    CommandHandler.class.getClassLoader()
            );

            Set<ClassPath.ClassInfo> classInfos =
                    classPath.getTopLevelClassesRecursive(rootPackageName);

            for (ClassPath.ClassInfo classInfo : classInfos) {

                Class<?> clazz = classInfo.load();

                if (!CommandBase.class.isAssignableFrom(clazz)
                        || Modifier.isAbstract(clazz.getModifiers())) {
                    continue;
                }

                try {
                    // Konstruktor przyjmujący instancję Sgcore
                    CommandBase command = (CommandBase) clazz
                            .getDeclaredConstructor(Sgcore.class)
                            .newInstance(plugin);

                    commands.add(command);
                    registerCommand(command);

                } catch (NoSuchMethodException e) {
                    plugin.getLogger().warning(
                            "Komenda " + clazz.getSimpleName()
                                    + " nie posiada konstruktora (Sgcore plugin)!"
                    );

                } catch (ReflectiveOperationException e) {
                    plugin.getLogger().severe(
                            "Nie udało się utworzyć komendy: "
                                    + clazz.getSimpleName()
                    );
                    e.printStackTrace();
                }
            }

            registerHelpCommand();

        } catch (IOException e) {
            plugin.getLogger().severe("Nie udało się przeskanować komend!");
            e.printStackTrace();
        }

        Bukkit.getConsoleSender().sendMessage(
                ChatUtil.color(Logger.getPrefix() + " &aZarejestrowano wszystkie komendy!")
        );
    }

    // =========================
    // REGISTER COMMAND
    // =========================

    private void registerCommand(CommandBase command) {

        try {
            Field commandMapField =
                    SimplePluginManager.class.getDeclaredField("commandMap");

            commandMapField.setAccessible(true);

            CommandMap commandMap = (CommandMap) commandMapField.get(
                    Bukkit.getPluginManager()
            );

            Command bukkitCommand = new BukkitCommand(
                    command.getName(),
                    command.getDescription(),
                    command.getUsage(),
                    List.of(command.getAliases())
            ) {

                @Override
                public boolean execute(
                        CommandSender sender,
                        String label,
                        String[] args
                ) {

                    if (command.onlyPlayer() && !(sender instanceof Player)) {
                        sendError(sender, plugin.getMainConfig()
                                .getMessage("commandHandler.only_player"));
                        return true;
                    }

                    if (!command.hasPermission(sender)) {
                        sendError(sender, plugin.getMainConfig()
                                .getMessage("commandHandler.no_permission"));
                        return true;
                    }

                    try {
                        command.onCommand(sender, args);

                    } catch (Exception e) {
                        plugin.getLogger().severe(
                                "Błąd podczas wykonywania komendy: "
                                        + command.getName()
                        );

//                        e.printStackTrace();

                        sender.sendMessage(ChatUtil.color(
                                "&cWystąpił błąd podczas wykonywania komendy!"
                        ));

                        sender.sendMessage(ChatUtil.color(
                                "&cUżycie: &7" + command.getUsage()
                        ));
                    }

                    return true;
                }
            };

            commandMap.register(plugin.getName().toLowerCase(), bukkitCommand);

            Bukkit.getConsoleSender().sendMessage(
                    ChatUtil.color(
                            Logger.getPrefix()
                                    + " &aZarejestrowano komendę: &f/"
                                    + command.getName()
                    )
            );

        } catch (NoSuchFieldException | IllegalAccessException e) {

            plugin.getLogger().severe(
                    "Nie udało się zarejestrować komendy: "
                            + command.getName()
            );

            e.printStackTrace();
        }
    }

    // =========================
    // HELP COMMAND
    // =========================

    private void registerHelpCommand() {

        CommandBase helpCommand = new CommandBase(
                "help",
                "Wyświetla pomoc dla komend!",
                "/help <komenda>",
                "",
                false,
                1,
                1,
                "h",
                "pomoc"
        ) {

            @Override
            public void onCommand(CommandSender sender, String[] args) {

                String commandName = args[0];

                for (CommandBase command : commands) {

                    if (command.getName().equalsIgnoreCase(commandName)) {

                        sender.sendMessage(ChatUtil.color("&8&m---------------------------"));
                        sender.sendMessage(ChatUtil.color("&fKomenda: &d" + command.getName()));
                        sender.sendMessage(ChatUtil.color("&fOpis: &d" + command.getDescription()));
                        sender.sendMessage(ChatUtil.color("&fUżycie: &d" + command.getUsage()));
                        sender.sendMessage(ChatUtil.color("&8&m---------------------------"));

                        return;
                    }
                }

                sendError(
                        sender,
                        "&cNie znaleziono komendy: &f" + commandName
                );
            }
        };

        commands.add(helpCommand);
        registerCommand(helpCommand);
    }

    // =========================
    // ERROR MESSAGE
    // =========================

    private void sendError(CommandSender sender, String message) {
        sender.sendMessage(
                ChatUtil.color(Logger.getPrefix() + " &c" + message)
        );
    }
}
