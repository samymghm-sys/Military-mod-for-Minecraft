package com.example.militarymod.client;

import com.example.militarymod.vehicle.DshKEmplacementEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.resources.ResourceLocation;
import com.mojang.math.Vector3f;

public class DshKEmplacementRenderer extends EntityRenderer<DshKEmplacementEntity> {
    public DshKEmplacementRenderer(EntityRendererProvider.Context context) { super(context); shadowRadius=0.35F; }

    @Override public void render(DshKEmplacementEntity entity,float yaw,float partialTick,PoseStack pose,
                                 MultiBufferSource buffers,int light) {
        pose.pushPose();
        pose.translate(0.0D,0.05D,0.0D);
        var renderer=Minecraft.getInstance().getBlockRenderer();
        renderer.renderSingleBlock(Blocks.IRON_BLOCK.defaultBlockState(),pose,buffers,light,OverlayTexture.NO_OVERLAY);
        pose.translate(0.0D,0.95D,0.0D);
        renderer.renderSingleBlock(Blocks.SPRUCE_FENCE.defaultBlockState(),pose,buffers,light,OverlayTexture.NO_OVERLAY);
        pose.translate(0.0D,0.25D,0.0D);
        pose.mulPose(Vector3f.YP.rotationDegrees(entity.getYRot()+entity.getTurretYaw()));
        renderer.renderSingleBlock(Blocks.IRON_BARS.defaultBlockState(),pose,buffers,light,OverlayTexture.NO_OVERLAY);
        pose.translate(0.0D,0.0D,0.5D);
        renderer.renderSingleBlock(Blocks.IRON_BARS.defaultBlockState(),pose,buffers,light,OverlayTexture.NO_OVERLAY);
        pose.translate(0.0D,0.0D,0.5D);
        renderer.renderSingleBlock(Blocks.IRON_BARS.defaultBlockState(),pose,buffers,light,OverlayTexture.NO_OVERLAY);
        pose.translate(0.0D,0.0D,-1.0D);
        pose.translate(-0.3D,0.0D,0.0D);
        renderer.renderSingleBlock(Blocks.IRON_BARS.defaultBlockState(),pose,buffers,light,OverlayTexture.NO_OVERLAY);
        pose.translate(0.6D,0.0D,0.0D);
        renderer.renderSingleBlock(Blocks.IRON_BARS.defaultBlockState(),pose,buffers,light,OverlayTexture.NO_OVERLAY);
        pose.popPose();
        super.render(entity,yaw,partialTick,pose,buffers,light);
    }
    @Override public ResourceLocation getTextureLocation(DshKEmplacementEntity entity) {
        return new ResourceLocation("minecraft","textures/block/iron_block.png");
    }
}
