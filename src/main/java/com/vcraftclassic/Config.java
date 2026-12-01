package com.vcraftclassic;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.util.LinkedHashMap;
import java.util.Map;

public class Config {
    public static class WidgetCfg {
        public boolean enabled = true;
        public float posX, posY;
        public float scale = 1f;
        public boolean background = true;
        public int bgColor = 0x66000000;
        public int textColor = 0xFFFFFFFF;
    }

    public static class Data {
        public boolean hudEnabled = true;
        public boolean autoSprint = false;
        public boolean noFire = false;
        public boolean damageVignette = true;
        public boolean cameraShake = true;
        public boolean hitParticles = true;
        public int hitStyle = 0;   // 0 Anime, 1 Pixel, 2 Cartoon
        public int theme = 0;      // 0 Default, 1 Liquid Glass
        public Map<String, WidgetCfg> widgets = new LinkedHashMap<String, WidgetCfg>();
    }

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    public static Data d = new Data();
    private static File file;

    public static void load(File configDir) {
        file = new File(configDir, "vcraftclassic.json");
        if (!file.exists()) return;
        try {
            FileReader r = new FileReader(file);
            Data loaded = GSON.fromJson(r, Data.class);
            r.close();
            if (loaded != null) {
                d = loaded;
                if (d.widgets == null) d.widgets = new LinkedHashMap<String, WidgetCfg>();
            }
        } catch (Exception e) {
            System.err.println("[VCraftClassic] Gagal membaca config: " + e);
        }
    }

    public static void save() {
        if (file == null) return;
        try {
            FileWriter w = new FileWriter(file);
            GSON.toJson(d, w);
            w.close();
        } catch (Exception e) {
            System.err.println("[VCraftClassic] Gagal menyimpan config: " + e);
        }
    }

    public static WidgetCfg widget(String id, float x, float y, boolean enabledByDefault) {
        WidgetCfg c = d.widgets.get(id);
        if (c == null) {
            c = new WidgetCfg();
            c.posX = x;
            c.posY = y;
            c.enabled = enabledByDefault;
            d.widgets.put(id, c);
        }
        return c;
    }
}
