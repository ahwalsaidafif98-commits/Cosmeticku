package id.audiora;

import net.minecraft.client.settings.KeyBinding;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import org.lwjgl.input.Keyboard;

@Mod(modid = Audiora.MODID, name = "Audiora", version = Audiora.VERSION,
        clientSideOnly = true, acceptedMinecraftVersions = "[1.8.9]")
public class Audiora {
    public static final String MODID = "audiora";
    public static final String VERSION = "2.0.0";

    public static KeyBinding openSettings;

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent e) {
        AudioraConfig.load();
        AudioraSounds.loadKeys();
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent e) {
        openSettings = new KeyBinding("key.audiora.settings", Keyboard.KEY_K, "key.categories.audiora");
        ClientRegistry.registerKeyBinding(openSettings);

        Object[] handlers = {
                new VolumeHandler(),
                new CombatHandler(),
                new ItemHandler(),
                new AmbienceHandler(),
                new InfoHud(),
                new HitEffects(),
                new KeyHandler()
        };
        // Tick events live on the FML bus in 1.8.9, everything else on the Forge bus.
        // Each event is only ever posted on one of them, so registering on both is safe.
        for (Object h : handlers) {
            MinecraftForge.EVENT_BUS.register(h);
            FMLCommonHandler.instance().bus().register(h);
        }
    }
}
