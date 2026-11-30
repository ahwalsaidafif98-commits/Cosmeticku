package id.audiora;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.EnumParticleTypes;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import org.lwjgl.opengl.GL11;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

/**
 * Particles when you hit something. Everything here is drawn by Audiora itself
 * (vanilla particle types + a procedurally drawn impact flash); no external textures.
 *
 * Styles (AudioraConfig.hitEffect): 0 Off, 1 Sparks, 2 Explosive, 3 Anime.
 */
public class HitEffects {
    public static final String[] STYLE_NAMES = {"Off", "Sparks", "Explosive", "Anime"};
    private static final int LIFE = 9; // ticks an anime flash lives

    private static class Flash {
        final double x, y, z;
        final boolean crit;
        final long seed;
        int age;
        Flash(double x, double y, double z, boolean crit, long seed) {
            this.x = x; this.y = y; this.z = z; this.crit = crit; this.seed = seed;
        }
    }

    private static final List<Flash> flashes = new ArrayList<Flash>();
    private static final Random RNG = new Random();

    /** Called from CombatHandler when the local player lands a hit. */
    public static void spawn(Minecraft mc, EntityPlayer p, EntityLivingBase target, boolean crit, boolean knockback) {
        AudioraConfig cfg = AudioraConfig.I;
        int style = cfg.hitEffect;
        if (!cfg.masterEnabled || style <= 0 || mc.theWorld == null) return;

        // Put the effect on the side of the target that faces the player, around chest height.
        double dx = p.posX - target.posX, dz = p.posZ - target.posZ;
        double len = Math.max(0.001, Math.sqrt(dx * dx + dz * dz));
        double x = target.posX + dx / len * target.width * 0.5;
        double y = target.posY + target.height * 0.6;
        double z = target.posZ + dz / len * target.width * 0.5;

        switch (style) {
            case 1: sparks(mc, x, y, z, crit ? 18 : 8, EnumParticleTypes.CRIT, 0.35); break;
            case 2: explosive(mc, x, y, z, crit); break;
            default: anime(mc, x, y, z, crit); break;
        }
    }

    private static void burst(Minecraft mc, EnumParticleTypes type, double x, double y, double z, int n, double speed) {
        for (int i = 0; i < n; i++) {
            double vx = RNG.nextGaussian(), vy = RNG.nextGaussian(), vz = RNG.nextGaussian();
            double l = Math.max(0.001, Math.sqrt(vx * vx + vy * vy + vz * vz));
            double s = speed * (0.5 + RNG.nextDouble() * 0.7) / l;
            mc.theWorld.spawnParticle(type, x, y, z, vx * s, vy * s, vz * s);
        }
    }

    private static void sparks(Minecraft mc, double x, double y, double z, int n, EnumParticleTypes t, double speed) {
        burst(mc, t, x, y, z, n, speed);
    }

    private static void explosive(Minecraft mc, double x, double y, double z, boolean crit) {
        mc.theWorld.spawnParticle(crit ? EnumParticleTypes.EXPLOSION_LARGE : EnumParticleTypes.EXPLOSION_NORMAL,
                x, y, z, 0.0, 0.0, 0.0);
        burst(mc, EnumParticleTypes.FIREWORKS_SPARK, x, y, z, crit ? 24 : 12, 0.5);
        burst(mc, EnumParticleTypes.EXPLOSION_NORMAL, x, y, z, crit ? 6 : 3, 0.18);
        burst(mc, EnumParticleTypes.SMOKE_NORMAL, x, y, z, 4, 0.08);
    }

    private static void anime(Minecraft mc, double x, double y, double z, boolean crit) {
        flashes.add(new Flash(x, y, z, crit, RNG.nextLong()));
        burst(mc, EnumParticleTypes.CRIT_MAGIC, x, y, z, crit ? 14 : 6, 0.45);
        burst(mc, EnumParticleTypes.FIREWORKS_SPARK, x, y, z, crit ? 8 : 3, 0.35);
    }

    @SubscribeEvent
    public void onTick(TickEvent.ClientTickEvent e) {
        if (e.phase != TickEvent.Phase.END) return;
        for (Iterator<Flash> it = flashes.iterator(); it.hasNext(); ) {
            if (++it.next().age > LIFE) it.remove();
        }
        if (Minecraft.getMinecraft().theWorld == null) flashes.clear();
    }

    // ------------------------------------------------------------------ anime impact flash

    @SubscribeEvent
    public void onWorld(RenderWorldLastEvent e) {
        Minecraft mc = Minecraft.getMinecraft();
        if (flashes.isEmpty() || AudioraConfig.I.hitEffect != 3) return;
        Entity v = mc.getRenderViewEntity();
        if (v == null) return;
        float pt = e.partialTicks;
        double vx = v.lastTickPosX + (v.posX - v.lastTickPosX) * pt;
        double vy = v.lastTickPosY + (v.posY - v.lastTickPosY) * pt;
        double vz = v.lastTickPosZ + (v.posZ - v.lastTickPosZ) * pt;
        RenderManager rm = mc.getRenderManager();

        GlStateManager.pushMatrix();
        GlStateManager.disableTexture2D();
        GlStateManager.disableLighting();
        GlStateManager.disableDepth();
        GlStateManager.disableCull();
        GlStateManager.enableBlend();
        GlStateManager.tryBlendFuncSeparate(770, 1, 1, 0); // additive-ish glow

        for (Flash f : flashes) {
            float t = Math.min(1f, (f.age + pt) / LIFE);
            float grow = 1f - (1f - t) * (1f - t) * (1f - t); // ease-out
            float alpha = 1f - t * t;
            float base = (f.crit ? 0.85f : 0.55f) * (0.35f + 0.65f * grow);

            GlStateManager.pushMatrix();
            GlStateManager.translate(f.x - vx, f.y - vy, f.z - vz);
            GlStateManager.rotate(-rm.playerViewY, 0f, 1f, 0f);
            GlStateManager.rotate(rm.playerViewX, 1f, 0f, 0f);
            Random r = new Random(f.seed);
            GlStateManager.rotate(r.nextFloat() * 360f, 0f, 0f, 1f);
            drawImpact(r, base, alpha, f.crit);
            GlStateManager.popMatrix();
        }

        GlStateManager.disableBlend();
        GlStateManager.enableCull();
        GlStateManager.enableDepth();
        GlStateManager.enableTexture2D();
        GlStateManager.enableLighting();
        GlStateManager.color(1f, 1f, 1f, 1f);
        GlStateManager.popMatrix();
    }

    private static void drawImpact(Random r, float size, float alpha, boolean crit) {
        Tessellator tess = Tessellator.getInstance();
        WorldRenderer wr = tess.getWorldRenderer();

        // spiky star: outer glow (red for crit, yellow otherwise), then a white core
        int spikes = crit ? 10 : 8;
        star(tess, wr, spikes, size, size * 0.38f, crit ? 1f : 1f, crit ? 0.25f : 0.8f, crit ? 0.1f : 0.1f, alpha * 0.85f);
        star(tess, wr, spikes, size * 0.62f, size * 0.26f, 1f, 1f, 1f, alpha);

        // radial speed lines
        int lines = crit ? 16 : 10;
        wr.begin(GL11.GL_TRIANGLES, DefaultVertexFormats.POSITION_COLOR);
        for (int i = 0; i < lines; i++) {
            double a = r.nextDouble() * Math.PI * 2;
            float r0 = size * (0.7f + r.nextFloat() * 0.3f);
            float r1 = r0 + size * (0.6f + r.nextFloat() * 0.9f);
            float w = size * 0.035f;
            double cx = Math.cos(a), cy = Math.sin(a);
            double px = -cy * w, py = cx * w;
            wr.pos(cx * r0 + px, cy * r0 + py, 0).color(1f, 1f, 1f, alpha * 0.9f).endVertex();
            wr.pos(cx * r0 - px, cy * r0 - py, 0).color(1f, 1f, 1f, alpha * 0.9f).endVertex();
            wr.pos(cx * r1, cy * r1, 0).color(1f, 1f, 1f, 0f).endVertex();
        }
        tess.draw();
    }

    private static void star(Tessellator tess, WorldRenderer wr, int spikes, float outer, float inner,
                             float cr, float cg, float cb, float alpha) {
        wr.begin(GL11.GL_TRIANGLE_FAN, DefaultVertexFormats.POSITION_COLOR);
        wr.pos(0, 0, 0).color(1f, 1f, 1f, alpha).endVertex();
        int pts = spikes * 2;
        for (int i = 0; i <= pts; i++) {
            double a = Math.PI * 2 * i / pts;
            float rad = (i % 2 == 0) ? outer : inner;
            wr.pos(Math.cos(a) * rad, Math.sin(a) * rad, 0).color(cr, cg, cb, alpha * 0.6f).endVertex();
        }
        tess.draw();
    }
}
