package com.example.militarymod.client;

import com.example.militarymod.vehicle.HumveeEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Blocks;

public class HumveeRenderer extends EntityRenderer<HumveeEntity> {
    private final BlockRenderDispatcher blocks;

    public HumveeRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.blocks = Minecraft.getInstance().getBlockRenderer();
        this.shadowRadius = 1.0F;
    }

    @Override
    public void render(HumveeEntity entity, float entityYaw, float partialTick, PoseStack pose,
                       MultiBufferSource buffers, int light) {
        pose.pushPose();
        pose.translate(-0.5D, 0.0D, -0.5D);
        pose.scale(2.0F, 0.8F, 1.15F);
        blocks.renderSingleBlock(Blocks.GREEN_TERRACOTTA.defaultBlockState(), pose, buffers, light, OverlayTexture.NO_OVERLAY);
        pose.popPose();

        pose.pushPose();
        pose.translate(-0.5D, 0.65D, -0.25D);
        pose.scale(1.0F, 0.75F, 0.75F);
        blocks.renderSingleBlock(Blocks.LIGHT_GRAY_STAINED_GLASS.defaultBlockState(), pose, buffers, light, OverlayTexture.NO_OVERLAY);
        pose.popPose();
        super.render(entity, entityYaw, partialTick, pose, buffers, light);
    }

    @Override
    public ResourceLocation getTextureLocation(HumveeEntity entity) {
        return new ResourceLocation("minecraft", "textures/block/green_terracotta.png");
    }
}
