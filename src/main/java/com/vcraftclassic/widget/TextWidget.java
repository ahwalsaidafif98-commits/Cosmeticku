package com.vcraftclassic.widget;

import java.util.function.Supplier;

/** Widget satu baris teks. Jika supplier mengembalikan null, widget disembunyikan (kecuali di editor). */
public class TextWidget extends Widget {
    private final Supplier<String> text;
    private final String sample;

    public TextWidget(String id, String name, float x, float y, boolean enabled, String sample, Supplier<String> text) {
        super(id, name, x, y, enabled);
        this.text = text;
        this.sample = sample;
    }

    private String current() {
        String s = null;
        try {
            s = text.get();
        } catch (Exception ignored) {
        }
        return s;
    }

    @Override
    public int width() {
        String s = current();
        if (s == null) s = sample;
        return mc.fontRendererObj.getStringWidth(s) + 6;
    }

    @Override
    public int height() {
        return mc.fontRendererObj.FONT_HEIGHT + 6;
    }

    @Override
    public void draw(boolean editor) {
        String s = current();
        if (s == null) {
            if (!editor) return;
            s = sample;
        }
        background(mc.fontRendererObj.getStringWidth(s) + 6, height());
        mc.fontRendererObj.drawStringWithShadow(s, 3, 3, cfg.textColor);
    }
}
