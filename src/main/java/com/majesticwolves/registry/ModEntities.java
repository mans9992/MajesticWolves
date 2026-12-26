package com.majesticwolves.registry;

import com.majesticwolves.MajesticWolves;
import com.majesticwolves.entity.DirewolfEntity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, MajesticWolves.MODID);

    public static final RegistryObject<EntityType<DirewolfEntity>> DIREWOLF =
            ENTITY_TYPES.register("direwolf", () -> EntityType.Builder
                    .of(DirewolfEntity::new, MobCategory.CREATURE)
                    .sized(1.65F, 2.35F)
                    .clientTrackingRange(10)
                    .build("direwolf"));
}
