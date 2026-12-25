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
    private static final ResourceLocation TEXTURE = new ResourceLocation("militarymod", "textures/entity/soldier.png");
    public SoldierRenderer(EntityRendererProvider.Context context) { super(context, new RagdollModel(context), 0.5F); }

    @Override public void render(SoldierEntity entity, float yaw, float partialTick, PoseStack pose, MultiBufferSource buffers, int light) {
        if (entity.isRagdolling()) {
            pose.pushPose();
            pose.translate(0.0D, 0.55D, 0.0D);
            pose.mulPose(Vector3f.ZP.rotationDegrees(82.0F));
            pose.translate(0.0D, -0.55D, 0.0D);
            super.render(entity, yaw, partialTick, pose, buffers, light);
            pose.popPose();
        } else super.render(entity, yaw, partialTick, pose, buffers, light);
    }
    @Override public ResourceLocation getTextureLocation(SoldierEntity entity) { return TEXTURE; }

    private static final class RagdollModel extends HumanoidModel<SoldierEntity> {
        private RagdollModel(EntityRendererProvider.Context context) { super(context.bakeLayer(ModelLayers.PLAYER)); }
        @Override public void setupAnim(SoldierEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
            super.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
            if (entity.isRagdolling()) {
                float phase = (entity.tickCount % 7) * 0.035F;
                head.xRot = 0.45F; head.zRot = 0.22F;
                rightArm.xRot = -1.65F + phase; rightArm.zRot = -0.65F;
                leftArm.xRot = -1.25F - phase; leftArm.zRot = 0.72F;
                rightLeg.xRot = -0.55F; rightLeg.zRot = -0.18F;
                leftLeg.xRot = 0.72F; leftLeg.zRot = 0.16F;
            }
        }
    }
}
