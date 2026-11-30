package id.audiora;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.minecraft.client.Minecraft;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.Reader;
import java.io.Writer;

/** Settings stored in .minecraft/config/audiora.json */
public class AudioraConfig {
    public static final String[] CATEGORY_NAMES = {
            "Footsteps", "Blocks", "Combat", "Mobs", "Ambient", "Weather", "UI", "Items"};
    public static final String[] HUD_NAMES = {"Crit Combo", "Target Info", "Pickup / Ore Info",
            "Info Bar", "Keystrokes", "Armor", "Item Card", "Status"};
    public static final int HUD_COUNT = HUD_NAMES.length;

    public boolean masterEnabled = true;
    public int masterVolume = 100;
    public boolean[] categoryEnabled = {true, true, true, true, true, true, true, true};
    public int[] categoryVolume = {100, 100, 100, 100, 100, 100, 100, 100};

    /** NEW: pick swing/hit/select sounds by tool material (wood, stone, iron, gold, diamond). */
    public boolean materialSounds = true;
    /** NEW: floating damage numbers above mobs. */
    public boolean damageNumbers = true;
    /** NEW: particles on hit. 0 Off, 1 Sparks, 2 Explosive, 3 Anime. */
    public int hitEffect = 2;
    /** Replace vanilla click / xp / pickup / bow sounds with the Audiora ones. */
    public boolean replaceVanilla = true;

    public boolean[] hudEnabled = {true, true, true, true, true, true, true, true};
    /** Centre of each HUD element as a fraction of the screen, so it survives GUI-scale changes. */
    public float[] hudX = {0.50f, 0.50f, 0.88f, 0.19f, 0.08f, 0.07f, 0.87f, 0.07f};
    public float[] hudY = {0.38f, 0.14f, 0.45f, 0.05f, 0.55f, 0.78f, 0.92f, 0.95f};
    public int[] hudScale = {100, 100, 100, 100, 100, 100, 100, 100};

    public static AudioraConfig I = new AudioraConfig();

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private static File file() {
        return new File(Minecraft.getMinecraft().mcDataDir, "config/audiora.json");
    }

    public static void load() {
        File f = file();
        if (f.exists()) {
            try (Reader r = new FileReader(f)) {
                AudioraConfig c = GSON.fromJson(r, AudioraConfig.class);
                if (c != null) I = c;
            } catch (Exception ex) {
                System.err.println("[Audiora] Could not read config, using defaults: " + ex);
            }
        }
        I.sanitize();
        save();
    }

    public static void save() {
        File f = file();
        try {
            f.getParentFile().mkdirs();
            try (Writer w = new FileWriter(f)) {
                GSON.toJson(I, w);
            }
        } catch (Exception ex) {
            System.err.println("[Audiora] Could not save config: " + ex);
        }
    }

    public static void reset() {
        I = new AudioraConfig();
        save();
    }

    /** Repairs arrays of the wrong length (hand-edited or older config files). */
    private void sanitize() {
        AudioraConfig d = new AudioraConfig();
        if (categoryEnabled == null || categoryEnabled.length != d.categoryEnabled.length) categoryEnabled = d.categoryEnabled;
        if (categoryVolume == null || categoryVolume.length != d.categoryVolume.length) categoryVolume = d.categoryVolume;
        // Older configs only had 3 HUD elements: keep those values, fill the new ones with defaults.
        hudEnabled = grow(hudEnabled, d.hudEnabled);
        hudX = grow(hudX, d.hudX);
        hudY = grow(hudY, d.hudY);
        hudScale = grow(hudScale, d.hudScale);
        masterVolume = clamp(masterVolume, 0, 100);
        hitEffect = clamp(hitEffect, 0, 3);
        for (int i = 0; i < categoryVolume.length; i++) categoryVolume[i] = clamp(categoryVolume[i], 0, 100);
        for (int i = 0; i < HUD_COUNT; i++) {
            hudX[i] = Math.max(0.02f, Math.min(0.98f, hudX[i]));
            hudY[i] = Math.max(0.02f, Math.min(0.98f, hudY[i]));
            hudScale[i] = clamp(hudScale[i], 50, 250);
        }
    }

    private static boolean[] grow(boolean[] cur, boolean[] def) {
        boolean[] out = def.clone();
        if (cur != null) System.arraycopy(cur, 0, out, 0, Math.min(cur.length, out.length));
        return out;
    }

    private static float[] grow(float[] cur, float[] def) {
        float[] out = def.clone();
        if (cur != null) System.arraycopy(cur, 0, out, 0, Math.min(cur.length, out.length));
        return out;
    }

    private static int[] grow(int[] cur, int[] def) {
        int[] out = def.clone();
        if (cur != null) System.arraycopy(cur, 0, out, 0, Math.min(cur.length, out.length));
        return out;
    }

    public static int clamp(int v, int lo, int hi) {
        return Math.max(lo, Math.min(hi, v));
    }

    /** Gain multiplier for a category index (master x category). */
    public float scale(int category) {
        if (!masterEnabled) return 1f;
        return (masterVolume / 100f) * (categoryVolume[category] / 100f);
    }
}
