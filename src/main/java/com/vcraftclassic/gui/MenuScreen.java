package com.vcraftclassic.gui;

import com.vcraftclassic.Config;
import com.vcraftclassic.widget.Widget;
import com.vcraftclassic.widget.WidgetManager;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;

import java.io.IOException;

public class MenuScreen extends GuiScreen {
    private static final int COLS = 4;
    private static final int BW = 92;
    private static final int BH = 20;
    private static final int ID_HUD = 100, ID_SPRINT = 101, ID_FIRE = 102, ID_VIG = 103, ID_SHAKE = 104, ID_HIT = 105,
            ID_EDIT = 106, ID_DONE = 107, ID_STYLE = 108, ID_THEME = 109;

    private static String onOff(String label, boolean v) {
        return label + ": " + (v ? "§aON" : "§cOFF");
    }

    @Override
    public void initGui() {
        buttonList.clear();
        int totalW = COLS * BW + (COLS - 1) * 2;
        int x0 = (width - totalW) / 2;
        int y = 28;
        buttonList.add(new GuiButton(ID_HUD, x0, y, BW, BH, onOff("HUD", Config.d.hudEnabled)));
        buttonList.add(new GuiButton(ID_SPRINT, x0 + (BW + 2), y, BW, BH, onOff("Auto Sprint", Config.d.autoSprint)));
        buttonList.add(new GuiButton(ID_FIRE, x0 + (BW + 2) * 2, y, BW, BH, onOff("No Fire", Config.d.noFire)));
        buttonList.add(new GuiButton(ID_VIG, x0 + (BW + 2) * 3, y, BW, BH, onOff("Vignette", Config.d.damageVignette)));
        y += BH + 2;
        buttonList.add(new GuiButton(ID_SHAKE, x0, y, BW, BH, onOff("Cam Shake", Config.d.cameraShake)));
        buttonList.add(new GuiButton(ID_HIT, x0 + (BW + 2), y, BW, BH, onOff("Hit FX", Config.d.hitParticles)));
        buttonList.add(new GuiButton(ID_STYLE, x0 + (BW + 2) * 2, y, BW, BH,
                "Hit: " + com.vcraftclassic.HitFx.STYLES[Config.d.hitStyle]));
        buttonList.add(new GuiButton(ID_THEME, x0 + (BW + 2) * 3, y, BW, BH,
                com.vcraftclassic.Theme.NAMES[Config.d.theme]));
        y += BH + 2;
        buttonList.add(new GuiButton(ID_EDIT, x0, y, totalW, BH, "Edit HUD Layout..."));
        y += BH + 10;
        int i = 0;
        for (Widget w : WidgetManager.ALL) {
            int cx = x0 + (i % COLS) * (BW + 2);
            int cy = y + (i / COLS) * (BH + 2);
            buttonList.add(new GuiButton(i, cx, cy, BW, BH, onOff(w.name, w.cfg.enabled)));
            i++;
        }
        int rows = (WidgetManager.ALL.size() + COLS - 1) / COLS;
        buttonList.add(new GuiButton(ID_DONE, (width - 120) / 2, y + rows * (BH + 2) + 6, 120, BH, "Done"));
    }

    @Override
    protected void actionPerformed(GuiButton b) throws IOException {
        if (b.id >= 0 && b.id < WidgetManager.ALL.size()) {
            Widget w = WidgetManager.ALL.get(b.id);
            w.cfg.enabled = !w.cfg.enabled;
            b.displayString = onOff(w.name, w.cfg.enabled);
        } else {
            switch (b.id) {
                case ID_HUD: Config.d.hudEnabled = !Config.d.hudEnabled; break;
                case ID_SPRINT: Config.d.autoSprint = !Config.d.autoSprint; break;
                case ID_FIRE: Config.d.noFire = !Config.d.noFire; break;
                case ID_VIG: Config.d.damageVignette = !Config.d.damageVignette; break;
                case ID_SHAKE: Config.d.cameraShake = !Config.d.cameraShake; break;
                case ID_HIT: Config.d.hitParticles = !Config.d.hitParticles; break;
                case ID_STYLE: Config.d.hitStyle = (Config.d.hitStyle + 1) % com.vcraftclassic.HitFx.STYLES.length; break;
                case ID_THEME: Config.d.theme = (Config.d.theme + 1) % com.vcraftclassic.Theme.NAMES.length; break;
                case ID_EDIT:
                    Config.save();
                    mc.displayGuiScreen(new EditorScreen(this));
                    return;
                case ID_DONE:
                    mc.displayGuiScreen(null);
                    return;
                default:
                    return;
            }
            initGui();
        }
        Config.save();
    }

    @Override
    public void drawScreen(int mx, int my, float pt) {
        drawDefaultBackground();
        drawCenteredString(fontRendererObj, "VCraft Classic", width / 2, 10, 0xFFFFFF);
        super.drawScreen(mx, my, pt);
    }

    @Override
    public void onGuiClosed() {
        Config.save();
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }
}
