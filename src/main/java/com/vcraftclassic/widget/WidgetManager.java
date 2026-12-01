package com.vcraftclassic.widget;

import com.vcraftclassic.Config;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;

import java.util.List;

public class WidgetManager {
    public static List<Widget> ALL;

    public static void init() {
        ALL = Widgets.create();
    }

    /** @return {x, y, w, h} dalam piksel layar berskala GUI */
    public static int[] bounds(Widget w, ScaledResolution sr) {
        float s = w.cfg.scale;
        int pw = Math.round(w.width() * s);
        int ph = Math.round(w.height() * s);
        int x = Math.round(w.cfg.posX * sr.getScaledWidth());
        int y = Math.round(w.cfg.posY * sr.getScaledHeight());
        x = Math.max(0, Math.min(sr.getScaledWidth() - pw, x));
        y = Math.max(0, Math.min(sr.getScaledHeight() - ph, y));
        return new int[]{x, y, pw, ph};
    }

    public static Widget hit(int mx, int my, ScaledResolution sr) {
        for (int i = ALL.size() - 1; i >= 0; i--) {
            Widget w = ALL.get(i);
            int[] b = bounds(w, sr);
            if (mx >= b[0] && mx <= b[0] + b[2] && my >= b[1] && my <= b[1] + b[3]) return w;
        }
        return null;
    }

    public static void render(boolean editor) {
        if (ALL == null) return;
        Minecraft mc = Minecraft.getMinecraft();
        if (!editor && (!Config.d.hudEnabled || mc.gameSettings.hideGUI)) return;
        ScaledResolution sr = new ScaledResolution(mc);
        for (Widget w : ALL) {
            if (!w.cfg.enabled && !editor) continue;
            int[] b = bounds(w, sr);
            GlStateManager.pushMatrix();
            GlStateManager.translate(b[0], b[1], 0);
            GlStateManager.scale(w.cfg.scale, w.cfg.scale, 1f);
            w.draw(editor);
            if (editor) {
                int ww = w.width(), hh = w.height();
                int c = w.cfg.enabled ? 0xFF55FFFF : 0xFFFF5555;
                Gui.drawRect(0, 0, ww, 1, c);
                Gui.drawRect(0, hh - 1, ww, hh, c);
                Gui.drawRect(0, 0, 1, hh, c);
                Gui.drawRect(ww - 1, 0, ww, hh, c);
                if (!w.cfg.enabled) Gui.drawRect(0, 0, ww, hh, 0x44FF0000);
            }
            GlStateManager.popMatrix();
        }
        GlStateManager.color(1f, 1f, 1f, 1f);
    }
}
