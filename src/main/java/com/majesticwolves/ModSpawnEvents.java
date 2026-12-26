package com.majesticwolves;

import com.majesticwolves.registry.ModEntities;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.minecraftforge.event.world.BiomeLoadingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = MajesticWolves.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class ModSpawnEvents {
    private ModSpawnEvents() {}

    @SubscribeEvent
    public static void addDirewolfSpawns(BiomeLoadingEvent event) {
        Biome.BiomeCategory category = event.getCategory();
        boolean suitable = category == Biome.BiomeCategory.PLAINS
                || category == Biome.BiomeCategory.FOREST
                || category == Biome.BiomeCategory.TAIGA
                || category == Biome.BiomeCategory.EXTREME_HILLS
                || category == Biome.BiomeCategory.ICY
                || category == Biome.BiomeCategory.SAVANNA
                || category == Biome.BiomeCategory.JUNGLE
                || category == Biome.BiomeCategory.MESA;
        if (suitable) {
            event.getSpawns().addSpawn(MobCategory.CREATURE,
                    new MobSpawnSettings.SpawnerData(ModEntities.DIREWOLF.get(), 5, 1, 2));
        }
    }
}
