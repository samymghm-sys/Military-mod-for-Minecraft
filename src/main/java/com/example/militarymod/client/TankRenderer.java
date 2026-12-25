package com.example.militarymod.client;

import com.example.militarymod.vehicle.TankEntity;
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

public class TankRenderer extends EntityRenderer<TankEntity> {
    private static final ResourceLocation TEXTURE = new ResourceLocation("militarymod", "textures/entity/vehicle_camo.png");
    public TankRenderer(EntityRendererProvider.Context context) { super(context); shadowRadius = 1.5F; }
    @Override public void render(TankEntity entity, float yaw, float partialTick, PoseStack stack, MultiBufferSource buffers, int light) {
        stack.pushPose();
        stack.translate(0.0D, 0.12D, 0.0D);
        stack.mulPose(com.mojang.math.Vector3f.YP.rotationDegrees(180.0F - yaw));
        VertexConsumer out = buffers.getBuffer(RenderType.entityCutoutNoCull(TEXTURE));
        PoseStack.Pose pose = stack.last();
        int style = entity.tankStyle();
        int hull = new int[]{0xFF596747,0xFF4F6048,0xFF667052,0xFF555C43}[style];
        int dark = 0xFF242923, track = 0xFF252925, turret = new int[]{0xFF687653,0xFF59664C,0xFF78805B,0xFF62694F}[style];
        // Wide tracked lower hull and upper glacis.
        quad(pose,out,light,hull,p(-1.05F,0.42F,-1.65F),p(1.05F,0.42F,-1.65F),p(1.05F,0.88F,1.55F),p(-1.05F,0.88F,1.55F));
        quad(pose,out,light,hull,p(-1.05F,0.88F,-1.65F),p(1.05F,0.88F,-1.65F),p(0.82F,1.16F,-0.92F),p(-0.82F,1.16F,-0.92F));
        quad(pose,out,light,hull,p(-0.82F,1.16F,-0.92F),p(0.82F,1.16F,-0.92F),p(0.88F,1.08F,1.22F),p(-0.88F,1.08F,1.22F));
        // Tracks and road wheels.
        for (int side : new int[]{-1,1}) {
            float x=side*1.02F;
            quad(pose,out,light,track,p(x,0.22F,-1.55F),p(x,0.22F,1.55F),p(x,0.82F,1.55F),p(x,0.82F,-1.55F));
            for(int i=0;i<5;i++) {
                float z=-1.15F+i*0.57F;
                disc(pose,out,light,x+side*0.012F,0.50F,z,0.28F,0xFF777B70);
            }
        }
        // The complete turret assembly rotates independently from the tank hull.
        stack.pushPose();
        stack.translate(0.0D, 1.2D, 0.0D);
        stack.mulPose(com.mojang.math.Vector3f.YP.rotationDegrees(entity.getTurretYaw()));
        stack.mulPose(com.mojang.math.Vector3f.XP.rotationDegrees(-entity.getTurretPitch()));
        stack.translate(0.0D, -1.2D, 0.0D);
        pose = stack.last();
        // Turret ring, armored turret and long cannon.
        quad(pose,out,light,dark,p(-0.68F,1.18F,-0.58F),p(0.68F,1.18F,-0.58F),p(0.68F,1.22F,0.70F),p(-0.68F,1.22F,0.70F));
        quad(pose,out,light,turret,p(-0.66F,1.22F,-0.48F),p(0.66F,1.22F,-0.48F),p(0.56F,1.78F,0.35F),p(-0.56F,1.78F,0.35F));
        quad(pose,out,light,turret,p(-0.56F,1.78F,0.35F),p(0.56F,1.78F,0.35F),p(0.42F,1.68F,0.82F),p(-0.42F,1.68F,0.82F));
        quad(pose,out,light,dark,p(-0.13F,1.47F,-0.50F),p(0.13F,1.47F,-0.50F),p(0.13F,1.52F,-2.55F),p(-0.13F,1.52F,-2.55F));
        quad(pose,out,light,0xFF899080,p(-0.17F,1.43F,-2.55F),p(0.17F,1.43F,-2.55F),p(0.17F,1.60F,-2.55F),p(-0.17F,1.60F,-2.55F));
        // Commander hatch and side armor blocks.
        quad(pose,out,light,dark,p(-0.32F,1.79F,0.10F),p(0.32F,1.79F,0.10F),p(0.32F,1.82F,0.48F),p(-0.32F,1.82F,0.48F));
        stack.popPose();
        pose = stack.last();
        // Fixed side skirts stay aligned with the hull.
        for (int side : new int[]{-1,1}) {
            float x=side*1.08F;
            for(int i=0;i<4;i++) {
                float z=-0.75F+i*0.62F;
                quad(pose,out,light,0xFF777F60,p(x,0.82F,z),p(x,0.82F,z+0.42F),p(x,1.08F,z+0.42F),p(x,1.08F,z));
            }
        }
        // Layered reactive-armor tiles and maintenance details.
        for (int side : new int[]{-1,1}) {
            float x=side*1.105F;
            for(int i=0;i<5;i++){float z=-0.92F+i*0.43F;
                quad(pose,out,light,0xFF77815F,p(x,0.92F,z),p(x,0.92F,z+0.34F),p(x,1.12F,z+0.34F),p(x,1.12F,z));
                quad(pose,out,light,0xFF3A4435,p(x+side*0.006F,0.94F,z+0.03F),p(x+side*0.006F,0.94F,z+0.30F),p(x+side*0.006F,0.98F,z+0.30F),p(x+side*0.006F,0.98F,z+0.03F));
            }
            for(int i=0;i<7;i++){float z=-1.25F+i*0.40F;disc(pose,out,light,x+side*0.025F,0.50F,z,0.075F,0xFF343B35);}
        }
        // Optics, commander hatch hinges and engine cooling grille.
        quad(pose,out,light,0xFF202923,p(-0.40F,1.80F,0.08F),p(-0.18F,1.80F,0.08F),p(-0.18F,1.86F,0.34F),p(-0.40F,1.86F,0.34F));
        quad(pose,out,light,0xFF202923,p(0.18F,1.80F,0.08F),p(0.40F,1.80F,0.08F),p(0.40F,1.86F,0.34F),p(0.18F,1.86F,0.34F));
        for(int i=0;i<9;i++){float x=-0.62F+i*0.155F;quad(pose,out,light,0xFF252B25,p(x,0.91F,1.555F),p(x+0.045F,0.91F,1.555F),p(x+0.045F,1.02F,1.555F),p(x,1.02F,1.555F));}
        quad(pose,out,light,0xFF9A3D32,p(-0.86F,0.55F,1.57F),p(-0.69F,0.55F,1.57F),p(-0.69F,0.68F,1.57F),p(-0.86F,0.68F,1.57F));
        quad(pose,out,light,0xFF9A3D32,p(0.69F,0.55F,1.57F),p(0.86F,0.55F,1.57F),p(0.86F,0.68F,1.57F),p(0.69F,0.68F,1.57F));

        stack.popPose();
        super.render(entity,yaw,partialTick,stack,buffers,light);
    }
    private static float[] p(float x,float y,float z){return new float[]{x,y,z};}
    private static void disc(PoseStack.Pose pose,VertexConsumer out,int light,float x,float y,float z,float r,int color){
        for(int i=0;i<12;i++){double a=i*Math.PI*2/12,b=(i+1)*Math.PI*2/12;
            quad(pose,out,light,color,p(x,y+(float)Math.cos(a)*r,z+(float)Math.sin(a)*r),p(x,y+(float)Math.cos(b)*r,z+(float)Math.sin(b)*r),p(x+0.025F,y+(float)Math.cos(b)*r,z+(float)Math.sin(b)*r),p(x+0.025F,y+(float)Math.cos(a)*r,z+(float)Math.sin(a)*r));}
    }
    private static void quad(PoseStack.Pose pose,VertexConsumer out,int light,int color,float[] a,float[] b,float[] c,float[] d){triangle(pose,out,light,color,a,b,c);triangle(pose,out,light,color,a,c,d);}
    private static void triangle(PoseStack.Pose pose,VertexConsumer out,int light,int color,float[] a,float[] b,float[] c){
        float ux=b[0]-a[0],uy=b[1]-a[1],uz=b[2]-a[2],vx=c[0]-a[0],vy=c[1]-a[1],vz=c[2]-a[2],nx=uy*vz-uz*vy,ny=uz*vx-ux*vz,nz=ux*vy-uy*vx,len=(float)Math.sqrt(nx*nx+ny*ny+nz*nz);
        if(len<1.0E-6F)return;nx/=len;ny/=len;nz/=len;vertex(pose,out,light,color,a,nx,ny,nz);vertex(pose,out,light,color,b,nx,ny,nz);vertex(pose,out,light,color,c,nx,ny,nz);}
    private static void vertex(PoseStack.Pose pose,VertexConsumer out,int light,int color,float[] v,float nx,float ny,float nz){
        Matrix4f m=pose.pose();Matrix3f n=pose.normal();out.vertex(m,v[0],v[1],v[2]).color((color>>16)&255,(color>>8)&255,color&255,(color>>>24)&255).uv(v[0]*0.22F+0.5F, v[2]*0.22F+0.5F).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(n,nx,ny,nz).endVertex();}
    @Override public ResourceLocation getTextureLocation(TankEntity entity){return TEXTURE;}
}