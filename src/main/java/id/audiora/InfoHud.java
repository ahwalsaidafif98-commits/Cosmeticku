package id.audiora;

import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MovingObjectPosition;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;

/**
 * HUD: crit combo, target info (name + health), pickup / ore toasts, plus floating damage numbers.
 * Every element is drawn centred on a position the player can drag in the settings screen.
 */
public class InfoHud {
    /** Unscaled size of each element, used for drawing the preview boxes in the settings screen. */
    public static final int[] BOX_W = {80, 96, 110, 160, 62, 56, 114, 64};
    public static final int[] BOX_H = {28, 24, 40, 26, 62, 58, 32, 14};

    private static class Toast {
        final String text;
        int age;
        Toast(String t) { text = t; }
    }

    private static class Dmg {
        final double x, y, z;
        final float amount;
        final boolean crit;
        int age;
        Dmg(double x, double y, double z, float a, boolean crit) {
            this.x = x; this.y = y; this.z = z; this.amount = a; this.crit = crit;
        }
    }

    private static final List<Toast> toasts = new ArrayList<Toast>();
    private static final Map<String, Integer> oreCounts = new LinkedHashMap<String, Integer>();
    private static EntityLivingBase target;
    private static int targetTicks;

    private final Map<String, Integer> prevCounts = new HashMap<String, Integer>();
    private final Map<Integer, Float> hp = new HashMap<Integer, Float>();
    private final List<Dmg> dmgs = new ArrayList<Dmg>();
    private final Random rng = new Random();
    private EntityPlayer lastPlayer;
    private BlockPos trackPos;
    private IBlockState trackState;

    // ------------------------------------------------------------------ ticking

    @SubscribeEvent
    public void onTick(TickEvent.ClientTickEvent e) {
        if (e.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getMinecraft();
        EntityPlayer p = mc.thePlayer;
        if (p == null || mc.theWorld == null) {
            lastPlayer = null;
            return;
        }
        boolean first = p != lastPlayer;
        if (first) {
            lastPlayer = p;
            prevCounts.clear();
            hp.clear();
            dmgs.clear();
            toasts.clear();
            oreCounts.clear();
            trackPos = null;
            target = null;
            StatusHud.resetTimer();
        }

        updatePickups(mc, p, first);
        updateMining(mc, p);
        updateTarget(mc, p);
        updateDamage(mc, p);

        for (Iterator<Toast> it = toasts.iterator(); it.hasNext(); ) {
            if (++it.next().age > 80) it.remove();
        }
    }

    private void updatePickups(Minecraft mc, EntityPlayer p, boolean first) {
        Map<String, Integer> now = new HashMap<String, Integer>();
        for (ItemStack s : p.inventory.mainInventory) {
            if (s == null) continue;
            String name = s.getDisplayName();
            Integer c = now.get(name);
            now.put(name, (c == null ? 0 : c) + s.stackSize);
        }
        if (!first) {
            boolean gained = false;
            for (Map.Entry<String, Integer> en : now.entrySet()) {
                Integer old = prevCounts.get(en.getKey());
                int diff = en.getValue() - (old == null ? 0 : old);
                if (diff > 0) {
                    gained = true;
                    if (AudioraConfig.I.hudEnabled[2]) addToast("+" + diff + " " + en.getKey());
                }
            }
            // Picking things up from the world; moving items around in a GUI is silent here.
            if (gained && mc.currentScreen == null) AudioraSounds.play("pickup_item", 0.6f, 0.08f);
        }
        prevCounts.clear();
        prevCounts.putAll(now);
    }

    private void addToast(String text) {
        // merge "+1 Dirt" bursts into the newest toast of the same item instead of spamming the list
        toasts.add(0, new Toast(text));
        while (toasts.size() > 4) toasts.remove(toasts.size() - 1);
    }

    private void updateMining(Minecraft mc, EntityPlayer p) {
        MovingObjectPosition mop = mc.objectMouseOver;
        BlockPos cur = null;
        if (mc.gameSettings.keyBindAttack.isKeyDown() && mop != null
                && mop.typeOfHit == MovingObjectPosition.MovingObjectType.BLOCK) {
            cur = mop.getBlockPos();
        }
        if (trackPos != null && !trackPos.equals(cur)) {
            if (mc.theWorld.isAirBlock(trackPos) && trackState != null) {
                String unlocal = trackState.getBlock().getUnlocalizedName().toLowerCase();
                if (unlocal.contains("ore")) {
                    String name = trackState.getBlock().getLocalizedName();
                    Integer c = oreCounts.get(name);
                    oreCounts.put(name, (c == null ? 0 : c) + 1);
                    if (AudioraConfig.I.hudEnabled[2]) addToast("Mined " + name);
                }
            }
            trackPos = null;
            trackState = null;
        }
        if (cur != null && trackPos == null) {
            trackPos = cur;
            trackState = mc.theWorld.getBlockState(cur);
        }
    }

    private void updateTarget(Minecraft mc, EntityPlayer p) {
        MovingObjectPosition mop = mc.objectMouseOver;
        if (mop != null && mop.typeOfHit == MovingObjectPosition.MovingObjectType.ENTITY
                && mop.entityHit instanceof EntityLivingBase && mop.entityHit != p) {
            target = (EntityLivingBase) mop.entityHit;
            targetTicks = 40;
        } else if (targetTicks > 0 && --targetTicks == 0) {
            target = null;
        }
        if (target != null && target.isDead) target = null;
    }

    private void updateDamage(Minecraft mc, EntityPlayer p) {
        Set<Integer> seen = new HashSet<Integer>();
        long now = mc.theWorld.getTotalWorldTime();
        for (Entity en : mc.theWorld.loadedEntityList) {
            if (!(en instanceof EntityLivingBase) || en == p || en.isDead) continue;
            if (p.getDistanceSqToEntity(en) > 24 * 24) continue;
            EntityLivingBase le = (EntityLivingBase) en;
            int id = le.getEntityId();
            seen.add(id);
            float h = le.getHealth();
            Float old = hp.get(id);
            if (old != null && h < old - 0.01f && AudioraConfig.I.damageNumbers && AudioraConfig.I.masterEnabled) {
                boolean crit = now - CombatHandler.lastCritTime <= 3;
                dmgs.add(new Dmg(le.posX + (rng.nextDouble() - 0.5) * 0.6, le.posY + le.height + 0.3,
                        le.posZ + (rng.nextDouble() - 0.5) * 0.6, old - h, crit));
            }
            hp.put(id, h);
        }
        hp.keySet().retainAll(seen);
        for (Iterator<Dmg> it = dmgs.iterator(); it.hasNext(); ) {
            if (++it.next().age > 30) it.remove();
        }
    }

    // ------------------------------------------------------------------ rendering (HUD)

    @SubscribeEvent
    public void onOverlay(RenderGameOverlayEvent.Post e) {
        if (e.type != RenderGameOverlayEvent.ElementType.ALL) return;
        Minecraft mc = Minecraft.getMinecraft();
        AudioraConfig c = AudioraConfig.I;
        if (!c.masterEnabled || mc.thePlayer == null || mc.gameSettings.showDebugInfo) return;
        if (mc.currentScreen instanceof SettingsScreen) return; // the screen draws its own previews
        ScaledResolution sr = e.resolution;
        for (int i = 0; i < AudioraConfig.HUD_COUNT; i++) {
            if (!c.hudEnabled[i]) continue;
            draw(i, Math.round(c.hudX[i] * sr.getScaledWidth()), Math.round(c.hudY[i] * sr.getScaledHeight()),
                    c.hudScale[i] / 100f, false);
        }
    }

    /** Draws HUD element {@code id} centred on (cx, cy). preview = show sample content. */
    public static void draw(int id, int cx, int cy, float scale, boolean preview) {
        Minecraft mc = Minecraft.getMinecraft();
        FontRenderer fr = mc.fontRendererObj;
        GlStateManager.pushMatrix();
        GlStateManager.translate(cx, cy, 0);
        GlStateManager.scale(scale, scale, 1f);
        GlStateManager.enableBlend();
        GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
        switch (id) {
            case 0: drawCombo(fr, preview); break;
            case 1: drawTarget(fr, preview); break;
            case 2: drawItems(fr, preview); break;
            default: StatusHud.draw(id, preview); break;
        }
        GlStateManager.disableBlend();
        GlStateManager.color(1f, 1f, 1f, 1f);
        GlStateManager.popMatrix();
    }

    private static int alpha(int a, int rgb) {
        a = Math.max(5, Math.min(255, a));
        return (a << 24) | (rgb & 0xFFFFFF);
    }

    private static void centered(FontRenderer fr, String s, int y, int color) {
        fr.drawStringWithShadow(s, -fr.getStringWidth(s) / 2f, y, color);
    }

    private static void drawCombo(FontRenderer fr, boolean preview) {
        int combo = preview ? 3 : CombatHandler.combo;
        int ticks = preview ? 50 : CombatHandler.comboTicks;
        if (combo <= 0 || ticks <= 0) return;
        int a = preview ? 255 : (int) (Math.min(1f, ticks / 12f) * 255);
        float pop = preview ? 0f : CombatHandler.popTicks / 8f;
        GlStateManager.pushMatrix();
        float s = 1.6f + 0.5f * pop;
        GlStateManager.scale(s, s, 1f);
        centered(fr, "CRITICAL!", -10, alpha(a, 0xFFAA00));
        GlStateManager.popMatrix();
        centered(fr, "x" + combo + " combo", 6, alpha(a, 0xFFFFFF));
    }

    private static void drawTarget(FontRenderer fr, boolean preview) {
        String name; float health, max;
        if (preview) {
            name = "Zombie"; health = 14f; max = 20f;
        } else {
            if (target == null) return;
            name = target.getName(); health = target.getHealth(); max = Math.max(1f, target.getMaxHealth());
        }
        int a = preview ? 255 : (int) (Math.min(1f, targetTicks / 10f) * 255);
        centered(fr, name, -10, alpha(a, 0xFFFFFF));
        int w = 80;
        float frac = Math.max(0f, Math.min(1f, health / max));
        Gui.drawRect(-w / 2 - 1, 1, w / 2 + 1, 9, alpha(a * 2 / 3, 0x000000));
        int color = frac > 0.5f ? 0x55FF55 : frac > 0.25f ? 0xFFAA00 : 0xFF5555;
        Gui.drawRect(-w / 2, 2, -w / 2 + Math.round(w * frac), 8, alpha(a, color));
        centered(fr, Math.round(health * 10) / 10f + " / " + Math.round(max * 10) / 10f, 11, alpha(a, 0xDDDDDD));
    }

    private static void drawItems(FontRenderer fr, boolean preview) {
        int y = -14;
        if (preview) {
            centered(fr, "+3 Iron Ingot", y, alpha(255, 0x55FF55));
            centered(fr, "Mined Diamond Ore", y + 10, alpha(255, 0x55FFFF));
            centered(fr, "Ore: Diamond Ore x2", y + 24, alpha(255, 0xFFD27F));
            return;
        }
        for (Toast t : toasts) {
            int a = t.age < 60 ? 255 : (int) ((80 - t.age) / 20f * 255);
            centered(fr, t.text, y, alpha(a, t.text.startsWith("Mined") ? 0x55FFFF : 0x55FF55));
            y += 10;
        }
        if (!oreCounts.isEmpty()) {
            y += 4;
            StringBuilder sb = new StringBuilder();
            int n = 0;
            for (Map.Entry<String, Integer> en : oreCounts.entrySet()) {
                if (n++ >= 2) break;
                sb.append(sb.length() == 0 ? "" : "  ").append(en.getKey()).append(" x").append(en.getValue());
            }
            centered(fr, "Ore: " + sb, y, alpha(220, 0xFFD27F));
        }
    }

    // ------------------------------------------------------------------ rendering (damage numbers)

    @SubscribeEvent
    public void onWorld(RenderWorldLastEvent e) {
        Minecraft mc = Minecraft.getMinecraft();
        if (dmgs.isEmpty() || !AudioraConfig.I.damageNumbers || !AudioraConfig.I.masterEnabled) return;
        Entity v = mc.getRenderViewEntity();
        if (v == null) return;
        float pt = e.partialTicks;
        double vx = v.lastTickPosX + (v.posX - v.lastTickPosX) * pt;
        double vy = v.lastTickPosY + (v.posY - v.lastTickPosY) * pt;
        double vz = v.lastTickPosZ + (v.posZ - v.lastTickPosZ) * pt;
        RenderManager rm = mc.getRenderManager();
        FontRenderer fr = mc.fontRendererObj;

        for (Dmg d : dmgs) {
            float life = (d.age + pt) / 30f;
            double rise = (d.age + pt) * 0.03;
            float amt = Math.round(d.amount * 10f) / 10f;
            String text = (amt == (int) amt) ? "-" + (int) amt : "-" + amt;
            float size = d.crit ? 0.045f : 0.03f;
            int a = (int) (Math.min(1f, (1f - life) * 3f) * 255);

            GlStateManager.pushMatrix();
            GlStateManager.translate(d.x - vx, d.y + rise - vy, d.z - vz);
            GlStateManager.rotate(-rm.playerViewY, 0f, 1f, 0f);
            GlStateManager.rotate(rm.playerViewX, 1f, 0f, 0f);
            GlStateManager.scale(-size, -size, size);
            GlStateManager.disableLighting();
            GlStateManager.disableDepth();
            GlStateManager.enableBlend();
            GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
            fr.drawStringWithShadow(text, -fr.getStringWidth(text) / 2f, 0, alpha(a, d.crit ? 0xFFAA00 : 0xFF5555));
            GlStateManager.enableDepth();
            GlStateManager.enableLighting();
            GlStateManager.disableBlend();
            GlStateManager.color(1f, 1f, 1f, 1f);
            GlStateManager.popMatrix();
        }
    }
}
