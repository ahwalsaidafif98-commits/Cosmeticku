package com.vcraftclassic;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.entity.Entity;
import org.lwjgl.opengl.GL11;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

/** Efek saat memukul: 0 = Anime, 1 = Pixel, 2 = Cartoon. Digambar sebagai billboard di dunia. */
public class HitFx {
    public static final String[] STYLES = {"Anime", "Pixel", "Cartoon"};
    private static final String[] WORDS = {"POW!", "BAM!", "WHAM!", "BOOM!", "ZAP!"};
    private static final int[] LIFE = {550, 700, 750};
    private static final float[][] PALETTE = {{1f, 1f, 1f}, {1f, 0.25f, 0.25f}, {1f, 0.82f, 0.2f}, {0.25f, 0.75f, 1f}};

    private static class Fx {
        long start;
        double x, y, z;
        float size;
        int style;
        long seed;
        String word;
    }

    private static final List<Fx> list = new ArrayList<Fx>();

    public static void spawn(Entity e) {
        if (!Config.d.hitParticles || e == null) return;
        Fx f = new Fx();
        f.start = System.currentTimeMillis();
        f.x = e.posX;
        f.y = e.posY + e.height * 0.65;
        f.z = e.posZ;
        f.size = (float) Math.max(0.6, Math.min(2.0, Math.max(e.width, e.height * 0.6)));
        f.style = Math.max(0, Math.min(2, Config.d.hitStyle));
        Random r = new Random();
        f.seed = r.nextLong();
        f.word = WORDS[r.nextInt(WORDS.length)];
        list.add(f);
        if (list.size() > 24) list.remove(0);
    }

    public static void render(float pt) {
        if (list.isEmpty()) return;
        Minecraft mc = Minecraft.getMinecraft();
        Entity v = mc.getRenderViewEntity();
        if (v == null) return;
        double vx = v.lastTickPosX + (v.posX - v.lastTickPosX) * pt;
        double vy = v.lastTickPosY + (v.posY - v.lastTickPosY) * pt;
        double vz = v.lastTickPosZ + (v.posZ - v.lastTickPosZ) * pt;
        RenderManager rm = mc.getRenderManager();
        long now = System.currentTimeMillis();

        GlStateManager.pushMatrix();
        GlStateManager.disableLighting();
        GlStateManager.disableTexture2D();
        GlStateManager.enableBlend();
        GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
        GlStateManager.disableDepth();
        GlStateManager.disableCull();

        for (Iterator<Fx> it = list.iterator(); it.hasNext(); ) {
            Fx f = it.next();
            long age = now - f.start;
            if (age > LIFE[f.style]) {
                it.remove();
                continue;
            }
            float t = age / (float) LIFE[f.style];
            GlStateManager.pushMatrix();
            GlStateManager.translate(f.x - vx, f.y - vy, f.z - vz);
            GlStateManager.rotate(-rm.playerViewY, 0f, 1f, 0f);
            GlStateManager.rotate(rm.playerViewX, 1f, 0f, 0f);
            GlStateManager.scale(-1f, 1f, 1f); // +x = kanan layar, +y = atas
            switch (f.style) {
                case 0: anime(f, t); break;
                case 1: pixel(f, t); break;
                default: cartoon(f, t, mc); break;
            }
            GlStateManager.popMatrix();
        }

        GlStateManager.enableTexture2D();
        GlStateManager.enableDepth();
        GlStateManager.enableCull();
        GlStateManager.color(1f, 1f, 1f, 1f);
        GlStateManager.popMatrix();
    }

    // ------------------------------------------------------------ helpers
    private static WorldRenderer begin() {
        WorldRenderer wr = Tessellator.getInstance().getWorldRenderer();
        wr.begin(GL11.GL_TRIANGLES, DefaultVertexFormats.POSITION_COLOR);
        return wr;
    }

    private static void end() {
        Tessellator.getInstance().draw();
    }

    private static void tri(WorldRenderer wr, float x1, float y1, float x2, float y2, float x3, float y3,
                            float r, float g, float b, float a) {
        wr.pos(x1, y1, 0).color(r, g, b, a).endVertex();
        wr.pos(x2, y2, 0).color(r, g, b, a).endVertex();
        wr.pos(x3, y3, 0).color(r, g, b, a).endVertex();
    }

    private static void square(WorldRenderer wr, float cx, float cy, float h, float r, float g, float b, float a) {
        tri(wr, cx - h, cy - h, cx + h, cy - h, cx + h, cy + h, r, g, b, a);
        tri(wr, cx - h, cy - h, cx + h, cy + h, cx - h, cy + h, r, g, b, a);
    }

    private static void diamond(WorldRenderer wr, float cx, float cy, float hx, float hy,
                                float r, float g, float b, float a) {
        tri(wr, cx - hx, cy, cx, cy + hy, cx + hx, cy, r, g, b, a);
        tri(wr, cx - hx, cy, cx + hx, cy, cx, cy - hy, r, g, b, a);
    }

    private static void star4(WorldRenderer wr, float cx, float cy, float rad,
                              float r, float g, float b, float a) {
        diamond(wr, cx, cy, rad * 0.28f, rad, r, g, b, a);
        diamond(wr, cx, cy, rad, rad * 0.28f, r, g, b, a);
    }

    /** Garis runcing dari (ax,ay) ke (bx,by) dengan lebar maksimum w di tengah. */
    private static void slash(WorldRenderer wr, float ax, float ay, float bx, float by, float w,
                              float r, float g, float b, float a) {
        float mx = (ax + bx) / 2f, my = (ay + by) / 2f;
        float dx = bx - ax, dy = by - ay;
        float len = (float) Math.sqrt(dx * dx + dy * dy);
        if (len < 1e-4f) return;
        float nx = -dy / len * w, ny = dx / len * w;
        tri(wr, ax, ay, mx + nx, my + ny, bx, by, r, g, b, a);
        tri(wr, ax, ay, bx, by, mx - nx, my - ny, r, g, b, a);
    }

    // ------------------------------------------------------------ Anime
    private static void anime(Fx f, float t) {
        float s = f.size;
        float e = 1f - (1f - t) * (1f - t);
        float a = 1f - t;
        WorldRenderer wr = begin();

        // sinar radial
        int rays = 14;
        for (int i = 0; i < rays; i++) {
            float ang = (float) (i * Math.PI * 2.0 / rays + 0.3);
            boolean big = i % 2 == 0;
            float len = (big ? 1.1f : 0.65f) * s * (0.35f + 0.65f * e);
            float w = 0.07f * s * (1f - t * 0.5f);
            float in = 0.12f * s * e;
            float c = (float) Math.cos(ang), sn = (float) Math.sin(ang);
            float px = -sn * w, py = c * w;
            float[] col = i % 3 == 0 ? new float[]{1f, 1f, 1f} : i % 3 == 1 ? new float[]{1f, 0.55f, 0.85f}
                    : new float[]{0.5f, 0.9f, 1f};
            tri(wr, c * in + px, sn * in + py, c * in - px, sn * in - py, c * len, sn * len,
                    col[0], col[1], col[2], a);
        }

        // dua garis tebasan menyilang
        float sl = 1.3f * s * Math.min(1f, t * 4f + 0.15f);
        float w = 0.07f * s * (1f - t);
        slash(wr, -sl, -0.55f * sl, sl, 0.55f * sl, w, 1f, 1f, 1f, a);
        slash(wr, -sl * 0.9f, 0.7f * sl, sl * 0.9f, -0.7f * sl, w * 0.8f, 1f, 0.45f, 0.75f, a);

        // kilatan tengah
        float cr = 0.28f * s * (1f - t);
        int seg = 10;
        for (int i = 0; i < seg; i++) {
            float a1 = (float) (i * Math.PI * 2.0 / seg), a2 = (float) ((i + 1) * Math.PI * 2.0 / seg);
            tri(wr, 0, 0, (float) Math.cos(a1) * cr, (float) Math.sin(a1) * cr,
                    (float) Math.cos(a2) * cr, (float) Math.sin(a2) * cr, 1f, 1f, 1f, a);
        }

        // kilau bintang
        Random rnd = new Random(f.seed);
        for (int i = 0; i < 6; i++) {
            float ang = rnd.nextFloat() * 6.2832f;
            float rad = (0.5f + rnd.nextFloat() * 0.6f) * s * e;
            float sz = (0.08f + rnd.nextFloat() * 0.08f) * s * (1f - t);
            boolean warm = rnd.nextBoolean();
            star4(wr, (float) Math.cos(ang) * rad, (float) Math.sin(ang) * rad, sz,
                    1f, warm ? 0.95f : 1f, warm ? 0.5f : 1f, a);
        }
        end();
    }

    // ------------------------------------------------------------ Pixel
    private static void pixel(Fx f, float t) {
        float s = f.size;
        float e = 1f - (1f - t) * (1f - t);
        float px = 0.045f * s;
        float a = t < 0.65f ? 1f : (1f - t) / 0.35f;
        WorldRenderer wr = begin();
        Random rnd = new Random(f.seed);
        for (int i = 0; i < 18; i++) {
            float ang = rnd.nextFloat() * 6.2832f;
            float spd = (0.5f + rnd.nextFloat() * 0.9f) * s;
            float[] c = PALETTE[rnd.nextInt(PALETTE.length)];
            float x = (float) Math.cos(ang) * spd * e;
            float y = (float) Math.sin(ang) * spd * e - 0.5f * s * t * t;
            x = Math.round(x / (px * 2f)) * px * 2f; // kunci ke grid agar terlihat kotak-kotak
            y = Math.round(y / (px * 2f)) * px * 2f;
            square(wr, x, y, px, c[0], c[1], c[2], a);
        }
        if (t < 0.35f) {
            float ca = 1f - t / 0.35f;
            float u = px * 2f;
            square(wr, 0, 0, px * 1.4f, 1f, 1f, 1f, ca);
            square(wr, u * 1.6f, 0, px, 1f, 1f, 1f, ca);
            square(wr, -u * 1.6f, 0, px, 1f, 1f, 1f, ca);
            square(wr, 0, u * 1.6f, px, 1f, 1f, 1f, ca);
            square(wr, 0, -u * 1.6f, px, 1f, 1f, 1f, ca);
        }
        end();
    }

    // ------------------------------------------------------------ Cartoon
    private static void star(WorldRenderer wr, float outer, float inner, int spikes,
                             float r, float g, float b, float a) {
        int n = spikes * 2;
        for (int i = 0; i < n; i++) {
            float a1 = (float) (i * Math.PI * 2.0 / n), a2 = (float) ((i + 1) * Math.PI * 2.0 / n);
            float r1 = i % 2 == 0 ? outer : inner, r2 = (i + 1) % 2 == 0 ? outer : inner;
            tri(wr, 0, 0, (float) Math.cos(a1) * r1, (float) Math.sin(a1) * r1,
                    (float) Math.cos(a2) * r2, (float) Math.sin(a2) * r2, r, g, b, a);
        }
    }

    private static void cartoon(Fx f, float t, Minecraft mc) {
        float s = f.size;
        float pop = t < 0.18f ? (t / 0.18f) * 1.25f : 1.25f - Math.min(0.25f, (t - 0.18f) * 0.4f);
        float sc = pop * s;
        float a = t > 0.7f ? (1f - t) / 0.3f : 1f;
        GlStateManager.rotate(-12f, 0f, 0f, 1f);

        WorldRenderer wr = begin();
        star(wr, 0.78f * sc, 0.47f * sc, 10, 0f, 0f, 0f, a);          // garis tepi hitam
        star(wr, 0.66f * sc, 0.40f * sc, 10, 1f, 0.88f, 0.1f, a);      // kuning
        star(wr, 0.46f * sc, 0.28f * sc, 10, 1f, 0.55f, 0.1f, a);      // oranye tengah
        end();

        int ia = (int) (a * 255f);
        if (ia < 8) return;
        GlStateManager.enableTexture2D();
        GlStateManager.pushMatrix();
        float ts = 0.028f * sc;
        GlStateManager.scale(ts, -ts, ts);
        int w = mc.fontRendererObj.getStringWidth(f.word);
        int x = -w / 2, y = -4;
        int black = (ia << 24);
        mc.fontRendererObj.drawString(f.word, x + 1, y, black);
        mc.fontRendererObj.drawString(f.word, x - 1, y, black);
        mc.fontRendererObj.drawString(f.word, x, y + 1, black);
        mc.fontRendererObj.drawString(f.word, x, y - 1, black);
        mc.fontRendererObj.drawString(f.word, x, y, (ia << 24) | 0xE81818);
        GlStateManager.popMatrix();
        GlStateManager.disableTexture2D();
    }
}
