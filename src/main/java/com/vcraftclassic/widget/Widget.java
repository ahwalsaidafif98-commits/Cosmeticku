package com.vcraftclassic.widget;

import com.vcraftclassic.Config;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;

/** Dasar semua widget HUD. draw() menggambar di (0,0); posisi/skala diatur WidgetManager. */
public abstract class Widget {
    public final String id;
    public final String name;
    public final Config.WidgetCfg cfg;
    protected final Minecraft mc = Minecraft.getMinecraft();

    protected Widget(String id, String name, float x, float y, boolean enabledByDefault) {
        this.id = id;
        this.name = name;
        this.cfg = Config.widget(id, x, y, enabledByDefault);
    }

    public abstract int width();

    public abstract int height();

    /** @param editor true saat di editor layout (tampilkan contoh walau data kosong) */
    public abstract void draw(boolean editor);

    protected void background(int w, int h) {
        if (cfg.background) Gui.drawRect(0, 0, w, h, cfg.bgColor);
    }
}
