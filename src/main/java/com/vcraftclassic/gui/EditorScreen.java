package com.vcraftclassic.gui;

import com.vcraftclassic.Config;
import com.vcraftclassic.widget.Widget;
import com.vcraftclassic.widget.WidgetManager;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.ScaledResolution;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

import java.io.IOException;

/** Editor layout HUD: drag = pindah, scroll = skala, klik kanan = on/off, R = reset posisi. */
public class EditorScreen extends GuiScreen {
    private final GuiScreen parent;
    private Widget dragging;
    private float offX, offY;

    public EditorScreen(GuiScreen parent) {
        this.parent = parent;
    }

    private ScaledResolution sr() {
        return new ScaledResolution(mc);
    }

    @Override
    public void drawScreen(int mx, int my, float pt) {
        Gui.drawRect(0, 0, width, height, 0x66000000);
        WidgetManager.render(true);
        drawCenteredString(fontRendererObj,
                "Seret = pindah | Scroll = ubah ukuran | Klik kanan = on/off | R = reset | ESC = kembali",
                width / 2, 4, 0xFFFFFF);
    }

    @Override
    protected void mouseClicked(int mx, int my, int btn) throws IOException {
        Widget w = WidgetManager.hit(mx, my, sr());
        if (w == null) return;
        if (btn == 0) {
            int[] b = WidgetManager.bounds(w, sr());
            dragging = w;
            offX = mx - b[0];
            offY = my - b[1];
        } else if (btn == 1) {
            w.cfg.enabled = !w.cfg.enabled;
        }
    }

    @Override
    protected void mouseClickMove(int mx, int my, int btn, long time) {
        if (dragging == null || btn != 0) return;
        dragging.cfg.posX = Math.max(0f, Math.min(1f, (mx - offX) / width));
        dragging.cfg.posY = Math.max(0f, Math.min(1f, (my - offY) / height));
    }

    @Override
    protected void mouseReleased(int mx, int my, int state) {
        dragging = null;
        Config.save();
    }

    @Override
    public void handleMouseInput() throws IOException {
        super.handleMouseInput();
        int d = Mouse.getEventDWheel();
        if (d != 0) {
            int mx = Mouse.getEventX() * width / mc.displayWidth;
            int my = height - Mouse.getEventY() * height / mc.displayHeight - 1;
            Widget w = WidgetManager.hit(mx, my, sr());
            if (w != null) {
                w.cfg.scale = Math.max(0.5f, Math.min(3f, w.cfg.scale + (d > 0 ? 0.1f : -0.1f)));
                Config.save();
            }
        }
    }

    @Override
    protected void keyTyped(char c, int code) throws IOException {
        if (code == Keyboard.KEY_ESCAPE) {
            mc.displayGuiScreen(parent);
            return;
        }
        if (code == Keyboard.KEY_R) {
            int mx = Mouse.getX() * width / mc.displayWidth;
            int my = height - Mouse.getY() * height / mc.displayHeight - 1;
            Widget w = WidgetManager.hit(mx, my, sr());
            if (w != null) {
                w.cfg.scale = 1f;
                Config.save();
            }
        }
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
