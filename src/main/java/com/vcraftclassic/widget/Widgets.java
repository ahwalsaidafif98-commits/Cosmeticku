package com.vcraftclassic.widget;

import com.vcraftclassic.Trackers;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.inventory.GuiInventory;
import net.minecraft.client.multiplayer.PlayerControllerMP;
import net.minecraft.client.network.NetworkPlayerInfo;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.scoreboard.Score;
import net.minecraft.scoreboard.ScoreObjective;
import net.minecraft.scoreboard.ScorePlayerTeam;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.relauncher.ReflectionHelper;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

import java.lang.reflect.Field;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.regex.Pattern;

/** Pabrik semua widget HUD. */
public final class Widgets {
    private static final Minecraft mc = Minecraft.getMinecraft();
    private static final Gui GUI = new Gui();
    private static final SimpleDateFormat CLOCK = new SimpleDateFormat("HH:mm:ss");

    private Widgets() {
    }

    public static List<Widget> create() {
        List<Widget> l = new ArrayList<Widget>();
        l.add(new Keystrokes());
        l.add(new TextWidget("fps", "FPS", 0.005f, 0.01f, true, "144 FPS",
                () -> Minecraft.getDebugFPS() + " FPS"));
        l.add(new TextWidget("ping", "Ping", 0.005f, 0.06f, true, "32 ms", () -> {
            if (mc.thePlayer == null || mc.getNetHandler() == null) return null;
            NetworkPlayerInfo i = mc.getNetHandler().getPlayerInfo(mc.thePlayer.getUniqueID());
            return i == null ? null : i.getResponseTime() + " ms";
        }));
        l.add(new TextWidget("cps", "CPS", 0.005f, 0.11f, true, "8 | 3 CPS",
                () -> Trackers.cps(0) + " | " + Trackers.cps(1) + " CPS"));
        l.add(new TextWidget("coordinates", "Coords", 0.005f, 0.16f, true, "X: 0 Y: 64 Z: 0 (north)", () -> {
            EntityPlayerSP p = mc.thePlayer;
            if (p == null) return null;
            return String.format("X: %.0f Y: %.0f Z: %.0f (%s)", p.posX, p.posY, p.posZ,
                    EnumFacing.fromAngle(p.rotationYaw).getName());
        }));
        l.add(new TextWidget("clock", "Clock", 0.005f, 0.21f, false, "12:00:00",
                () -> CLOCK.format(new Date())));
        l.add(new TextWidget("game_time", "Game Time", 0.005f, 0.26f, false, "Game: 12:00", () -> {
            if (mc.theWorld == null) return null;
            long t = mc.theWorld.getWorldTime() % 24000L;
            int h = (int) ((t / 1000L + 6L) % 24L);
            int m = (int) ((t % 1000L) * 60L / 1000L);
            return String.format("Game: %02d:%02d", h, m);
        }));
        l.add(new TextWidget("day_counter", "Day", 0.005f, 0.31f, false, "Day 1", () -> {
            if (mc.theWorld == null) return null;
            return "Day " + (mc.theWorld.getWorldTime() / 24000L + 1L);
        }));
        l.add(new TextWidget("uptime", "Uptime", 0.005f, 0.36f, false, "Uptime: 00:00:00", () -> {
            long s = (System.currentTimeMillis() - Trackers.sessionStart) / 1000L;
            return String.format("Uptime: %02d:%02d:%02d", s / 3600, (s / 60) % 60, s % 60);
        }));
        l.add(new TextWidget("biome", "Biome", 0.005f, 0.41f, false, "Plains", () -> {
            if (mc.theWorld == null || mc.thePlayer == null) return null;
            return mc.theWorld.getBiomeGenForCoords(new BlockPos(mc.thePlayer)).biomeName;
        }));
        l.add(new TextWidget("server_address", "Server", 0.005f, 0.46f, false, "play.example.net", () -> {
            if (mc.theWorld == null) return null;
            return mc.getCurrentServerData() != null ? mc.getCurrentServerData().serverIP : "Singleplayer";
        }));
        l.add(new TextWidget("combo_counter", "Combo", 0.45f, 0.62f, true, "Combo: 3",
                () -> "Combo: " + Trackers.combo));
        l.add(new TextWidget("kill_counter", "Kills", 0.45f, 0.67f, false, "Kills: 5",
                () -> "Kills: " + Trackers.kills));
        l.add(new TextWidget("auto_sprint", "Sprint", 0.005f, 0.90f, true, "[Sprinting (Toggled)]", () -> {
            if (mc.thePlayer == null) return null;
            if (com.vcraftclassic.Config.d.autoSprint) return "[Sprinting (Toggled)]";
            return mc.thePlayer.isSprinting() ? "[Sprinting (Held)]" : null;
        }));
        l.add(new TextWidget("main_hand_item_info", "Held Item", 0.40f, 0.80f, false, "Diamond Sword (1561/1561)", () -> {
            if (mc.thePlayer == null) return null;
            ItemStack s = mc.thePlayer.getHeldItem();
            if (s == null) return null;
            String n = s.getDisplayName();
            if (s.isItemStackDamageable()) {
                n += " (" + (s.getMaxDamage() - s.getItemDamage()) + "/" + s.getMaxDamage() + ")";
            }
            return n;
        }));
        l.add(new TextWidget("action_bar", "Action Bar", 0.38f, 0.72f, false, "Action bar text", () -> {
            if (System.currentTimeMillis() - Trackers.actionBarTime > 3000L) return null;
            return Trackers.actionBar;
        }));
        l.add(new TextWidget("bed_counter", "Beds Broken", 0.005f, 0.51f, false, "Beds: 1",
                () -> "Beds: " + Trackers.bedsBroken));
        l.add(new TextWidget("bed_toast", "Bed Toast", 0.30f, 0.12f, false, "Red Bed was destroyed by Steve!", () -> {
            if (System.currentTimeMillis() - Trackers.toastTime > 4000L) return null;
            return Trackers.toast;
        }));
        l.add(new TextWidget("event_timer", "Event Timer", 0.40f, 0.05f, false, "Diamond II in 0:42", Widgets::eventLine));
        l.add(new TeamBeds());
        l.add(new BlockBreak());
        l.add(new Armor());
        l.add(new Effects());
        l.add(new Resources());
        l.add(new Target());
        l.add(new PickupDisplay());
        return l;
    }

    // ---------------- util ----------------
    private static final Pattern EVENT = Pattern.compile(".*[A-Za-z].*\\d{1,2}:\\d{2}.*");

    /** Baca sidebar scoreboard dan ambil baris yang berisi timer event (mis. "Diamond II in 0:42"). */
    private static String eventLine() {
        if (mc.theWorld == null) return null;
        Scoreboard sb = mc.theWorld.getScoreboard();
        ScoreObjective obj = sb.getObjectiveInDisplaySlot(1);
        if (obj == null) return null;
        Collection<Score> scores = sb.getSortedScores(obj);
        for (Score sc : scores) {
            ScorePlayerTeam t = sb.getPlayersTeam(sc.getPlayerName());
            String line = ScorePlayerTeam.formatPlayerName(t, sc.getPlayerName());
            line = EnumChatFormatting.getTextWithoutFormattingCodes(line);
            if (line == null) continue;
            line = line.replaceAll("[^\\x20-\\x7E]", "").trim();
            if (EVENT.matcher(line).matches() && !line.toLowerCase().contains("www.")) return line;
        }
        return null;
    }

    private static void resetGl() {
        GlStateManager.color(1f, 1f, 1f, 1f);
        GlStateManager.enableBlend();
    }

    private static void drawItem(ItemStack s, int x, int y) {
        GlStateManager.enableRescaleNormal();
        RenderHelper.enableGUIStandardItemLighting();
        mc.getRenderItem().renderItemAndEffectIntoGUI(s, x, y);
        RenderHelper.disableStandardItemLighting();
        GlStateManager.disableRescaleNormal();
        GlStateManager.disableLighting();
        resetGl();
    }

    // ---------------- Keystrokes ----------------
    public static class Keystrokes extends Widget {
        Keystrokes() {
            super("keystrokes", "Keystrokes", 0.005f, 0.60f, true);
        }

        public int width() {
            return 70;
        }

        public int height() {
            return 88;
        }

        private boolean down(int code) {
            return code > 0 && Keyboard.isKeyDown(code);
        }

        private void key(int x, int y, int w, int h, String label, boolean pressed, String sub) {
            if (pressed) com.vcraftclassic.Theme.solid(x, y, x + w, y + h, 0xAAFFFFFF);
            else panel(x, y, x + w, y + h);
            int col = pressed ? 0xFF000000 : cfg.textColor;
            int fw = mc.fontRendererObj.getStringWidth(label);
            int ty = sub == null ? y + (h - 8) / 2 : y + 2;
            mc.fontRendererObj.drawString(label, x + (w - fw) / 2, ty, col);
            if (sub != null) {
                int sw = mc.fontRendererObj.getStringWidth(sub);
                mc.fontRendererObj.drawString(sub, x + (w - sw) / 2, y + 12, pressed ? 0xFF333333 : 0xFFAAAAAA);
            }
        }

        public void draw(boolean editor) {
            boolean live = !editor && mc.currentScreen == null;
            boolean w = live && down(mc.gameSettings.keyBindForward.getKeyCode());
            boolean a = live && down(mc.gameSettings.keyBindLeft.getKeyCode());
            boolean s = live && down(mc.gameSettings.keyBindBack.getKeyCode());
            boolean d = live && down(mc.gameSettings.keyBindRight.getKeyCode());
            boolean sp = live && down(mc.gameSettings.keyBindJump.getKeyCode());
            boolean lmb = live && Mouse.isButtonDown(0);
            boolean rmb = live && Mouse.isButtonDown(1);
            key(24, 0, 22, 22, "W", w, null);
            key(0, 24, 22, 22, "A", a, null);
            key(24, 24, 22, 22, "S", s, null);
            key(48, 24, 22, 22, "D", d, null);
            key(0, 48, 34, 22, "LMB", lmb, Trackers.cps(0) + " CPS");
            key(36, 48, 34, 22, "RMB", rmb, Trackers.cps(1) + " CPS");
            key(0, 72, 70, 14, "----", sp, null);
        }
    }

    // ---------------- Armor ----------------
    public static class Armor extends Widget {
        Armor() {
            super("armor_status", "Armor", 0.90f, 0.40f, true);
        }

        private ItemStack[] pieces(boolean editor) {
            ItemStack[] out = new ItemStack[4];
            if (mc.thePlayer != null) {
                for (int i = 0; i < 4; i++) out[i] = mc.thePlayer.inventory.armorInventory[3 - i];
            }
            boolean any = false;
            for (ItemStack s : out) any |= s != null;
            if (!any && editor) {
                out[0] = new ItemStack(Items.diamond_helmet);
                out[1] = new ItemStack(Items.diamond_chestplate);
                out[2] = new ItemStack(Items.diamond_leggings);
                out[3] = new ItemStack(Items.diamond_boots);
            }
            return out;
        }

        public int width() {
            return 62;
        }

        public int height() {
            return 4 * 18 + 2;
        }

        public void draw(boolean editor) {
            ItemStack[] p = pieces(editor);
            int y = 1;
            for (ItemStack s : p) {
                if (s == null) continue;
                int w = 60;
                panel(0, y - 1, w, y + 17);
                drawItem(s, 1, y);
                if (s.isItemStackDamageable()) {
                    int left = s.getMaxDamage() - s.getItemDamage();
                    int pct = left * 100 / Math.max(1, s.getMaxDamage());
                    int col = pct > 60 ? 0xFF55FF55 : pct > 30 ? 0xFFFFFF55 : 0xFFFF5555;
                    mc.fontRendererObj.drawStringWithShadow(String.valueOf(left), 20, y + 5, col);
                }
                y += 18;
            }
        }
    }

    // ---------------- Efek potion ----------------
    public static class Effects extends Widget {
        private static final ResourceLocation INV = new ResourceLocation("textures/gui/container/inventory.png");

        Effects() {
            super("effect_icons", "Effects", 0.005f, 0.25f, true);
        }

        @SuppressWarnings("unchecked")
        private List<PotionEffect> effects(boolean editor) {
            List<PotionEffect> l = new ArrayList<PotionEffect>();
            if (mc.thePlayer != null) l.addAll(mc.thePlayer.getActivePotionEffects());
            if (l.isEmpty() && editor) {
                l.add(new PotionEffect(Potion.moveSpeed.id, 1200, 1));
                l.add(new PotionEffect(Potion.damageBoost.id, 600, 0));
            }
            return l;
        }

        public int width() {
            return 100;
        }

        public int height() {
            return Math.max(1, Math.min(8, effects(true).size())) * 20;
        }

        public void draw(boolean editor) {
            int y = 0;
            int n = 0;
            for (PotionEffect e : effects(editor)) {
                if (n++ >= 8) break;
                Potion pot = Potion.potionTypes[e.getPotionID()];
                if (pot == null) continue;
                panel(0, y, 100, y + 19);
                if (pot.hasStatusIcon()) {
                    mc.getTextureManager().bindTexture(INV);
                    GlStateManager.color(1f, 1f, 1f, 1f);
                    int idx = pot.getStatusIconIndex();
                    GUI.drawTexturedModalRect(1, y + 1, idx % 8 * 18, 198 + idx / 8 * 18, 18, 18);
                }
                String nm = net.minecraft.client.resources.I18n.format(e.getEffectName());
                if (e.getAmplifier() > 0) nm += " " + (e.getAmplifier() + 1);
                mc.fontRendererObj.drawStringWithShadow(nm, 22, y + 2, cfg.textColor);
                mc.fontRendererObj.drawStringWithShadow(Potion.getDurationString(e), 22, y + 10, 0xFFAAAAAA);
                y += 20;
            }
        }
    }

    // ---------------- Resource counter ----------------
    public static class Resources extends Widget {
        private final Item[] items = {Items.iron_ingot, Items.gold_ingot, Items.diamond, Items.emerald};

        Resources() {
            super("resource_counter", "Resources", 0.90f, 0.75f, false);
        }

        public int width() {
            return 50;
        }

        public int height() {
            return items.length * 18 + 2;
        }

        private int count(Item it) {
            if (mc.thePlayer == null) return 0;
            int c = 0;
            for (ItemStack s : mc.thePlayer.inventory.mainInventory) {
                if (s != null && s.getItem() == it) c += s.stackSize;
            }
            return c;
        }

        public void draw(boolean editor) {
            int y = 1;
            for (Item it : items) {
                panel(0, y - 1, 50, y + 17);
                drawItem(new ItemStack(it), 1, y);
                mc.fontRendererObj.drawStringWithShadow(String.valueOf(count(it)), 21, y + 5, cfg.textColor);
                y += 18;
            }
        }
    }

    // ---------------- Target HUD ----------------
    public static class Target extends Widget {
        Target() {
            super("target_hud", "Target HUD", 0.55f, 0.45f, true);
        }

        private EntityLivingBase target() {
            if (mc.objectMouseOver != null && mc.objectMouseOver.typeOfHit == MovingObjectPosition.MovingObjectType.ENTITY
                    && mc.objectMouseOver.entityHit instanceof EntityLivingBase) {
                return (EntityLivingBase) mc.objectMouseOver.entityHit;
            }
            if (Trackers.lastTarget != null && !Trackers.lastTarget.isDead
                    && System.currentTimeMillis() - Trackers.lastTargetTime < 3000L) {
                return Trackers.lastTarget;
            }
            return null;
        }

        public int width() {
            return 150;
        }

        public int height() {
            return 44;
        }

        /** Foto target: wajah (skin) untuk pemain, model 3D asli untuk mob. */
        private void portrait(EntityLivingBase e) {
            Gui.drawRect(4, 4, 40, 40, 0x90000000);
            if (e instanceof AbstractClientPlayer) {
                mc.getTextureManager().bindTexture(((AbstractClientPlayer) e).getLocationSkin());
                GlStateManager.color(1f, 1f, 1f, 1f);
                Gui.drawScaledCustomSizeModalRect(4, 4, 8, 8, 8, 8, 36, 36, 64, 64);
                Gui.drawScaledCustomSizeModalRect(4, 4, 40, 8, 8, 8, 36, 36, 64, 64);
            } else {
                float h = Math.max(e.height, 0.3f), w = Math.max(e.width, 0.3f);
                int sc = (int) Math.max(3f, Math.min(40f, Math.min(32f / h, 34f / w)));
                GlStateManager.clear(256);
                GuiInventory.drawEntityOnScreen(22, 38, sc, -15f, 0f, e);
                GlStateManager.disableLighting();
                GlStateManager.disableDepth();
                resetGl();
            }
        }

        public void draw(boolean editor) {
            EntityLivingBase t = target();
            EntityLivingBase shown = t;
            String name;
            float hp, max;
            if (t == null) {
                if (!editor) return;
                shown = mc.thePlayer;
                name = shown != null ? shown.getName() : "Steve";
                hp = 15f;
                max = 20f;
            } else {
                name = t.getName();
                hp = Math.max(0f, t.getHealth());
                max = Math.max(1f, t.getMaxHealth());
            }
            panel(0, 0, 150, 44);
            if (shown != null) portrait(shown);

            mc.fontRendererObj.drawStringWithShadow(name, 46, 7, cfg.textColor);

            float frac = Math.max(0f, Math.min(1f, hp / max));
            int fill = 46 + (int) (98 * frac);
            Gui.drawRect(45, 19, 145, 29, 0xFF000000);           // bingkai
            Gui.drawRect(46, 20, 144, 28, 0xFF3A0808);           // latar gelap kemerahan
            if (fill > 46) {
                Gui.drawRect(46, 20, fill, 28, 0xFFD01818);      // darah merah
                Gui.drawRect(46, 20, fill, 22, 0xFFFF5555);      // kilau atas
            }
            String txt = String.format("%.1f / %.0f", hp, max);
            mc.fontRendererObj.drawStringWithShadow(txt, 46, 32, 0xFFFF7070);
        }
    }

    // ---------------- Item pickup ----------------
    public static class PickupDisplay extends Widget {
        PickupDisplay() {
            super("item_pickup_display", "Pickups", 0.80f, 0.85f, true);
        }

        public int width() {
            return 120;
        }

        public int height() {
            return 5 * 18;
        }

        public void draw(boolean editor) {
            List<Trackers.Pickup> list = new ArrayList<Trackers.Pickup>(Trackers.pickups);
            if (list.isEmpty() && editor) {
                Trackers.Pickup p = new Trackers.Pickup();
                p.stack = new ItemStack(Items.diamond);
                p.amount = 3;
                p.time = System.currentTimeMillis();
                p.name = p.stack.getDisplayName();
                list.add(p);
            }
            int y = 0;
            long now = System.currentTimeMillis();
            for (Trackers.Pickup p : list) {
                long age = now - p.time;
                int alpha = age > 2500 ? Math.max(5, (int) (255 - (age - 2500) * 255 / 500)) : 255;
                panel(0, y, 120, y + 17);
                drawItem(p.stack, 1, y);
                mc.fontRendererObj.drawStringWithShadow("+" + p.amount + " " + p.name, 21, y + 5,
                        (alpha << 24) | (cfg.textColor & 0xFFFFFF));
                y += 18;
            }
        }
    }

    // ---------------- Status bed tiap tim ----------------
    public static class TeamBeds extends Widget {
        TeamBeds() {
            super("team_bed_status", "Team Beds", 0.90f, 0.05f, false);
        }

        public int width() {
            return 70;
        }

        public int height() {
            return Trackers.TEAMS.length * 10 + 4;
        }

        public void draw(boolean editor) {
            background(70, height());
            for (int i = 0; i < Trackers.TEAMS.length; i++) {
                String state = Trackers.bedAlive[i] ? "§a+" : "§cX";
                mc.fontRendererObj.drawStringWithShadow(Trackers.TEAM_CODES[i] + Trackers.TEAMS[i] + " " + state,
                        3, 3 + i * 10, cfg.textColor);
            }
        }
    }

    // ---------------- Progress block break ----------------
    public static class BlockBreak extends Widget {
        private static Field field;

        static {
            try {
                field = ReflectionHelper.findField(PlayerControllerMP.class, "curBlockDamageMP", "field_78770_f");
            } catch (Throwable t) {
                field = null;
            }
        }

        BlockBreak() {
            super("block_break_progress", "Block Break", 0.45f, 0.55f, false);
        }

        public int width() {
            return 80;
        }

        public int height() {
            return 12;
        }

        private float progress() {
            try {
                if (field != null) return field.getFloat(mc.playerController);
            } catch (Exception ignored) {
            }
            return 0f;
        }

        public void draw(boolean editor) {
            float p = editor ? 0.6f : progress();
            if (p <= 0f) return;
            p = Math.min(1f, p);
            background(80, 12);
            Gui.drawRect(3, 3, 77, 9, 0xFF333333);
            Gui.drawRect(3, 3, 3 + (int) (74 * p), 9, 0xFF55FF55);
        }
    }
}
