package id.audiora;

import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

import java.util.Random;

/** Biome / time-of-day / altitude ambience: forest birds, night crickets, high-altitude wind. */
public class AmbienceHandler {
    private static final String[] KINDS = {"birds_forest", "crickets_night", "open_air_wind"};

    private final AmbienceSound[] current = new AmbienceSound[KINDS.length];
    private final int[] cooldown = new int[KINDS.length];
    private final Random rng = new Random();
    private int tick;

    @SubscribeEvent
    public void onTick(TickEvent.ClientTickEvent e) {
        if (e.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getMinecraft();
        EntityPlayer p = mc.thePlayer;
        World w = mc.theWorld;
        AudioraConfig cfg = AudioraConfig.I;

        if (p == null || w == null || !cfg.masterEnabled || !cfg.categoryEnabled[AudioCategory.AMBIENT]) {
            for (int i = 0; i < current.length; i++) current[i] = null;
            return;
        }
        for (int i = 0; i < cooldown.length; i++) if (cooldown[i] > 0) cooldown[i]--;
        if (++tick % 20 != 0) return;

        BlockPos pos = new BlockPos(p.posX, p.posY, p.posZ);
        String biome = w.getBiomeGenForCoords(pos).biomeName.toLowerCase();
        long t = w.getWorldTime() % 24000L;
        boolean sky = w.canSeeSky(pos);
        boolean raining = w.isRaining();
        boolean day = t < 12000L;
        boolean night = t > 13500L && t < 22500L;

        boolean forest = biome.contains("forest") || biome.contains("jungle") || biome.contains("taiga")
                || biome.contains("roofed") || biome.contains("birch");
        boolean barren = biome.contains("desert") || biome.contains("ocean") || biome.contains("ice")
                || biome.contains("mesa") || biome.contains("river") || biome.contains("beach");
        boolean high = p.posY > 105 || (biome.contains("extreme hills") && p.posY > 85);

        boolean[] want = {
                forest && day && sky && !raining,
                night && sky && !raining && !barren,
                high && sky
        };

        for (int i = 0; i < KINDS.length; i++) {
            AmbienceSound s = current[i];
            if (s != null && (s.isDonePlaying() || !mc.getSoundHandler().isSoundPlaying(s))) {
                // finished (or faded out): allow the next one after a pause
                if (s.isDonePlaying() || s.isFadingOut()) cooldown[i] = 300 + rng.nextInt(600);
                else cooldown[i] = 200 + rng.nextInt(400);
                current[i] = null;
                s = null;
            }
            if (want[i]) {
                if (s == null && cooldown[i] <= 0 && AudioraSounds.has(KINDS[i])) {
                    s = new AmbienceSound(KINDS[i]);
                    current[i] = s;
                    mc.getSoundHandler().playSound(s);
                }
            } else if (s != null && !s.isFadingOut()) {
                s.fadeOut();
            }
        }
    }
}
