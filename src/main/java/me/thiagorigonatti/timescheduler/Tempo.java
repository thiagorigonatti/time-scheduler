package me.thiagorigonatti.timescheduler;

import org.bukkit.Difficulty;
import org.bukkit.Sound;

public class Tempo {

    public enum Name {
        NIGHT,
        MORNING
    }

    private final Name name;
    private Sound sound;
    private Difficulty difficulty;
    private Boolean pvp;
    private String announcingMessage;

    public Name getName() {
        return name;
    }

    public Tempo(Name name) {
        this.name = name;
    }

    public Sound getSound() {
        return sound;
    }

    public Difficulty getDifficulty() {
        return difficulty;
    }

    public Boolean getPvp() {
        return pvp;
    }

    public void setSound(Sound sound) {
        this.sound = sound;
    }

    public void setDifficulty(Difficulty difficulty) {
        this.difficulty = difficulty;
    }

    public void setPvp(Boolean pvp) {
        this.pvp = pvp;
    }

    public String getAnnouncingMessage() {
        return announcingMessage;
    }

    public void setAnnouncingMessage(String announcingMessage) {
        this.announcingMessage = announcingMessage;
    }
}
