package com.vcraftclassic;

import net.minecraft.client.gui.Gui;

/** Pembungkus publik untuk drawGradientRect (protected di Gui). */
public class VCraftGui extends Gui {
    public static final VCraftGui INSTANCE = new VCraftGui();

    public void gradient(int l, int t, int r, int b, int c1, int c2) {
        drawGradientRect(l, t, r, b, c1, c2);
    }
}
