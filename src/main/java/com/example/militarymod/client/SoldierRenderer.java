package com.example.militarymod.client;

import com.example.militarymod.infantry.SoldierEntity;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Vector3f;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.resources.ResourceLocation;

public class SoldierRenderer extends MobRenderer<SoldierEntity, HumanoidModel<SoldierEntity>> {
    private static final ResourceLocation TEXTURE =
            new ResourceLocation("militarymod", "textures/entity/soldier.png");

    public SoldierRenderer(EntityRendererProvider.Context context) {
        super(context, new HumanoidModel<>(context.bakeLayer(ModelLayers.PLAYER)), 0.5F);
    }

    @Override
    public void render(SoldierEntity entity, float yaw, float partialTick, PoseStack pose, MultiBufferSource buffers, int light) {
        if (entity.isRagdolling()) {
            pose.pushPose();
            pose.translate(0.0D, 0.55D, 0.0D);
            pose.mulPose(Vector3f.ZP.rotationDegrees(82.0F));
            pose.translate(0.0D, -0.55D, 0.0D);
            super.render(entity, yaw, partialTick, pose, buffers, light);
            pose.popPose();
        } else {
            super.render(entity, yaw, partialTick, pose, buffers, light);
        }
    }

    @Override
    public ResourceLocation getTextureLocation(SoldierEntity entity) {
        return TEXTURE;
    }
}
