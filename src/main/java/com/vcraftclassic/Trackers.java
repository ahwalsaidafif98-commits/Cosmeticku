package com.vcraftclassic;

import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Semua state yang dilacak di sisi client (CPS, combo, kill, pickup, bedwars, dll). */
public class Trackers {
    private static final Minecraft mc = Minecraft.getMinecraft();

    // ---- CPS ----
    private static final List<Long> leftClicks = new ArrayList<Long>();
    private static final List<Long> rightClicks = new ArrayList<Long>();

    public static void click(int button) {
        long now = System.currentTimeMillis();
        if (button == 0) leftClicks.add(now);
        else if (button == 1) rightClicks.add(now);
    }

    public static int cps(int button) {
        List<Long> l = button == 0 ? leftClicks : rightClicks;
        long now = System.currentTimeMillis();
        for (Iterator<Long> it = l.iterator(); it.hasNext(); ) {
            if (now - it.next() > 1000) it.remove();
        }
        return l.size();
    }

    // ---- Combo / kill / target ----
    public static int combo = 0;
    public static int kills = 0;
    public static long lastHit = 0;
    public static EntityLivingBase lastTarget = null;
    public static long lastTargetTime = 0;
    private static EntityLivingBase killCandidate = null;
    private static long killCandidateTime = 0;

    public static void onAttack(net.minecraft.entity.Entity target) {
        if (!(target instanceof EntityLivingBase)) return;
        EntityLivingBase e = (EntityLivingBase) target;
        long now = System.currentTimeMillis();
        if (e.hurtResistantTime <= e.maxHurtResistantTime / 2) {
            combo++;
            lastHit = now;
        }
        lastTarget = e;
        lastTargetTime = now;
        killCandidate = e;
        killCandidateTime = now;
    }

    // ---- Sesi / uptime ----
    public static long sessionStart = System.currentTimeMillis();

    // ---- Action bar ----
    public static String actionBar = null;
    public static long actionBarTime = 0;

    // ---- Bedwars (heuristik dari chat Hypixel-style) ----
    public static final String[] TEAMS = {"Red", "Blue", "Green", "Yellow", "Aqua", "White", "Pink", "Gray"};
    public static final String[] TEAM_CODES = {"§c", "§9", "§a", "§e", "§b", "§f", "§d", "§7"};
    public static final boolean[] bedAlive = new boolean[8];
    public static int bedsBroken = 0;
    public static String toast = null;
    public static long toastTime = 0;

    static {
        resetBeds();
    }

    public static void resetBeds() {
        for (int i = 0; i < bedAlive.length; i++) bedAlive[i] = true;
        bedsBroken = 0;
    }

    public static void onChat(String text, byte type) {
        if (text == null) return;
        long now = System.currentTimeMillis();
        if (type == 2) {
            actionBar = text;
            actionBarTime = now;
            return;
        }
        if (text.contains("Protect your bed and destroy the enemy beds")) {
            resetBeds();
            return;
        }
        if (text.startsWith("BED DESTRUCTION >")) {
            String lower = text.toLowerCase();
            for (int i = 0; i < TEAMS.length; i++) {
                if (lower.contains(TEAMS[i].toLowerCase() + " bed was destroyed")) bedAlive[i] = false;
            }
            String me = mc.thePlayer != null ? mc.thePlayer.getName() : null;
            if (me != null && text.contains("destroyed by " + me)) bedsBroken++;
            toast = text.substring("BED DESTRUCTION >".length()).trim();
            toastTime = now;
        }
    }

    // ---- Pickup ----
    public static class Pickup {
        public ItemStack stack;
        public int amount;
        public long time;
        public String name;
    }

    public static final List<Pickup> pickups = new ArrayList<Pickup>();
    private static Map<String, Integer> prevInv = null;
    private static final Map<String, ItemStack> samples = new HashMap<String, ItemStack>();
    private static int warmup = 0;

    private static Map<String, Integer> snapshot(EntityPlayerSP p) {
        Map<String, Integer> m = new LinkedHashMap<String, Integer>();
        for (ItemStack s : p.inventory.mainInventory) {
            if (s == null || s.getItem() == null) continue;
            String k = Item.getIdFromItem(s.getItem()) + ":" + s.getMetadata();
            Integer c = m.get(k);
            m.put(k, (c == null ? 0 : c) + s.stackSize);
            if (!samples.containsKey(k)) {
                ItemStack copy = s.copy();
                copy.stackSize = 1;
                samples.put(k, copy);
            }
        }
        return m;
    }

    // ---- Damage vignette & camera shake ----
    public static float vignette = 0f;
    public static float shake = 0f;

    public static void addShake(float amt) {
        shake = Math.min(1.5f, shake + amt);
    }

    public static void tick() {
        EntityPlayerSP p = mc.thePlayer;
        long now = System.currentTimeMillis();
        if (p == null || mc.theWorld == null) {
            prevInv = null;
            warmup = 0;
            combo = 0;
            lastTarget = null;
            killCandidate = null;
            vignette = 0f;
            shake = 0f;
            return;
        }

        // combo: reset saat kena hit atau 3 detik tanpa hit
        if (p.maxHurtTime > 0 && p.hurtTime == p.maxHurtTime) {
            combo = 0;
            vignette = 1f;
        }
        if (combo > 0 && now - lastHit > 3000) combo = 0;

        // kill: target yang baru diserang mati dalam 5 detik
        if (killCandidate != null) {
            if (now - killCandidateTime > 5000) {
                killCandidate = null;
            } else if (killCandidate.isDead || killCandidate.getHealth() <= 0f) {
                kills++;
                killCandidate = null;
            }
        }

        vignette = Math.max(0f, vignette - 0.05f);
        shake = Math.max(0f, shake - 0.04f);

        // pickup: bandingkan inventory antar tick
        if (warmup < 40) {
            warmup++;
            prevInv = snapshot(p);
        } else {
            Map<String, Integer> cur = snapshot(p);
            if (prevInv != null) {
                for (Map.Entry<String, Integer> e : cur.entrySet()) {
                    Integer old = prevInv.get(e.getKey());
                    int diff = e.getValue() - (old == null ? 0 : old);
                    if (diff > 0) addPickup(e.getKey(), diff, now);
                }
            }
            prevInv = cur;
        }
        for (Iterator<Pickup> it = pickups.iterator(); it.hasNext(); ) {
            if (now - it.next().time > 3000) it.remove();
        }
    }

    private static void addPickup(String key, int diff, long now) {
        ItemStack s = samples.get(key);
        if (s == null) return;
        for (Pickup pk : pickups) {
            if (pk.name.equals(s.getDisplayName()) && now - pk.time < 2000) {
                pk.amount += diff;
                pk.time = now;
                return;
            }
        }
        Pickup pk = new Pickup();
        pk.stack = s;
        pk.amount = diff;
        pk.time = now;
        pk.name = s.getDisplayName();
        pickups.add(0, pk);
        while (pickups.size() > 5) pickups.remove(pickups.size() - 1);
    }
}
