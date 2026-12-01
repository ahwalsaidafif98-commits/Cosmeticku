package com.soundify.reborn;

import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.util.ResourceLocation;

public final class Snd {
    private Snd() {}

    /** Plays a Soundify event (assets/soundify-reborn/sounds.json) at the player. */
    public static void play(String group, String event, float volume) {
        if (!SoundConfig.enabled(group)) return;
        Minecraft mc = Minecraft.getMinecraft();
        EntityPlayerSP p = mc.thePlayer;
        if (p == null || mc.theWorld == null) return;
        float v = volume * SoundConfig.master;
        if (v <= 0.001F) return;
        mc.getSoundHandler().playSound(new PositionedSoundRecord(new ResourceLocation("soundify-reborn", event),
                v, 1.0F, (float) p.posX, (float) p.posY, (float) p.posZ));
    }

    public static void play(String group, String event) {
        play(group, event, 1.0F);
    }
}
