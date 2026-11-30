package id.audiora;

import net.minecraft.client.audio.ISound;
import net.minecraft.util.ResourceLocation;

/** Wraps a sound and multiplies its volume (used for the per-category volume sliders). */
public class ScaledSound implements ISound {
    private final ISound base;
    private final float scale;

    public ScaledSound(ISound base, float scale) {
        this.base = base;
        this.scale = scale;
    }

    @Override public ResourceLocation getSoundLocation() { return base.getSoundLocation(); }
    @Override public boolean canRepeat() { return base.canRepeat(); }
    @Override public int getRepeatDelay() { return base.getRepeatDelay(); }
    @Override public float getVolume() { return base.getVolume() * scale; }
    @Override public float getPitch() { return base.getPitch(); }
    @Override public float getXPosF() { return base.getXPosF(); }
    @Override public float getYPosF() { return base.getYPosF(); }
    @Override public float getZPosF() { return base.getZPosF(); }
    @Override public AttenuationType getAttenuationType() { return base.getAttenuationType(); }
}
