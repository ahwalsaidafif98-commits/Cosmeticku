package com.soundify.reborn;

import java.io.File;
import java.util.HashMap;
import java.util.Map;

import net.minecraftforge.common.config.Configuration;

/** Settings live in config/soundifyreborn.cfg (edit the file, restart the game). */
public class SoundConfig {
    public static float master = 1.0F;
    private static final Map<String, Boolean> groups = new HashMap<String, Boolean>();
    public static final String[] GROUPS = { "combat", "items", "gui", "movement", "effects", "bedwars" };

    public static void load(File file) {
        Configuration cfg = new Configuration(file);
        cfg.load();
        master = (float) cfg.get("general", "masterVolume", 1.0D, "Master volume of all Soundify sounds (0.0 - 2.0)", 0.0D, 2.0D).getDouble();
        for (String g : GROUPS) {
            groups.put(g, Boolean.valueOf(cfg.get("groups", g, true, "Enable the " + g + " sounds").getBoolean()));
        }
        if (cfg.hasChanged()) cfg.save();
    }

    public static boolean enabled(String group) {
        Boolean b = groups.get(group);
        return b == null || b.booleanValue();
    }
}
