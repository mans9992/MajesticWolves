package com.majesticwolves.client;

import com.majesticwolves.MajesticWolves;
import com.majesticwolves.client.model.DirewolfModel;
import com.majesticwolves.entity.DirewolfEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class DirewolfRenderer extends MobRenderer<DirewolfEntity, DirewolfModel> {
    private static final ResourceLocation[] TEXTURES = new ResourceLocation[] {
        new ResourceLocation(MajesticWolves.MODID, "textures/entity/direwolf_ashen.png"),
        new ResourceLocation(MajesticWolves.MODID, "textures/entity/direwolf_snow.png"),
        new ResourceLocation(MajesticWolves.MODID, "textures/entity/direwolf_brown.png"),
        new ResourceLocation(MajesticWolves.MODID, "textures/entity/direwolf_night.png"),
        new ResourceLocation(MajesticWolves.MODID, "textures/entity/direwolf_silver.png"),
        new ResourceLocation(MajesticWolves.MODID, "textures/entity/direwolf_russet.png")
    };

    public DirewolfRenderer(EntityRendererProvider.Context context) {
        super(context, new DirewolfModel(context.bakeLayer(DirewolfModel.LAYER_LOCATION)), 1.0F);
    }

    @Override public ResourceLocation getTextureLocation(DirewolfEntity entity) {
        return TEXTURES[Math.floorMod(entity.getVariant(), TEXTURES.length)];
    }
}
