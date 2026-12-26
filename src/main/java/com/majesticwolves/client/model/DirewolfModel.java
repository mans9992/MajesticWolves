package com.majesticwolves.client.model;

import com.majesticwolves.entity.DirewolfEntity;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

public class DirewolfModel extends HierarchicalModel<DirewolfEntity> {
    public static final ModelLayerLocation LAYER_LOCATION =
            new ModelLayerLocation(new ResourceLocation("majesticwolves", "direwolf"), "main");

    private final ModelPart root;
    private final ModelPart body;
    private final ModelPart chest;
    private final ModelPart neck;
    private final ModelPart head;
    private final ModelPart tail;
    private final ModelPart frontLeft;
    private final ModelPart frontRight;
    private final ModelPart backLeft;
    private final ModelPart backRight;
    private final ModelPart earLeft;
    private final ModelPart earRight;

    public DirewolfModel(ModelPart root) {
        this.root = root;
        this.body = root.getChild("body");
        this.chest = root.getChild("chest");
        this.neck = chest.getChild("neck");
        this.head = neck.getChild("head");
        this.tail = body.getChild("tail");
        this.frontLeft = chest.getChild("front_left");
        this.frontRight = chest.getChild("front_right");
        this.backLeft = body.getChild("back_left");
        this.backRight = body.getChild("back_right");
        this.earLeft = head.getChild("ear_left");
        this.earRight = head.getChild("ear_right");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        PartDefinition body = root.addOrReplaceChild("body",
            CubeListBuilder.create()
                .texOffs(0, 0).addBox(-7, -8, -11, 14, 15, 23, new CubeDeformation(0)),
            PartPose.offset(0, 12, 2));

        body.addOrReplaceChild("tail",
            CubeListBuilder.create()
                .texOffs(76, 0).addBox(-2.5F, -2, -2, 5, 5, 17)
                .texOffs(92, 22).addBox(-2, 1, 10, 4, 4, 7),
            PartPose.offset(0, -3, 10));

        body.addOrReplaceChild("back_left",
            CubeListBuilder.create().texOffs(0, 42)
                .addBox(-2.5F, 0, -2.5F, 5, 13, 6),
            PartPose.offset(4.5F, 2, 8));
        body.addOrReplaceChild("back_right",
            CubeListBuilder.create().texOffs(22, 42)
                .addBox(-2.5F, 0, -2.5F, 5, 13, 6),
            PartPose.offset(-4.5F, 2, 8));

        PartDefinition chest = root.addOrReplaceChild("chest",
            CubeListBuilder.create()
                .texOffs(0, 68).addBox(-8, -9, -7, 16, 17, 13),
            PartPose.offset(0, 12, -8));

        PartDefinition neck = chest.addOrReplaceChild("neck",
            CubeListBuilder.create()
                .texOffs(58, 42).addBox(-6, -8, -8, 12, 13, 12),
            PartPose.offset(0, -3, -5));

        PartDefinition head = neck.addOrReplaceChild("head",
            CubeListBuilder.create()
                .texOffs(0, 96).addBox(-6, -6, -8, 12, 11, 11)
                .texOffs(46, 96).addBox(-4, -2, -15, 8, 6, 8)
                .texOffs(78, 96).addBox(-3, 1, -17, 6, 3, 4)
                .texOffs(100, 96).addBox(-6, -10, -4, 4, 5, 4)
                .texOffs(100, 96).addBox(2, -10, -4, 4, 5, 4),
            PartPose.offset(0, -5, -5));

        head.addOrReplaceChild("ear_left",
            CubeListBuilder.create().texOffs(110, 0).addBox(-2, -8, -2, 4, 8, 4),
            PartPose.offset(4, -4, -1));
        head.addOrReplaceChild("ear_right",
            CubeListBuilder.create().texOffs(110, 0).addBox(-2, -8, -2, 4, 8, 4),
            PartPose.offset(-4, -4, -1));

        chest.addOrReplaceChild("front_left",
            CubeListBuilder.create().texOffs(44, 68).addBox(-2.5F, 0, -3, 5, 14, 6),
            PartPose.offset(5, 3, -4));
        chest.addOrReplaceChild("front_right",
            CubeListBuilder.create().texOffs(66, 68).addBox(-2.5F, 0, -3, 5, 14, 6),
            PartPose.offset(-5, 3, -4));

        return LayerDefinition.create(mesh, 128, 128);
    }

    @Override public ModelPart root() { return root; }

    @Override
    public void setupAnim(DirewolfEntity wolf, float limbSwing, float limbSwingAmount,
                          float ageInTicks, float netHeadYaw, float headPitch) {
        head.yRot = netHeadYaw * ((float)Math.PI / 180F);
        head.xRot = headPitch * ((float)Math.PI / 180F);
        chest.xRot = body.xRot = neck.xRot = 0.0F;
        frontLeft.xRot = frontRight.xRot = backLeft.xRot = backRight.xRot = 0.0F;
        earLeft.zRot = earRight.zRot = 0.0F;
        float speed = Math.min(1.0F, limbSwingAmount);
        float walk = Mth.cos(limbSwing * 0.6662F) * 0.82F * speed;
        float opposite = Mth.cos(limbSwing * 0.6662F + (float)Math.PI) * 0.82F * speed;
        frontLeft.xRot = backRight.xRot = walk;
        frontRight.xRot = backLeft.xRot = opposite;
        chest.xRot = Mth.sin(ageInTicks * 0.09F) * 0.025F;
        tail.xRot = 0.12F + Mth.cos(ageInTicks * 0.12F) * 0.10F;
        tail.yRot = Mth.cos(ageInTicks * 0.075F) * 0.16F;
        earLeft.zRot = Mth.sin(ageInTicks * 0.11F) * 0.035F;
        earRight.zRot = -Mth.sin(ageInTicks * 0.11F + 0.7F) * 0.035F;

        if (wolf.isMajesticSleeping()) {
            body.xRot = -0.10F; chest.xRot = 0.28F; neck.xRot = 0.18F;
            head.xRot = 0.28F; head.yRot = 0.28F;
            frontLeft.xRot = frontRight.xRot = -1.18F;
            backLeft.xRot = backRight.xRot = 1.28F;
            tail.xRot = 0.72F; tail.yRot = 0.42F;
            earLeft.zRot = -0.12F; earRight.zRot = 0.12F;
            return;
        }
        if (wolf.isOrderedToSit()) {
            chest.xRot = -0.20F; body.xRot = 0.16F;
            frontLeft.xRot = frontRight.xRot = -0.92F;
            backLeft.xRot = backRight.xRot = 1.10F;
            tail.xRot = 0.52F;
            return;
        }
        if (!wolf.onGround() && wolf.getDeltaMovement().y > 0.02D) {
            chest.xRot = -0.22F; body.xRot = 0.18F;
            frontLeft.xRot = frontRight.xRot = -0.92F;
            backLeft.xRot = backRight.xRot = 0.72F;
            tail.xRot = -0.28F;
        }
        float attack = wolf.getAttackAnim(ageInTicks - wolf.tickCount);
        if (attack > 0.0F) {
            float lunge = Mth.sin(attack * (float)Math.PI);
            head.xRot -= 0.48F * lunge; neck.xRot -= 0.18F * lunge;
            chest.xRot -= 0.10F * lunge;
            frontLeft.xRot -= 0.22F * lunge; frontRight.xRot -= 0.22F * lunge;
            tail.yRot += 0.18F * lunge;
        }
        if (limbSwingAmount < 0.02F && wolf.onGround())
            head.xRot += Mth.sin(ageInTicks * 0.08F) * 0.025F;
    }
}
