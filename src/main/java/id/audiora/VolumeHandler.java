package id.audiora;

import net.minecraft.client.audio.ISound;
import net.minecraft.client.audio.ITickableSound;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.event.sound.PlaySoundEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import java.util.HashMap;
import java.util.Map;

/**
 * Intercepts every sound: swaps a few vanilla sounds for Audiora ones and applies the
 * master / per-category volume and mute settings.
 */
public class VolumeHandler {
    /** vanilla 1.8.9 sound path -> Audiora event */
    private static final Map<String, String> REPLACE = new HashMap<String, String>();
    static {
        REPLACE.put("gui.button.press", "ui_click");
        REPLACE.put("random.pop", "pickup_item");
        REPLACE.put("random.orb", "vanilla.entity.experience_orb.pickup");
        REPLACE.put("random.levelup", "vanilla.entity.player.levelup");
        REPLACE.put("random.bow", "vanilla.entity.arrow.shoot");
        REPLACE.put("random.bowhit", "vanilla.entity.arrow.hit");
    }

    @SubscribeEvent
    public void onPlay(PlaySoundEvent event) {
        AudioraConfig cfg = AudioraConfig.I;
        ISound sound = event.sound;
        if (!cfg.masterEnabled || sound == null) return;
        if (sound instanceof AmbienceSound || sound instanceof ScaledSound) return;

        ResourceLocation rl = sound.getSoundLocation();

        if (cfg.replaceVanilla && rl.getResourceDomain().equals("minecraft")) {
            String key = REPLACE.get(rl.getResourcePath());
            if (key != null && AudioraSounds.has(key)) {
                sound = new PositionedSoundRecord(new ResourceLocation(Audiora.MODID, key),
                        sound.getVolume(), sound.getPitch(),
                        sound.getXPosF(), sound.getYPosF(), sound.getZPosF());
                rl = sound.getSoundLocation();
                event.result = sound;
            }
        }

        int cat = AudioCategory.of(rl);
        if (cat < 0) return;

        float scale = cfg.scale(cat);
        if (!cfg.categoryEnabled[cat] || scale <= 0f) {
            event.result = null; // muted
            return;
        }
        // Tickable sounds (rain, minecart...) manage their own volume; we can only mute them.
        if (scale < 0.999f && !(sound instanceof ITickableSound)) {
            event.result = new ScaledSound(sound, scale);
        }
    }
}
