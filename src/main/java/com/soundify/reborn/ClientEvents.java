package com.soundify.reborn;

import java.util.Collection;
import java.util.HashSet;
import java.util.Set;

import org.lwjgl.input.Keyboard;

import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.gui.GuiChat;
import net.minecraft.client.gui.GuiGameOver;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.Item;
import net.minecraft.item.ItemAxe;
import net.minecraft.item.ItemBow;
import net.minecraft.item.ItemEgg;
import net.minecraft.item.ItemEnderPearl;
import net.minecraft.item.ItemExpBottle;
import net.minecraft.item.ItemFishingRod;
import net.minecraft.item.ItemHoe;
import net.minecraft.item.ItemPickaxe;
import net.minecraft.item.ItemPotion;
import net.minecraft.item.ItemShears;
import net.minecraft.item.ItemSnowball;
import net.minecraft.item.ItemSpade;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.StringUtils;
import net.minecraftforge.client.event.ClientChatReceivedEvent;
import net.minecraftforge.client.event.GuiScreenEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

public class ClientEvents {
    private final Minecraft mc = Minecraft.getMinecraft();

    private boolean init;
    private int tick;
    private int lastSlot = -1;
    private boolean lastSwing, lastSneak, lastSprint, lastDrop, lastTab;
    private boolean lastUsingBow;
    private boolean lastHook;
    private int lastLevel;
    private int lastHeartbeat;
    private GuiScreen lastScreen;
    private boolean wasDead;
    private final Set<Integer> activeEffects = new HashSet<Integer>();
    private EntityLivingBase lastTarget;
    private int lastTargetTick;
    private double highestY;
    private boolean lastOnGround = true;

    @SubscribeEvent
    public void onTick(TickEvent.ClientTickEvent e) {
        if (e.phase != TickEvent.Phase.END) return;
        EntityPlayerSP p = mc.thePlayer;
        if (p == null || mc.theWorld == null) {
            init = false;
            return;
        }
        tick++;
        screens();
        if (!init) {
            init = true;
            lastSlot = p.inventory.currentItem;
            lastLevel = p.experienceLevel;
            lastSneak = p.isSneaking();
            lastSprint = p.isSprinting();
            lastOnGround = p.onGround;
            highestY = p.posY;
            activeEffects.clear();
            for (Object o : p.getActivePotionEffects()) activeEffects.add(Integer.valueOf(((PotionEffect) o).getPotionID()));
            return;
        }
        ItemStack held = p.getHeldItem();
        Item item = held == null ? null : held.getItem();

        // hotbar selection
        if (p.inventory.currentItem != lastSlot) {
            lastSlot = p.inventory.currentItem;
            String ev = selectEvent(item);
            if (ev != null) Snd.play("items", ev, 0.8F);
        }

        // swing
        boolean swing = p.isSwingInProgress;
        if (swing && !lastSwing && mc.currentScreen == null) {
            if (item instanceof ItemSword) Snd.play("combat", "sword_swing", 0.7F);
            else if (item instanceof ItemAxe) Snd.play("combat", "axe_swing", 0.7F);
            else if (item instanceof ItemPickaxe || item instanceof ItemSpade || item instanceof ItemHoe) Snd.play("combat", "tool_swing", 0.6F);
        }
        lastSwing = swing;

        // sneak / sprint
        boolean sneak = p.isSneaking();
        if (sneak != lastSneak) Snd.play("movement", sneak ? "sneak" : "stand", 0.7F);
        lastSneak = sneak;
        boolean sprint = p.isSprinting();
        if (sprint && !lastSprint) Snd.play("movement", "run", 0.6F);
        lastSprint = sprint;

        // landing
        if (p.onGround && !lastOnGround && highestY - p.posY >= 2.0D) {
            String ev = landEvent(p);
            if (ev != null) Snd.play("movement", ev, 0.9F);
        }
        if (p.onGround || p.isInWater()) highestY = p.posY;
        else if (p.posY > highestY) highestY = p.posY;
        lastOnGround = p.onGround;

        // drop key
        boolean drop = mc.gameSettings.keyBindDrop.isKeyDown();
        if (drop && !lastDrop && mc.currentScreen == null && held != null) Snd.play("items", "drop_item", 0.8F);
        lastDrop = drop;

        // tab list
        boolean tab = mc.gameSettings.keyBindPlayerList.isKeyDown();
        if (tab && !lastTab && mc.currentScreen == null) Snd.play("gui", "tab_open", 0.8F);
        lastTab = tab;

        // bow
        boolean usingBow = p.isUsingItem() && item instanceof ItemBow;
        if (usingBow && !lastUsingBow) Snd.play("items", "bow_pull", 0.8F);
        if (!usingBow && lastUsingBow && item instanceof ItemBow && mc.currentScreen == null) Snd.play("items", "bow_shoot", 0.9F);
        lastUsingBow = usingBow;

        // fishing
        boolean hook = p.fishEntity != null;
        if (hook && !lastHook) Snd.play("items", "fishing_hook_entity", 0.8F);
        if (!hook && lastHook) Snd.play("items", "fishing_reel_entity", 0.8F);
        lastHook = hook;

        // experience level
        if (p.experienceLevel > lastLevel) Snd.play("effects", "levelup", 0.9F);
        lastLevel = p.experienceLevel;

        // low health heartbeat
        if (p.getHealth() > 0.0F && p.getHealth() <= 6.0F && tick - lastHeartbeat >= 24) {
            lastHeartbeat = tick;
            Snd.play("effects", "heartbeat", 0.8F);
        }

        // potion effects
        Set<Integer> now = new HashSet<Integer>();
        Collection<?> effects = p.getActivePotionEffects();
        for (Object o : effects) {
            int id = ((PotionEffect) o).getPotionID();
            now.add(Integer.valueOf(id));
            if (!activeEffects.contains(Integer.valueOf(id))) {
                String ev = effectEvent(id);
                if (ev != null) Snd.play("effects", ev, 0.8F);
            }
        }
        activeEffects.clear();
        activeEffects.addAll(now);

        // kill confirmation for our last hit
        if (lastTarget != null) {
            if (lastTarget.isDead || lastTarget.getHealth() <= 0.0F) {
                Snd.play("combat", "kill", 0.9F);
                lastTarget = null;
            } else if (tick - lastTargetTick > 40) {
                lastTarget = null;
            }
        }
    }

    private void screens() {
        GuiScreen cur = mc.currentScreen;
        if (cur == lastScreen) return;
        if (lastScreen instanceof GuiChat) Snd.play("gui", "chatclose", 0.8F);
        else if (lastScreen instanceof GuiContainer) Snd.play("gui", "inventory_close", 0.8F);
        if (cur instanceof GuiChat) Snd.play("gui", "chatopen", 0.8F);
        else if (cur instanceof GuiContainer) Snd.play("gui", "inventory_open", 0.8F);
        if (cur instanceof GuiGameOver) {
            wasDead = true;
            Snd.play("bedwars", "player_died", 0.9F);
        } else if (lastScreen instanceof GuiGameOver && wasDead) {
            wasDead = false;
            Snd.play("effects", "revive", 0.9F);
        }
        lastScreen = cur;
    }

    private static String selectEvent(Item item) {
        if (item == null) return "default_select";
        if (item instanceof ItemSword) return "sword_select";
        if (item instanceof ItemAxe || item instanceof ItemPickaxe || item instanceof ItemSpade) return "metal_tool_select";
        if (item instanceof ItemHoe) return "wooden_tool_select";
        if (item instanceof ItemBow) return "bow_select";
        if (item instanceof ItemShears) return "shear_select";
        if (item instanceof ItemFishingRod) return "fishing_rod_select";
        if (item instanceof ItemEnderPearl) return "pearl_select";
        if (item instanceof ItemPotion) return "potion_select";
        return "default_select";
    }

    private String landEvent(EntityPlayerSP p) {
        net.minecraft.util.BlockPos pos = new net.minecraft.util.BlockPos(p.posX, p.getEntityBoundingBox().minY - 0.2D, p.posZ);
        net.minecraft.block.material.Material m = mc.theWorld.getBlockState(pos).getBlock().getMaterial();
        if (m == net.minecraft.block.material.Material.rock || m == net.minecraft.block.material.Material.iron) return "stone_fall";
        if (m == net.minecraft.block.material.Material.wood) return "wood_fall";
        if (m == net.minecraft.block.material.Material.sand) return "sand_fall";
        if (m == net.minecraft.block.material.Material.leaves) return "leaves_fall";
        if (m == net.minecraft.block.material.Material.ground || m == net.minecraft.block.material.Material.grass) return "dirt_fall";
        return null;
    }

    private static String effectEvent(int id) {
        switch (id) {
            case 1: return "speed";
            case 2: return "slowness";
            case 4: return "mining_fatigue";
            case 5: return "strength";
            case 8: return "leaping";
            case 10: return "regen";
            case 11: return "resistance";
            case 12: return "fire_resistance";
            case 13: return "water_breathing";
            case 14: return "invisibility";
            case 16: return "nightvision";
            case 17: return "hunger";
            case 18: return "weakness";
            case 19: return "poison";
            case 22: return "absorption";
            default: return null;
        }
    }

    @SubscribeEvent
    public void onAttack(AttackEntityEvent e) {
        EntityPlayerSP p = mc.thePlayer;
        if (p == null || e.entityPlayer != p || !(e.target instanceof EntityLivingBase)) return;
        ItemStack held = p.getHeldItem();
        Item item = held == null ? null : held.getItem();
        boolean crit = p.fallDistance > 0.0F && !p.onGround && !p.isOnLadder() && !p.isInWater() && p.ridingEntity == null;
        if (crit) Snd.play("combat", "extra_crit", 0.9F);
        if (item instanceof ItemSword) Snd.play("combat", "sword_impact", 0.9F);
        else if (item instanceof ItemAxe) Snd.play("combat", "axe_impact", 0.9F);
        else Snd.play("combat", "tool_impact", 0.8F);
        lastTarget = (EntityLivingBase) e.target;
        lastTargetTick = tick;
    }

    @SubscribeEvent
    public void onInteract(PlayerInteractEvent e) {
        EntityPlayerSP p = mc.thePlayer;
        if (p == null || e.entityPlayer != p) return;
        if (e.action != PlayerInteractEvent.Action.RIGHT_CLICK_AIR && e.action != PlayerInteractEvent.Action.RIGHT_CLICK_BLOCK) return;
        ItemStack held = p.getHeldItem();
        if (held == null) return;
        Item item = held.getItem();
        if (item instanceof ItemEgg) Snd.play("items", "egg_throw", 0.9F);
        else if (item instanceof ItemSnowball) Snd.play("items", "snowball_throw", 0.9F);
        else if (item instanceof ItemExpBottle) Snd.play("items", "xp_bottle_throw", 0.9F);
        else if (item instanceof ItemPotion && ItemPotion.isSplash(held.getMetadata())) Snd.play("items", "splash_potion_throw", 0.9F);
    }

    @SubscribeEvent
    public void onKey(GuiScreenEvent.KeyboardInputEvent.Post e) {
        if (!(e.gui instanceof GuiChat) || !Keyboard.getEventKeyState()) return;
        int key = Keyboard.getEventKey();
        if (key == Keyboard.KEY_BACK || key == Keyboard.KEY_DELETE) Snd.play("gui", "backtype", 0.6F);
        else if (Keyboard.getEventCharacter() >= 32) Snd.play("gui", "type", 0.6F);
    }

    @SubscribeEvent
    public void onMouse(GuiScreenEvent.MouseInputEvent.Post e) {
        if (e.gui instanceof GuiContainer && org.lwjgl.input.Mouse.getEventButtonState()) Snd.play("gui", "swap_slot", 0.7F);
    }

    @SubscribeEvent
    public void onChat(ClientChatReceivedEvent e) {
        if (e.message == null) return;
        String m = StringUtils.stripControlCodes(e.message.getUnformattedText());
        if (m.contains("BED DESTRUCTION")) {
            Snd.play("bedwars", "bed_destroy", 1.0F);
        } else if (m.contains("FINAL KILL")) {
            Snd.play("bedwars", "killstreak_2", 0.9F);
        } else if (m.contains("You have been eliminated") || m.contains("You were eliminated")) {
            Snd.play("bedwars", "you_eliminated", 1.0F);
        } else if (m.contains("TEAM ELIMINATED")) {
            Snd.play("bedwars", "team_eliminated", 1.0F);
        } else if (m.trim().startsWith("VICTORY")) {
            Snd.play("bedwars", "victory", 1.0F);
        } else if (m.trim().startsWith("GAME OVER")) {
            Snd.play("bedwars", "defeat", 1.0F);
        }
    }
}
