package id.audiora;

import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.ITickableSound;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.ResourceLocation;

/** A looping-free ambience track whose volume fades in and out smoothly. */
public class AmbienceSound implements ITickableSound {
    private final ResourceLocation location;
    // Must start above zero: the sound system skips sounds whose volume is exactly 0 when they start.
    private float fade = 0.05f;
    private float fadeTarget = 1f;
    private boolean done = false;

    public AmbienceSound(String key) {
        this.location = new ResourceLocation(Audiora.MODID, key);
    }

    public void fadeOut() {
        fadeTarget = 0f;
    }

    public boolean isFadingOut() {
        return fadeTarget == 0f;
    }

    @Override
    public void update() {
        if (fade < fadeTarget) fade = Math.min(fadeTarget, fade + 0.01f);   // ~5 s fade in
        else if (fade > fadeTarget) fade = Math.max(fadeTarget, fade - 0.02f); // ~2.5 s fade out
        if (fadeTarget == 0f && fade <= 0f) done = true;
        AudioraConfig c = AudioraConfig.I;
        if (!c.masterEnabled || !c.categoryEnabled[AudioCategory.AMBIENT]) done = true;
    }

    @Override public boolean isDonePlaying() { return done; }
    @Override public ResourceLocation getSoundLocation() { return location; }
    @Override public boolean canRepeat() { return false; }
    @Override public int getRepeatDelay() { return 0; }

    @Override
    public float getVolume() {
        return 0.8f * fade * AudioraConfig.I.scale(AudioCategory.AMBIENT);
    }

    @Override public float getPitch() { return 1f; }

    private EntityPlayer player() { return Minecraft.getMinecraft().thePlayer; }
    @Override public float getXPosF() { EntityPlayer p = player(); return p == null ? 0f : (float) p.posX; }
    @Override public float getYPosF() { EntityPlayer p = player(); return p == null ? 0f : (float) p.posY; }
    @Override public float getZPosF() { EntityPlayer p = player(); return p == null ? 0f : (float) p.posZ; }
    @Override public AttenuationType getAttenuationType() { return AttenuationType.NONE; }
}
