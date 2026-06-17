package me.thiagorigonatti.timescheduler;

import org.bukkit.World;

import java.util.HashSet;
import java.util.Set;

public class WorldManager {

    private final World world;

    private final Set<Tempo> tempos = new HashSet<>();

    public Set<Tempo> getTempos() {
        return tempos;
    }

    public World getWorld() {
        return world;
    }

    public Tempo getTempo(Tempo.Name name) {
        return tempos.stream().filter(tempo -> tempo.getName() == name).findFirst().orElse(null);
    }

    public WorldManager(World world) {
        this.world = world;
    }
}
