package id.audiora;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.renderer.GlStateManager;

import java.io.IOException;
import java.util.function.IntConsumer;

/** Two tabs: per-category volume, and HUD / effects with drag-to-move previews. */
public class SettingsScreen extends GuiScreen {
    private final GuiScreen parent;
    private int tab = 0;
    private int selected = 0;
    private int dragging = -1;
    private int dragDX, dragDY;

    public SettingsScreen(GuiScreen parent) {
        this.parent = parent;
    }

    private static String onOff(boolean b) {
        return b ? "On" : "Off";
    }

    @Override
    public void initGui() {
        buttonList.clear();
        AudioraConfig c = AudioraConfig.I;
        int cx = width / 2;

        buttonList.add(new GuiButton(1, cx - 102, 6, 100, 20, (tab == 0 ? "> " : "") + "Sounds"));
        buttonList.add(new GuiButton(2, cx + 2, 6, 100, 20, (tab == 1 ? "> " : "") + "HUD & Effects"));
        buttonList.add(new GuiButton(3, cx - 102, height - 26, 100, 20, "Done"));
        buttonList.add(new GuiButton(4, cx + 2, height - 26, 100, 20, "Reset all"));

        if (tab == 0) {
            int total = Math.min(width - 20, 420);
            int left = cx - total / 2;
            int y = 34;
            buttonList.add(new GuiButton(10, left, y, 60, 20, "Mod: " + onOff(c.masterEnabled)));
            buttonList.add(new VolumeSlider(11, left + 62, y, total - 62, "Master volume", c.masterVolume,
                    v -> c.masterVolume = v));
            int colW = (total - 6) / 2;
            for (int i = 0; i < AudioraConfig.CATEGORY_NAMES.length; i++) {
                final int idx = i;
                int x0 = left + (i % 2) * (colW + 6);
                int yy = 64 + (i / 2) * 24;
                buttonList.add(new GuiButton(20 + i, x0, yy, 38, 20, onOff(c.categoryEnabled[i])));
                buttonList.add(new VolumeSlider(40 + i, x0 + 40, yy, colW - 40, AudioraConfig.CATEGORY_NAMES[i],
                        c.categoryVolume[i], v -> c.categoryVolume[idx] = v));
            }
        } else {
            int bw = 124;
            int left = cx - (bw * 3 + 8) / 2;
            int y = 34;
            buttonList.add(new GuiButton(70, left, y, bw, 20, "Damage numbers: " + onOff(c.damageNumbers)));
            buttonList.add(new GuiButton(71, left + bw + 4, y, bw, 20, "Material sounds: " + onOff(c.materialSounds)));
            buttonList.add(new GuiButton(72, left + 2 * (bw + 4), y, bw, 20, "Replace vanilla: " + onOff(c.replaceVanilla)));

            y = 58;
            buttonList.add(new GuiButton(73, cx - 140, y, 140, 20, "Hit effect: " + HitEffects.STYLE_NAMES[c.hitEffect]));
            buttonList.add(new GuiButton(74, cx + 4, y, 66, 20, "All HUD on"));
            buttonList.add(new GuiButton(75, cx + 72, y, 66, 20, "All HUD off"));

            // --- one panel that edits the selected HUD element: on/off, size, position
            y = 88;
            final int sel = selected;
            buttonList.add(new GuiButton(76, cx - 150, y, 20, 20, "<"));
            buttonList.add(new GuiButton(77, cx - 128, y, 20, 20, ">"));
            buttonList.add(new GuiButton(78, cx - 104, y, 254 , 20,
                    AudioraConfig.HUD_NAMES[sel] + ": " + (c.hudEnabled[sel] ? "ON" : "OFF")));

            y = 112;
            buttonList.add(new VolumeSlider(83, cx - 150, y, 196, "Size", c.hudScale[sel], 50, 250, "%",
                    v -> c.hudScale[sel] = v));
            buttonList.add(new GuiButton(82, cx + 50, y, 100, 20, "Reset this HUD"));

            y = 136;
            buttonList.add(new VolumeSlider(84, cx - 150, y, 148, "X", Math.round(c.hudX[sel] * 100), 2, 98, "%",
                    v -> c.hudX[sel] = v / 100f));
            buttonList.add(new VolumeSlider(85, cx + 2, y, 148, "Y", Math.round(c.hudY[sel] * 100), 2, 98, "%",
                    v -> c.hudY[sel] = v / 100f));
        }
    }

    @Override
    protected void actionPerformed(GuiButton b) throws IOException {
        AudioraConfig c = AudioraConfig.I;
        int id = b.id;
        if (id == 1) { tab = 0; initGui(); }
        else if (id == 2) { tab = 1; initGui(); }
        else if (id == 3) { mc.displayGuiScreen(parent); }
        else if (id == 4) { AudioraConfig.reset(); initGui(); }
        else if (id == 10) { c.masterEnabled = !c.masterEnabled; initGui(); }
        else if (id >= 20 && id < 28) { c.categoryEnabled[id - 20] = !c.categoryEnabled[id - 20]; initGui(); }
        else if (id == 70) { c.damageNumbers = !c.damageNumbers; initGui(); }
        else if (id == 71) { c.materialSounds = !c.materialSounds; initGui(); }
        else if (id == 72) { c.replaceVanilla = !c.replaceVanilla; initGui(); }
        else if (id == 73) { c.hitEffect = (c.hitEffect + 1) % HitEffects.STYLE_NAMES.length; initGui(); }
        else if (id == 74 || id == 75) {
            for (int i = 0; i < AudioraConfig.HUD_COUNT; i++) c.hudEnabled[i] = (id == 74);
            initGui();
        }
        else if (id == 76) { selected = (selected + AudioraConfig.HUD_COUNT - 1) % AudioraConfig.HUD_COUNT; initGui(); }
        else if (id == 77) { selected = (selected + 1) % AudioraConfig.HUD_COUNT; initGui(); }
        else if (id == 78) { c.hudEnabled[selected] = !c.hudEnabled[selected]; initGui(); }
        else if (id == 82) {
            AudioraConfig d = new AudioraConfig();
            c.hudX[selected] = d.hudX[selected];
            c.hudY[selected] = d.hudY[selected];
            c.hudScale[selected] = d.hudScale[selected];
            initGui();
        }
    }

    // ------------------------------------------------------------------ HUD dragging

    private boolean overButton(int mx, int my) {
        for (Object o : buttonList) {
            GuiButton b = (GuiButton) o;
            if (b.visible && mx >= b.xPosition && mx < b.xPosition + b.width
                    && my >= b.yPosition && my < b.yPosition + b.height) return true;
        }
        return false;
    }

    private int hitBox(int mx, int my) {
        AudioraConfig c = AudioraConfig.I;
        // later elements are drawn on top, so test them first
        for (int i = AudioraConfig.HUD_COUNT - 1; i >= 0; i--) {
            float s = c.hudScale[i] / 100f;
            int cx = Math.round(c.hudX[i] * width), cy = Math.round(c.hudY[i] * height);
            int hw = Math.round(InfoHud.BOX_W[i] * s / 2f), hh = Math.round(InfoHud.BOX_H[i] * s / 2f);
            if (mx >= cx - hw && mx <= cx + hw && my >= cy - hh && my <= cy + hh) return i;
        }
        return -1;
    }

    @Override
    protected void mouseClicked(int mx, int my, int button) throws IOException {
        boolean onBtn = overButton(mx, my);
        super.mouseClicked(mx, my, button);
        if (tab == 1 && button == 0 && !onBtn) {
            int i = hitBox(mx, my);
            if (i >= 0) {
                boolean changed = selected != i;
                selected = i;
                dragging = i;
                AudioraConfig c = AudioraConfig.I;
                dragDX = mx - Math.round(c.hudX[i] * width);
                dragDY = my - Math.round(c.hudY[i] * height);
                if (changed) initGui();
            }
        }
    }

    @Override
    protected void mouseClickMove(int mx, int my, int button, long time) {
        super.mouseClickMove(mx, my, button, time);
        if (dragging >= 0) {
            AudioraConfig c = AudioraConfig.I;
            c.hudX[dragging] = Math.max(0.02f, Math.min(0.98f, (mx - dragDX) / (float) width));
            c.hudY[dragging] = Math.max(0.02f, Math.min(0.98f, (my - dragDY) / (float) height));
        }
    }

    @Override
    protected void mouseReleased(int mx, int my, int state) {
        super.mouseReleased(mx, my, state);
        if (dragging >= 0) {
            dragging = -1;
            initGui(); // refresh the X / Y sliders to the dropped position
        }
    }

    // ------------------------------------------------------------------ drawing

    @Override
    public void drawScreen(int mx, int my, float pt) {
        drawDefaultBackground();
        drawCenteredString(fontRendererObj, "AUDIORA - Sound settings", width / 2, height - 40, 0xFFFFFF);
        if (tab == 1) {
            AudioraConfig c = AudioraConfig.I;
            for (int i = 0; i < AudioraConfig.HUD_COUNT; i++) {
                float s = c.hudScale[i] / 100f;
                int cx = Math.round(c.hudX[i] * width), cy = Math.round(c.hudY[i] * height);
                int hw = Math.round(InfoHud.BOX_W[i] * s / 2f), hh = Math.round(InfoHud.BOX_H[i] * s / 2f);
                int border = (i == selected) ? 0xFFFFFF55 : 0x88FFFFFF;
                Gui.drawRect(cx - hw, cy - hh, cx + hw, cy + hh, c.hudEnabled[i] ? 0x66000000 : 0x33000000);
                Gui.drawRect(cx - hw, cy - hh, cx + hw, cy - hh + 1, border);
                Gui.drawRect(cx - hw, cy + hh - 1, cx + hw, cy + hh, border);
                Gui.drawRect(cx - hw, cy - hh, cx - hw + 1, cy + hh, border);
                Gui.drawRect(cx + hw - 1, cy - hh, cx + hw, cy + hh, border);
                if (c.hudEnabled[i]) InfoHud.draw(i, cx, cy, s, true);
                GlStateManager.pushMatrix();
                GlStateManager.translate(cx, cy + hh + 2, 0);
                GlStateManager.scale(0.75f, 0.75f, 1f);
                String label = AudioraConfig.HUD_NAMES[i] + " (" + c.hudScale[i] + "%)";
                fontRendererObj.drawStringWithShadow(label, -fontRendererObj.getStringWidth(label) / 2f, 0,
                        i == selected ? 0xFFFF55 : 0xBBBBBB);
                GlStateManager.popMatrix();
            }
            drawCenteredString(fontRendererObj, "Drag a box to move it, or click it to edit that HUD above. Sliders give exact size and position.",
                    width / 2, 164, 0xAAAAAA);
        }
        super.drawScreen(mx, my, pt);
    }

    @Override
    public void onGuiClosed() {
        AudioraConfig.save();
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }

    // ------------------------------------------------------------------ slider

    static class VolumeSlider extends GuiButton {
        private final String label;
        private final IntConsumer onChange;
        private final int min, max;
        private final String unit;
        private float value;
        private boolean dragging;

        VolumeSlider(int id, int x, int y, int w, String label, int percent, IntConsumer onChange) {
            this(id, x, y, w, label, percent, 0, 100, "%", onChange);
        }

        /** Slider over [min, max] showing the integer value followed by unit. */
        VolumeSlider(int id, int x, int y, int w, String label, int current, int min, int max, String unit,
                     IntConsumer onChange) {
            super(id, x, y, w, 20, "");
            this.label = label;
            this.onChange = onChange;
            this.min = min;
            this.max = max;
            this.unit = unit;
            this.value = (current - min) / (float) (max - min);
            this.displayString = label + ": " + current + unit;
        }

        private void apply() {
            value = Math.max(0f, Math.min(1f, value));
            int v = min + Math.round(value * (max - min));
            displayString = label + ": " + v + unit;
            onChange.accept(v);
        }

        @Override
        protected int getHoverState(boolean mouseOver) {
            return 0;
        }

        @Override
        protected void mouseDragged(Minecraft mc, int mx, int my) {
            if (!visible) return;
            if (dragging) {
                value = (float) (mx - (xPosition + 4)) / (float) (width - 8);
                apply();
            }
            mc.getTextureManager().bindTexture(buttonTextures);
            GlStateManager.color(1f, 1f, 1f, 1f);
            int kx = xPosition + (int) (value * (width - 8));
            drawTexturedModalRect(kx, yPosition, 0, 66, 4, 20);
            drawTexturedModalRect(kx + 4, yPosition, 196, 66, 4, 20);
        }

        @Override
        public boolean mousePressed(Minecraft mc, int mx, int my) {
            if (super.mousePressed(mc, mx, my)) {
                value = (float) (mx - (xPosition + 4)) / (float) (width - 8);
                apply();
                dragging = true;
                return true;
            }
            return false;
        }

        @Override
        public void mouseReleased(int mx, int my) {
            if (dragging) AudioraSounds.play("ui_click", 0.8f, 0.03f); // audible feedback at the new volume
            dragging = false;
        }
    }
}
