package com.majesticwolves;

import com.majesticwolves.registry.ModEntities;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(MajesticWolves.MODID)
public class MajesticWolves {
    public static final String MODID = "majesticwolves";
    public MajesticWolves() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        ModEntities.ENTITY_TYPES.register(bus);
    }
}
