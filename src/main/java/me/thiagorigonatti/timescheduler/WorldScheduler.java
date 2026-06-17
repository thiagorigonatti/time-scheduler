package me.thiagorigonatti.timescheduler;

import org.bukkit.Difficulty;
import org.bukkit.Sound;
import org.bukkit.SoundCategory;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

public class WorldScheduler {

    private boolean night;


    public BukkitRunnable schedule(WorldManager worldManager) {

        night = worldManager.getWorld().getTime() >= 12542L;

        return new BukkitRunnable() {
            @Override
            public void run() {
                notifyTimeChange(worldManager);
            }
        };
    }

    public void performChange(WorldManager worldManager, Tempo.Name name) {

        World world = worldManager.getWorld();

        night = Tempo.Name.NIGHT == name;
        Difficulty difficulty = worldManager.getTempo(name).getDifficulty();
        Sound sound = worldManager.getTempo(name).getSound();
        Boolean pvp = worldManager.getTempo(name).getPvp();

        String playerMsg = worldManager.getTempo(name).getAnnouncingMessage()
                .replace("%difficulty%", difficulty.name())
                .replace("%pvp%", String.valueOf(pvp));

        world.setDifficulty(difficulty);
        world.setPVP(pvp);

        for (Player player : world.getPlayers()) {

            if (!player.hasPermission("timescheduler.announce")) continue;

            player.playSound(player.getLocation(), sound, SoundCategory.AMBIENT, 1f, 1f);
            player.sendMessage(Util.color(TimeScheduler.getPlugin().getPluginPrefix() + " " + playerMsg));
        }
    }

    public void notifyTimeChange(WorldManager worldManager) {

        long worldTime = worldManager.getWorld().getTime();

        if (worldTime >= 12542L && !night)
            performChange(worldManager, Tempo.Name.NIGHT);

        else if (worldTime >= 0 && worldTime < 12542L && night)
            performChange(worldManager, Tempo.Name.MORNING);

    }
}
