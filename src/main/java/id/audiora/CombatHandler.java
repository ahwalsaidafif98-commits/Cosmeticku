package id.audiora;

import net.minecraft.client.Minecraft;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.potion.Potion;
import net.minecraft.util.MovingObjectPosition;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

/** Swing + hit sounds, critical detection and the crit combo counter. */
public class CombatHandler {
    public static int combo = 0;
    public static int comboTicks = 0;
    public static int popTicks = 0;
    /** world time of the last critical hit, used to colour damage numbers */
    public static long lastCritTime = -100;

    @SubscribeEvent
    public void onTick(TickEvent.ClientTickEvent e) {
        if (e.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getMinecraft();
        EntityPlayer p = mc.thePlayer;
        if (comboTicks > 0 && --comboTicks == 0) combo = 0;
        if (popTicks > 0) popTicks--;
        if (p == null || mc.theWorld == null || !AudioraConfig.I.masterEnabled) return;

        // A swing started this tick: isSwingInProgress is set and the counter was just bumped to 0.
        if (p.isSwingInProgress && p.swingProgressInt == 0 && !isMining(mc)) {
            AudioraSounds.play(AudioraSounds.swingSound(p.getHeldItem()), 0.8f, 0.06f);
        }
    }

    /** Holding attack on a block is mining, not a weapon swing. */
    private boolean isMining(Minecraft mc) {
        MovingObjectPosition mop = mc.objectMouseOver;
        return mc.gameSettings.keyBindAttack.isKeyDown() && mop != null
                && mop.typeOfHit == MovingObjectPosition.MovingObjectType.BLOCK;
    }

    @SubscribeEvent
    public void onAttack(AttackEntityEvent e) {
        Minecraft mc = Minecraft.getMinecraft();
        AudioraConfig cfg = AudioraConfig.I;
        if (e.entityPlayer != mc.thePlayer || !cfg.masterEnabled) return;
        if (!(e.target instanceof EntityLivingBase)) return;

        EntityPlayer p = e.entityPlayer;
        EntityLivingBase target = (EntityLivingBase) e.target;

        // Same conditions vanilla 1.8.9 uses for a critical hit.
        boolean crit = p.fallDistance > 0.0F && !p.onGround && !p.isOnLadder() && !p.isInWater()
                && !p.isPotionActive(Potion.blindness) && p.ridingEntity == null;
        boolean knockback = p.isSprinting() || EnchantmentHelper.getKnockbackModifier(p) > 0;
        boolean spam = target.hurtResistantTime > 10;

        String kind = crit ? "crit" : knockback ? "knockback" : spam ? "weak" : "strong";
        AudioraSounds.play(AudioraSounds.hitSound(p.getHeldItem(), kind), 0.9f, 0.05f);

        HitEffects.spawn(mc, p, target, crit, knockback);

        if (crit) {
            combo++;
            comboTicks = 50;
            popTicks = 8;
            lastCritTime = mc.theWorld.getTotalWorldTime();
        } else {
            combo = 0;
            comboTicks = 0;
        }
    }
}
