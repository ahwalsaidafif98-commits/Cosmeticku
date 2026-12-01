package com.vcraftclassic;

import com.vcraftclassic.widget.WidgetManager;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraft.client.settings.KeyBinding;
import org.lwjgl.input.Keyboard;

@Mod(modid = VCraftClassic.MODID, name = "VCraft Classic", version = VCraftClassic.VERSION,
        clientSideOnly = true, acceptedMinecraftVersions = "[1.8.9]")
public class VCraftClassic {
    public static final String MODID = "vcraftclassic";
    public static final String VERSION = "1.0.0";

    public static KeyBinding openMenu;
    public static KeyBinding toggleSprint;

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent e) {
        Config.load(e.getModConfigurationDirectory());
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent e) {
        openMenu = new KeyBinding("Open VCraft Menu", Keyboard.KEY_RSHIFT, "VCraft Classic");
        toggleSprint = new KeyBinding("Toggle Auto Sprint", Keyboard.KEY_K, "VCraft Classic");
        ClientRegistry.registerKeyBinding(openMenu);
        ClientRegistry.registerKeyBinding(toggleSprint);

        WidgetManager.init();
        Config.save(); // tulis default widget ke file

        ClientEvents ev = new ClientEvents();
        MinecraftForge.EVENT_BUS.register(ev);
        FMLCommonHandler.instance().bus().register(ev);
    }
}
