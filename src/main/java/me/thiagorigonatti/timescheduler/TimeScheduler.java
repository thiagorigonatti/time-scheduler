package me.thiagorigonatti.timescheduler;

import org.bukkit.Bukkit;
import org.bukkit.Difficulty;
import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

public class TimeScheduler extends JavaPlugin {

    private static TimeScheduler plugin;

    public static TimeScheduler getPlugin() {
        return plugin;
    }

    public String pluginPrefix;

    public String getPluginPrefix() {
        return pluginPrefix;
    }

    private final List<BukkitRunnable> bukkitRunnables = new ArrayList<>();

    @Override
    public void onEnable() {
        plugin = this;

        pluginPrefix = "&b&l[&f&lTime&7&lScheduler&b&l]";

        saveDefaultConfig();
        reloadConfig();

        Objects.requireNonNull(getServer().getPluginCommand("ts")).setExecutor(new Commands());

        setup();
    }

    @Override
    public void onDisable() {
        cancelSchedulers();

        plugin = null;
    }

    public void setup() {
        cancelSchedulers();

        loadSchedulersFromConfig();

        startSchedulers();
    }

    private void cancelSchedulers() {
        for (BukkitRunnable bukkitRunnable : bukkitRunnables) {
            if (bukkitRunnable != null && !bukkitRunnable.isCancelled()) {
                bukkitRunnable.cancel();
            }
        }

        bukkitRunnables.clear();
    }

    private void loadSchedulersFromConfig() {
        for (Map<?, ?> worldEntry : getConfig().getMapList("Worlds")) {
            for (Map.Entry<?, ?> entry : worldEntry.entrySet()) {
                loadWorldScheduler(entry);
            }
        }
    }

    private void loadWorldScheduler(Map.Entry<?, ?> entry) {
        String worldName = entry.getKey().toString();

        World world = Bukkit.getWorld(worldName);

        if (world == null) {
            getLogger().warning("World " + worldName + " not found.");
            return;
        }

        if (!(entry.getValue() instanceof Map<?, ?> worldConfig)) {
            getLogger().warning("Invalid configuration for world " + worldName + ".");
            return;
        }

        try {
            WorldManager worldManager = new WorldManager(world);

            worldManager.getTempos().add(createTempo(worldConfig, "Morning", Tempo.Name.MORNING));
            worldManager.getTempos().add(createTempo(worldConfig, "Night", Tempo.Name.NIGHT));

            BukkitRunnable bukkitRunnable = new WorldScheduler().schedule(worldManager);
            bukkitRunnables.add(bukkitRunnable);
        } catch (IllegalArgumentException exception) {
            getLogger().warning("Invalid configuration for world " + worldName + ": " + exception.getMessage());
        }
    }

    private Tempo createTempo(Map<?, ?> worldConfig, String configKey, Tempo.Name tempoName) {
        Map<?, ?> tempoConfig = getRequiredMap(worldConfig, configKey);

        Tempo tempo = new Tempo(tempoName);

        tempo.setDifficulty(readDifficulty(tempoConfig));
        tempo.setPvp(readBoolean(tempoConfig));
        tempo.setSound(readSound(tempoConfig));
        tempo.setAnnouncingMessage(readString(tempoConfig, "AnnouncingMessage"));

        return tempo;
    }

    private void startSchedulers() {
        for (BukkitRunnable bukkitRunnable : bukkitRunnables) {
            bukkitRunnable.runTaskTimer(this, 0L, 20L);
        }
    }

    private Map<?, ?> getRequiredMap(Map<?, ?> map, String key) {
        Object value = map.get(key);

        if (!(value instanceof Map<?, ?> result)) {
            throw new IllegalArgumentException("Missing or invalid section '" + key + "'");
        }

        return result;
    }

    private String readString(Map<?, ?> map, String key) {
        Object value = map.get(key);

        if (value == null) {
            throw new IllegalArgumentException("Missing value '" + key + "'");
        }

        return value.toString();
    }

    private boolean readBoolean(Map<?, ?> map) {
        return Boolean.parseBoolean(readString(map, "PvP"));
    }

    private Difficulty readDifficulty(Map<?, ?> map) {
        String value = readString(map, "Difficulty").toUpperCase(Locale.ROOT);

        try {
            return Difficulty.valueOf(value);
        } catch (IllegalArgumentException exception) {
            throw new IllegalArgumentException("Invalid difficulty '" + value + "'");
        }
    }

    private Sound readSound(Map<?, ?> map) {
        String value = readString(map, "Sound");
        NamespacedKey namespacedKey = readNamespacedKey(value);

        try {
            return Registry.SOUNDS.getOrThrow(namespacedKey);
        } catch (IllegalArgumentException exception) {
            throw new IllegalArgumentException("Invalid sound '" + value + "'");
        }
    }

    private NamespacedKey readNamespacedKey(String value) {
        NamespacedKey namespacedKey;

        if (value.contains(":")) {
            namespacedKey = NamespacedKey.fromString(value);
        } else {
            namespacedKey = NamespacedKey.minecraft(value);
        }

        if (namespacedKey == null) {
            throw new IllegalArgumentException("Invalid namespaced key '" + value + "'");
        }

        return namespacedKey;
    }
}