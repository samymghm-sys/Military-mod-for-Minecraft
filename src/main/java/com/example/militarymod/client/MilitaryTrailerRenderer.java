package com.example.militarymod.client;

import com.example.militarymod.vehicle.MilitaryTrailerEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Matrix3f;
import com.mojang.math.Matrix4f;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

public class MilitaryTrailerRenderer extends EntityRenderer<MilitaryTrailerEntity> {
    private static final ResourceLocation TEXTURE =
            new ResourceLocation("militarymod", "textures/entity/vehicle_camo.png");

    public MilitaryTrailerRenderer(EntityRendererProvider.Context context) {
        super(context);
        shadowRadius = 0.7F;
    }

    @Override
    public void render(MilitaryTrailerEntity entity, float yaw, float partialTick, PoseStack stack,
                       MultiBufferSource buffers, int light) {
        stack.pushPose();
        stack.translate(0.0D, 0.15D, 0.0D);
        stack.mulPose(com.mojang.math.Vector3f.YP.rotationDegrees(180.0F - yaw));
        VertexConsumer out = buffers.getBuffer(RenderType.entityCutoutNoCull(TEXTURE));
        PoseStack.Pose pose = stack.last();

        quad(pose,out,light,0xFF46533A,p(-0.88F,0.38F,-1.35F),p(0.88F,0.38F,-1.35F),p(0.88F,0.55F,1.35F),p(-0.88F,0.55F,1.35F));
        quad(pose,out,light,0xFF596747,p(-0.90F,0.55F,-1.30F),p(-0.90F,1.12F,-1.30F),p(-0.90F,1.12F,1.30F),p(-0.90F,0.55F,1.30F));
        quad(pose,out,light,0xFF596747,p(0.90F,0.55F,-1.30F),p(0.90F,1.12F,-1.30F),p(0.90F,1.12F,1.30F),p(0.90F,0.55F,1.30F));
        quad(pose,out,light,0xFF4A573D,p(-0.90F,0.55F,1.30F),p(-0.90F,1.12F,1.30F),p(0.90F,1.12F,1.30F),p(0.90F,0.55F,1.30F));
        quad(pose,out,light,0xFF4A573D,p(-0.90F,0.55F,-1.30F),p(-0.90F,1.12F,-1.30F),p(0.90F,1.12F,-1.30F),p(0.90F,0.55F,-1.30F));
        quad(pose,out,light,0xFF30392B,p(-0.10F,0.40F,-1.35F),p(0.10F,0.40F,-1.35F),p(0.10F,0.48F,-2.05F),p(-0.10F,0.48F,-2.05F));
        // Cargo platform slats.
        for (int i=0;i<7;i++) {
            float z=-1.10F+i*0.36F;
            quad(pose,out,light,0xFF78805B,p(-0.78F,0.57F,z),p(0.78F,0.57F,z),p(0.78F,0.60F,z+0.07F),p(-0.78F,0.60F,z+0.07F));
        }
        wheel(pose,out,light,-0.95F,0.43F,0.25F);
        wheel(pose,out,light,0.95F,0.43F,0.25F);
        stack.popPose();
        super.render(entity,yaw,partialTick,stack,buffers,light);
    }

    private static void wheel(PoseStack.Pose pose, VertexConsumer out, int light, float x,float y,float z) {
        final int n=12;
        for(int i=0;i<n;i++) {
            double a=i*Math.PI*2/n,b=(i+1)*Math.PI*2/n;
            float y1=y+(float)Math.cos(a)*0.31F,z1=z+(float)Math.sin(a)*0.31F;
            float y2=y+(float)Math.cos(b)*0.31F,z2=z+(float)Math.sin(b)*0.31F;
            quad(pose,out,light,0xFF171A18,p(x-0.13F,y1,z1),p(x+0.13F,y1,z1),p(x+0.13F,y2,z2),p(x-0.13F,y2,z2));
        }
    }

    private static float[] p(float x,float y,float z) { return new float[]{x,y,z}; }
    private static void quad(PoseStack.Pose pose, VertexConsumer out, int light, int color,float[] a,float[] b,float[] c,float[] d) {
        triangle(pose,out,light,color,a,b,c); triangle(pose,out,light,color,a,c,d);
    }
    private static void triangle(PoseStack.Pose pose, VertexConsumer out, int light, int color,float[] a,float[] b,float[] c) {
        float ux=b[0]-a[0],uy=b[1]-a[1],uz=b[2]-a[2],vx=c[0]-a[0],vy=c[1]-a[1],vz=c[2]-a[2];
        float nx=uy*vz-uz*vy,ny=uz*vx-ux*vz,nz=ux*vy-uy*vx,len=(float)Math.sqrt(nx*nx+ny*ny+nz*nz);
        if(len<1.0E-6F)return; nx/=len;ny/=len;nz/=len;
        vertex(pose,out,light,color,a,nx,ny,nz);vertex(pose,out,light,color,b,nx,ny,nz);vertex(pose,out,light,color,c,nx,ny,nz);
    }
    private static void vertex(PoseStack.Pose pose,VertexConsumer out,int light,int color,float[] v,float nx,float ny,float nz) {
        Matrix4f m=pose.pose();Matrix3f n=pose.normal();
        out.vertex(m,v[0],v[1],v[2]).color((color>>16)&255,(color>>8)&255,color&255,(color>>>24)&255)
           .uv(v[0]*0.22F+0.5F, v[2]*0.22F+0.5F).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(n,nx,ny,nz).endVertex();
    }
    @Override public ResourceLocation getTextureLocation(MilitaryTrailerEntity entity) { return TEXTURE; }
}
