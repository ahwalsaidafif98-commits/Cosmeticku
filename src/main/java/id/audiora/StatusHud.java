package id.audiora;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.network.NetHandlerPlayClient;
import net.minecraft.client.network.NetworkPlayerInfo;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.util.BlockPos;

/**
 * Compact "dashboard" HUD elements (ids 3..7): info bar, keystrokes, armor, held-item card, movement status.
 * Dark translucent rounded panels; every element is drawn around the origin (0,0) = its centre.
 */
public final class StatusHud {
    private static final int PANEL = 0x99101418;
    private static final int PANEL_ON = 0xDDF2F2F2;
    private static long joinMillis = System.currentTimeMillis();
    private static ItemStack sampleTool, sampleHelmet, sampleChest, sampleLegs, sampleBoots;

    private StatusHud() {}

    public static void resetTimer() {
        joinMillis = System.currentTimeMillis();
    }

    public static void draw(int id, boolean preview) {
        Minecraft mc = Minecraft.getMinecraft();
        EntityPlayer p = mc.thePlayer;
        if (p == null) return;
        FontRenderer fr = mc.fontRendererObj;
        switch (id) {
            case 3: infoBar(mc, p, fr); break;
            case 4: keys(mc, fr, preview); break;
            case 5: armor(p, fr, preview); break;
            case 6: itemCard(p, fr, preview); break;
            default: status(p, fr, preview); break;
        }
    }

    // ------------------------------------------------------------------ helpers

    /** Dark panel with the four corner pixels cut off, which reads as rounded at GUI scale. */
    private static void panel(int x1, int y1, int x2, int y2, int color) {
        Gui.drawRect(x1 + 1, y1, x2 - 1, y2, color);
        Gui.drawRect(x1, y1 + 1, x2, y2 - 1, color);
    }

    private static void tag(FontRenderer fr, String s, int x, int y, int textColor) {
        int w = fr.getStringWidth(s) + 6;
        panel(x, y, x + w, y + 11, PANEL);
        fr.drawStringWithShadow(s, x + 3, y + 2, textColor);
    }

    private static void icon(ItemStack s, int x, int y, float scale) {
        Minecraft mc = Minecraft.getMinecraft();
        GlStateManager.pushMatrix();
        GlStateManager.translate(x, y, 0);
        GlStateManager.scale(scale, scale, 1f);
        RenderHelper.enableGUIStandardItemLighting();
        mc.getRenderItem().renderItemIntoGUI(s, 0, 0);
        RenderHelper.disableStandardItemLighting();
        GlStateManager.popMatrix();
        GlStateManager.enableBlend();
        GlStateManager.color(1f, 1f, 1f, 1f);
    }

    private static int percentColor(int pct) {
        return pct >= 50 ? 0xFFFFFF : pct >= 25 ? 0xFFD24A : 0xFF5555;
    }

    // ------------------------------------------------------------------ 3: info bar

    private static void infoBar(Minecraft mc, EntityPlayer p, FontRenderer fr) {
        long t = mc.theWorld != null ? mc.theWorld.getWorldTime() : 0;
        long day = t / 24000L + 1;
        int hour = (int) ((t / 1000L + 6) % 24);
        int min = (int) ((t % 1000L) * 60L / 1000L);

        long secs = (System.currentTimeMillis() - joinMillis) / 1000L;
        String timer = String.format("%02d:%02d:%02d", secs / 3600, (secs / 60) % 60, secs % 60);

        int ping = 0;
        NetHandlerPlayClient nh = mc.getNetHandler();
        NetworkPlayerInfo info = nh == null ? null : nh.getPlayerInfo(p.getUniqueID());
        if (info != null) ping = info.getResponseTime();

        String biome = "?";
        if (mc.theWorld != null) biome = mc.theWorld.getBiomeGenForCoords(new BlockPos(p)).biomeName;

        int fps = Minecraft.getDebugFPS();
        String[] l1 = {fps + " FPS", timer, String.format("Time: %02d:%02d", hour, min), "Day: " + day};
        int[] c1 = {fps >= 60 ? 0x55FF55 : fps >= 30 ? 0xFFD24A : 0xFF5555, 0x55FF55, 0xFFFFFF, 0xFFFFFF};
        String[] l2 = {ping + "ms", "Biome: " + biome};
        int[] c2 = {ping < 100 ? 0x55FF55 : 0xFFD24A, 0xFFFFFF};

        row(fr, l1, c1, -12);
        row(fr, l2, c2, 1);
    }

    /** Draws a centred row of tags. */
    private static void row(FontRenderer fr, String[] items, int[] colors, int y) {
        int total = -2;
        for (String s : items) total += fr.getStringWidth(s) + 6 + 2;
        int x = -total / 2;
        for (int i = 0; i < items.length; i++) {
            tag(fr, items[i], x, y, colors[i]);
            x += fr.getStringWidth(items[i]) + 6 + 2;
        }
    }

    // ------------------------------------------------------------------ 4: keystrokes

    private static void key(FontRenderer fr, int x, int y, int w, int h, String label, boolean down) {
        panel(x, y, x + w, y + h, down ? PANEL_ON : PANEL);
        fr.drawString(label, x + (w - fr.getStringWidth(label)) / 2, y + (h - 8) / 2 + 1, down ? 0x101418 : 0xFFFFFF);
    }

    private static void keys(Minecraft mc, FontRenderer fr, boolean preview) {
        net.minecraft.client.settings.GameSettings g = mc.gameSettings;
        boolean w = preview || g.keyBindForward.isKeyDown();
        boolean a = g.keyBindLeft.isKeyDown(), s = g.keyBindBack.isKeyDown(), d = g.keyBindRight.isKeyDown();
        boolean lmb = preview || g.keyBindAttack.isKeyDown(), rmb = g.keyBindUseItem.isKeyDown();
        boolean jump = g.keyBindJump.isKeyDown();
        key(fr, -9, -31, 18, 16, "W", w);
        key(fr, -29, -13, 18, 16, "A", a);
        key(fr, -9, -13, 18, 16, "S", s);
        key(fr, 11, -13, 18, 16, "D", d);
        key(fr, -29, 5, 28, 16, "LMB", lmb);
        key(fr, 1, 5, 28, 16, "RMB", rmb);
        panel(-29, 23, 29, 29, jump ? PANEL_ON : PANEL);
        Gui.drawRect(-20, 25, 20, 27, jump ? 0xFF101418 : 0xAAFFFFFF);
    }

    // ------------------------------------------------------------------ 5: armor durability

    private static void armor(EntityPlayer p, FontRenderer fr, boolean preview) {
        if (preview && sampleHelmet == null) {
            sampleHelmet = new ItemStack(Items.diamond_helmet);
            sampleChest = new ItemStack(Items.diamond_chestplate);
            sampleLegs = new ItemStack(Items.diamond_leggings);
            sampleBoots = new ItemStack(Items.diamond_boots);
        }
        ItemStack[] pieces = preview
                ? new ItemStack[]{sampleBoots, sampleLegs, sampleChest, sampleHelmet}
                : p.inventory.armorInventory; // index 0 = boots ... 3 = helmet
        for (int row = 0; row < 4; row++) {
            ItemStack s = pieces[3 - row]; // helmet first
            int y = -28 + row * 14;
            panel(-27, y, 27, y + 13, PANEL);
            if (s == null) {
                fr.drawStringWithShadow("--", -9, y + 3, 0x777777);
                continue;
            }
            int max = s.getMaxDamage();
            int pct = max > 0 ? Math.max(0, (max - s.getItemDamage()) * 100 / max) : 100;
            icon(s, -25, y - 1, 0.75f);
            fr.drawStringWithShadow(pct + "%", -9, y + 3, percentColor(pct));
        }
    }

    // ------------------------------------------------------------------ 6: held item card

    private static void itemCard(EntityPlayer p, FontRenderer fr, boolean preview) {
        ItemStack s = p.getHeldItem();
        if (preview && s == null) {
            if (sampleTool == null) sampleTool = new ItemStack(Items.diamond_pickaxe);
            s = sampleTool;
        }
        if (s == null) return;

        panel(-56, -15, 56, 15, PANEL);
        icon(s, -52, -8, 1f);
        String name = fr.trimStringToWidth(s.getDisplayName(), 78);
        fr.drawStringWithShadow(name, -32, -11, 0xFFFFFF);

        int max = s.getMaxDamage();
        if (max > 0) {
            int cur = max - s.getItemDamage();
            float frac = Math.max(0f, Math.min(1f, cur / (float) max));
            fr.drawStringWithShadow(cur + " / " + max, -32, -1, 0xBBBBBB);
            Gui.drawRect(-32, 10, 52, 12, 0xAA000000);
            int color = java.awt.Color.HSBtoRGB(frac * 0.33f, 0.85f, 1f) | 0xFF000000;
            Gui.drawRect(-32, 10, -32 + Math.round(84 * frac), 12, color);
        } else {
            fr.drawStringWithShadow("x" + s.stackSize, -32, -1, 0xBBBBBB);
        }
    }

    // ------------------------------------------------------------------ 7: movement status

    private static void status(EntityPlayer p, FontRenderer fr, boolean preview) {
        String s = preview ? "Sprint" : p.capabilities.isFlying ? "Flying"
                : p.isSneaking() ? "Sneak" : p.isSprinting() ? "Sprint" : null;
        if (s == null) return;
        int w = fr.getStringWidth(s) + 8;
        panel(-w / 2, -6, w / 2, 6, PANEL);
        fr.drawStringWithShadow(s, -w / 2 + 4, -4, 0xFFFFFF);
    }
}
