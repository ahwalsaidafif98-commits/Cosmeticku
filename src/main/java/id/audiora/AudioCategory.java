package id.audiora;

import net.minecraft.util.ResourceLocation;

/** Maps a sound location to an index into AudioraConfig.CATEGORY_NAMES (or -1 = leave alone). */
public final class AudioCategory {
    public static final int FOOTSTEPS = 0, BLOCKS = 1, COMBAT = 2, MOBS = 3,
            AMBIENT = 4, WEATHER = 5, UI = 6, ITEMS = 7;

    private AudioCategory() {}

    public static int of(ResourceLocation rl) {
        if (rl == null) return -1;
        String p = rl.getResourcePath().toLowerCase();
        if (rl.getResourceDomain().equals(Audiora.MODID)) return ofAudiora(p);
        return ofVanilla(p);
    }

    private static int ofAudiora(String p) {
        if (p.startsWith("hit.") || p.startsWith("swing.") || p.startsWith("select.")
                || p.startsWith("use.") || p.startsWith("vanilla.entity.arrow")) return COMBAT;
        if (p.startsWith("vanilla.entity.experience_orb") || p.startsWith("vanilla.entity.player")
                || p.startsWith("pickup_") || p.startsWith("vanilla.item")) return ITEMS;
        if (p.startsWith("ui_") || p.startsWith("inv_") || p.startsWith("hotbar")
                || p.startsWith("item_")) return UI;
        if (p.equals("birds_forest") || p.equals("crickets_night") || p.equals("open_air_wind")) return AMBIENT;
        return -1;
    }

    private static int ofVanilla(String p) {
        if (p.startsWith("step.")) return FOOTSTEPS;
        if (p.startsWith("ambient.weather")) return WEATHER;
        if (p.startsWith("ambient.")) return AMBIENT;
        if (p.startsWith("mob.") || p.startsWith("game.neutral") || p.startsWith("game.hostile")) return MOBS;
        if (p.startsWith("damage.") || p.startsWith("game.player") || p.equals("random.bow")
                || p.equals("random.bowhit") || p.equals("random.successful_hit")) return COMBAT;
        if (p.startsWith("dig.") || p.startsWith("tile.") || p.startsWith("fire.") || p.startsWith("liquid.")
                || p.startsWith("random.break") || p.startsWith("random.chest") || p.startsWith("random.door")
                || p.startsWith("random.explode") || p.startsWith("random.glass") || p.startsWith("random.anvil"))
            return BLOCKS;
        if (p.startsWith("gui.") || p.equals("random.click")) return UI;
        if (p.equals("random.pop") || p.equals("random.orb") || p.equals("random.levelup")
                || p.startsWith("random.eat") || p.equals("random.burp") || p.startsWith("random.drink")
                || p.equals("random.fizz")) return ITEMS;
        return -1; // music, records, note blocks, etc.
    }
}
