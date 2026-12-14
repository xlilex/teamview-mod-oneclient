package com.example.teamview;

import net.minecraftforge.client.ClientCommandHandler;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;

@Mod(modid = "teamview", name = "TeamView", version = "1.1",
        acceptedMinecraftVersions = "[1.8.9]", clientSideOnly = true)
public class TeamViewMod {
    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        TeamConfig.init(event.getSuggestedConfigurationFile());
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        TeamManager.load();
        ClientCommandHandler.instance.registerCommand(new TeamCommand());
        MinecraftForge.EVENT_BUS.register(new TeamRenderer());
    }
}
