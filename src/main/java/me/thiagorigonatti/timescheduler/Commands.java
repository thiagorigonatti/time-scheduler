package me.thiagorigonatti.timescheduler;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;

public class Commands implements CommandExecutor {

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {

        if (label.equalsIgnoreCase("ts")) {

            if (args.length < 1) return false;

            if (args[0].equalsIgnoreCase("reload")) {
                TimeScheduler.getPlugin().reloadConfig();
                TimeScheduler.getPlugin().setup();
            }
        }

        return true;
    }
}
