package com.soundify.reborn;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;

@Mod(modid = SoundifyReborn.MODID, name = "Soundify", version = "1.4", acceptedMinecraftVersions = "[1.8.9]", acceptableRemoteVersions = "*")
public class SoundifyReborn {
    public static final String MODID = "soundifyreborn";

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        SoundConfig.load(event.getSuggestedConfigurationFile());
        MinecraftForge.EVENT_BUS.register(new ClientEvents());
    }
}
