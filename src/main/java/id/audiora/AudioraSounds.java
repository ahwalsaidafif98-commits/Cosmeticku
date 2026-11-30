package id.audiora;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemAxe;
import net.minecraft.item.ItemBow;
import net.minecraft.item.ItemFishingRod;
import net.minecraft.item.ItemHoe;
import net.minecraft.item.ItemPickaxe;
import net.minecraft.item.ItemSpade;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraft.item.ItemTool;
import net.minecraft.util.ResourceLocation;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.HashSet;
import java.util.Map;
import java.util.Random;
import java.util.Set;

/** Helpers for playing Audiora sound events and picking the right one for a tool. */
public final class AudioraSounds {
    private static final Set<String> KEYS = new HashSet<String>();
    private static final Random RNG = new Random();

    private AudioraSounds() {}

    /** Reads the event names from our own sounds.json so we only ever play events that exist. */
    public static void loadKeys() {
        try (InputStream in = AudioraSounds.class.getResourceAsStream("/assets/audiora/sounds.json")) {
            JsonObject o = new JsonParser().parse(new InputStreamReader(in, "UTF-8")).getAsJsonObject();
            for (Map.Entry<String, JsonElement> en : o.entrySet()) KEYS.add(en.getKey());
        } catch (Exception ex) {
            System.err.println("[Audiora] Could not read sounds.json: " + ex);
        }
    }

    public static boolean has(String key) {
        return KEYS.contains(key);
    }

    /** First candidate that is a real sound event, or null. */
    public static String first(String... candidates) {
        for (String c : candidates) if (c != null && KEYS.contains(c)) return c;
        return null;
    }

    public static void play(String key, float volume, float pitchVariance) {
        Minecraft mc = Minecraft.getMinecraft();
        EntityPlayer p = mc.thePlayer;
        if (key == null || p == null || !AudioraConfig.I.masterEnabled) return;
        float pitch = 1f + (RNG.nextFloat() - 0.5f) * 2f * pitchVariance;
        mc.getSoundHandler().playSound(new PositionedSoundRecord(
                new ResourceLocation(Audiora.MODID, key), volume, pitch,
                (float) p.posX, (float) p.posY, (float) p.posZ));
    }

    // ---- tool classification -------------------------------------------------

    /** sword, axe, pickaxe, shovel, hoe, bow, rods, empty_hand — or null for anything else. */
    public static String toolType(ItemStack s) {
        if (s == null) return "empty_hand";
        Item i = s.getItem();
        if (i instanceof ItemSword) return "sword";
        if (i instanceof ItemAxe) return "axe";
        if (i instanceof ItemPickaxe) return "pickaxe";
        if (i instanceof ItemSpade) return "shovel";
        if (i instanceof ItemHoe) return "hoe";
        if (i instanceof ItemBow) return "bow";
        if (i instanceof ItemFishingRod) return "rods";
        return null;
    }

    /** wooden, stone, iron, gold, diamond — or "general". */
    public static String material(ItemStack s) {
        if (s == null) return "general";
        Item i = s.getItem();
        String m = null;
        if (i instanceof ItemSword) m = ((ItemSword) i).getToolMaterialName();
        else if (i instanceof ItemTool) m = ((ItemTool) i).getToolMaterialName();
        else if (i instanceof ItemHoe) m = ((ItemHoe) i).getMaterialName();
        if (m == null) return "general";
        m = m.toUpperCase();
        if (m.equals("WOOD")) return "wooden";
        if (m.equals("STONE")) return "stone";
        if (m.equals("IRON")) return "iron";
        if (m.equals("GOLD")) return "gold";
        if (m.equals("EMERALD") || m.equals("DIAMOND")) return "diamond";
        return "general";
    }

    private static String mat(ItemStack s) {
        return AudioraConfig.I.materialSounds ? material(s) : "general";
    }

    public static String swingSound(ItemStack s) {
        String t = toolType(s);
        if (t == null) return null;
        String m = mat(s);
        switch (t) {
            case "empty_hand": return first("swing.empty_hand");
            case "sword":
            case "axe": return first("swing." + t + "." + m, "swing." + t + ".general", "swing." + t);
            case "pickaxe": return first("swing.pickaxe.general");
            case "rods": return first("swing.rods");
            default: return first("swing.club"); // shovel, hoe
        }
    }

    public static String selectSound(ItemStack s) {
        String t = toolType(s);
        if (t == null || t.equals("empty_hand") || t.equals("rods")) return null;
        String m = mat(s);
        return first("select." + t + "." + m, "select." + t + ".general", "select." + t);
    }

    /** kind = crit | knockback | strong | weak */
    public static String hitSound(ItemStack s, String kind) {
        String t = toolType(s);
        String base = "hit.weapon_n_tool.general";
        if ("sword".equals(t)) base = "hit.weapon_n_tool.sword";
        else if ("axe".equals(t)) base = "hit.weapon_n_tool.axe";
        return first(base + "." + kind, "hit.weapon_n_tool.general." + kind, "hit.weapon_n_tool.general.strong");
    }
}
