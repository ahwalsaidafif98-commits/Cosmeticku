package id.audiora;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemBow;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

/** Hotbar / tool-select sounds, bow charge, inventory open-close and item click sounds. */
public class ItemHandler {
    private EntityPlayer lastPlayer;
    private int lastSlot = -1;
    private ItemStack lastHeld;
    private boolean wasUsing;
    private boolean wasContainer;
    private ItemStack lastCursor;
    private int lastCursorSize;

    @SubscribeEvent
    public void onTick(TickEvent.ClientTickEvent e) {
        if (e.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getMinecraft();
        EntityPlayer p = mc.thePlayer;
        if (p == null || mc.theWorld == null) {
            lastPlayer = null;
            return;
        }
        boolean first = p != lastPlayer;
        lastPlayer = p;
        boolean on = AudioraConfig.I.masterEnabled;

        // hotbar / select
        int slot = p.inventory.currentItem;
        ItemStack held = p.getHeldItem();
        if (!first && on && slot != lastSlot) {
            AudioraSounds.play("hotbar_scroll", 0.5f, 0.05f);
            String sel = AudioraSounds.selectSound(held);
            if (sel != null) AudioraSounds.play(sel, 0.8f, 0.05f);
        }
        lastSlot = slot;
        lastHeld = held;

        // bow charge starts
        boolean using = p.isUsingItem() && held != null && held.getItem() instanceof ItemBow;
        if (!first && on && using && !wasUsing) {
            AudioraSounds.play(AudioraSounds.first("use.bow.charge"), 0.8f, 0.04f);
        }
        wasUsing = using;

        // inventory
        boolean container = mc.currentScreen instanceof GuiContainer;
        if (!first && on) {
            if (container && !wasContainer) AudioraSounds.play("inv_open", 0.7f, 0.03f);
            else if (!container && wasContainer) AudioraSounds.play("inv_close", 0.7f, 0.03f);
        }
        wasContainer = container;

        // picking up / putting down items with the cursor
        ItemStack cursor = p.inventory.getItemStack();
        int size = cursor == null ? 0 : cursor.stackSize;
        boolean changed = cursor != lastCursor || size != lastCursorSize;
        if (!first && on && container && changed) {
            AudioraSounds.play("item_click", 0.6f, 0.06f);
        }
        lastCursor = cursor;
        lastCursorSize = size;
    }
}
