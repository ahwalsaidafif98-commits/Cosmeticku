package com.vcraftclassic;

import com.vcraftclassic.gui.MenuScreen;
import com.vcraftclassic.widget.WidgetManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.util.EnumChatFormatting;
import net.minecraftforge.client.event.ClientChatReceivedEvent;
import net.minecraftforge.client.event.EntityViewRenderEvent;
import net.minecraftforge.client.event.MouseEvent;
import net.minecraftforge.client.event.RenderBlockOverlayEvent;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.client.event.sound.PlaySoundEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.InputEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.common.network.FMLNetworkEvent;

public class ClientEvents {
    private final Minecraft mc = Minecraft.getMinecraft();

    @SubscribeEvent
    public void onTick(TickEvent.ClientTickEvent e) {
        if (e.phase == TickEvent.Phase.START) {
            EntityPlayerSP p = mc.thePlayer;
            if (Config.d.autoSprint && p != null && mc.currentScreen == null
                    && mc.gameSettings.keyBindForward.isKeyDown()
                    && !p.isSneaking() && !p.isUsingItem() && !p.isCollidedHorizontally
                    && p.getFoodStats().getFoodLevel() > 6) {
                p.setSprinting(true);
            }
        } else {
            Trackers.tick();
        }
    }

    @SubscribeEvent
    public void onKey(InputEvent.KeyInputEvent e) {
        if (VCraftClassic.openMenu.isPressed()) mc.displayGuiScreen(new MenuScreen());
        if (VCraftClassic.toggleSprint.isPressed()) {
            Config.d.autoSprint = !Config.d.autoSprint;
            Config.save();
        }
    }

    @SubscribeEvent
    public void onMouse(MouseEvent e) {
        if (e.buttonstate && mc.currentScreen == null) Trackers.click(e.button);
    }

    @SubscribeEvent
    public void onAttack(AttackEntityEvent e) {
        if (e.entityPlayer != mc.thePlayer || !e.entityPlayer.worldObj.isRemote) return;
        Trackers.onAttack(e.target);
        if (e.target != null && e.target.isEntityAlive()) HitFx.spawn(e.target);
    }

    @SubscribeEvent
    public void onChat(ClientChatReceivedEvent e) {
        String t = EnumChatFormatting.getTextWithoutFormattingCodes(e.message.getUnformattedText());
        Trackers.onChat(t, e.type);
    }

    @SubscribeEvent
    public void onConnect(FMLNetworkEvent.ClientConnectedToServerEvent e) {
        Trackers.sessionStart = System.currentTimeMillis();
        Trackers.kills = 0;
        Trackers.resetBeds();
    }

    @SubscribeEvent
    public void onOverlay(RenderGameOverlayEvent.Post e) {
        if (e.type != RenderGameOverlayEvent.ElementType.ALL) return;
        if (Config.d.damageVignette && Trackers.vignette > 0f && !mc.gameSettings.hideGUI) {
            ScaledResolution sr = new ScaledResolution(mc);
            int w = sr.getScaledWidth(), h = sr.getScaledHeight();
            int a = (int) (Trackers.vignette * 110f);
            int edge = (a << 24) | 0xAA0000;
            int clear = 0x00AA0000;
            int bw = w / 6, bh = h / 6;
            VCraftGui g = VCraftGui.INSTANCE;
            g.gradient(0, 0, w, bh, edge, clear);
            g.gradient(0, h - bh, w, h, clear, edge);
        }
        WidgetManager.render(false);
    }

    @SubscribeEvent
    public void onWorldLast(RenderWorldLastEvent e) {
        HitFx.render(e.partialTicks);
    }

    @SubscribeEvent
    public void onFireOverlay(RenderBlockOverlayEvent e) {
        if (Config.d.noFire && e.overlayType == RenderBlockOverlayEvent.OverlayType.FIRE) e.setCanceled(true);
    }

    @SubscribeEvent
    public void onCamera(EntityViewRenderEvent.CameraSetup e) {
        if (!Config.d.cameraShake || Trackers.shake <= 0f) return;
        double t = System.currentTimeMillis() / 40.0;
        e.roll += (float) Math.sin(t) * Trackers.shake * 3f;
        e.pitch += (float) Math.cos(t * 1.3) * Trackers.shake * 1.5f;
        e.yaw += (float) Math.sin(t * 0.7) * Trackers.shake * 1.5f;
    }

    @SubscribeEvent
    public void onSound(PlaySoundEvent e) {
        if (e.sound == null || e.name == null || mc.thePlayer == null) return;
        if (!e.name.equals("random.explode")) return;
        double dx = e.sound.getXPosF() - mc.thePlayer.posX;
        double dy = e.sound.getYPosF() - mc.thePlayer.posY;
        double dz = e.sound.getZPosF() - mc.thePlayer.posZ;
        double dist = Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (dist < 20.0) Trackers.addShake((float) (1.0 - dist / 20.0));
    }
}
