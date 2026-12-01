package com.vcraftclassic;

import net.minecraft.client.gui.Gui;

/** Tema panel HUD: 0 = Default (kotak gelap), 1 = Liquid Glass (kaca tembus pandang, sudut membulat). */
public class Theme {
    public static final String[] NAMES = {"Default", "Liquid Glass"};

    public static boolean glass() {
        return Config.d.theme == 1;
    }

    /** Panel latar widget. */
    public static void panel(int x1, int y1, int x2, int y2, int plainColor) {
        if (!glass()) {
            Gui.drawRect(x1, y1, x2, y2, plainColor);
            return;
        }
        int w = x2 - x1, h = y2 - y1;
        if (w < 10 || h < 10) {
            Gui.drawRect(x1, y1, x2, y2, 0x30B8DCFF);
            return;
        }
        rounded(x1, y1, x2, y2, 0x34B8DCFF);
        // kilap bagian atas
        VCraftGui.INSTANCE.gradient(x1 + 3, y1 + 1, x2 - 3, y1 + Math.max(2, h / 2), 0x55FFFFFF, 0x0CFFFFFF);
        // pinggiran terang
        Gui.drawRect(x1 + 3, y1, x2 - 3, y1 + 1, 0xB0FFFFFF);
        Gui.drawRect(x1 + 3, y2 - 1, x2 - 3, y2, 0x50FFFFFF);
        Gui.drawRect(x1, y1 + 3, x1 + 1, y2 - 3, 0x80FFFFFF);
        Gui.drawRect(x2 - 1, y1 + 3, x2, y2 - 3, 0x50FFFFFF);
        // sudut
        Gui.drawRect(x1 + 1, y1 + 1, x1 + 3, y1 + 2, 0x90FFFFFF);
        Gui.drawRect(x1 + 1, y1 + 2, x1 + 2, y1 + 3, 0x90FFFFFF);
        Gui.drawRect(x2 - 3, y1 + 1, x2 - 1, y1 + 2, 0x70FFFFFF);
        Gui.drawRect(x2 - 2, y1 + 2, x2 - 1, y1 + 3, 0x70FFFFFF);
        Gui.drawRect(x1 + 1, y2 - 2, x1 + 3, y2 - 1, 0x60FFFFFF);
        Gui.drawRect(x1 + 1, y2 - 3, x1 + 2, y2 - 2, 0x60FFFFFF);
        Gui.drawRect(x2 - 3, y2 - 2, x2 - 1, y2 - 1, 0x50FFFFFF);
        Gui.drawRect(x2 - 2, y2 - 3, x2 - 1, y2 - 2, 0x50FFFFFF);
    }

    /** Isi warna polos (mis. tombol ditekan); membulat bila tema glass. */
    public static void solid(int x1, int y1, int x2, int y2, int color) {
        if (glass()) rounded(x1, y1, x2, y2, color);
        else Gui.drawRect(x1, y1, x2, y2, color);
    }

    private static void rounded(int x1, int y1, int x2, int y2, int c) {
        if (x2 - x1 < 10 || y2 - y1 < 10) {
            Gui.drawRect(x1, y1, x2, y2, c);
            return;
        }
        Gui.drawRect(x1 + 3, y1, x2 - 3, y2, c);
        Gui.drawRect(x1 + 1, y1 + 1, x1 + 3, y2 - 1, c);
        Gui.drawRect(x2 - 3, y1 + 1, x2 - 1, y2 - 1, c);
        Gui.drawRect(x1, y1 + 3, x1 + 1, y2 - 3, c);
        Gui.drawRect(x2 - 1, y1 + 3, x2, y2 - 3, c);
    }
}
