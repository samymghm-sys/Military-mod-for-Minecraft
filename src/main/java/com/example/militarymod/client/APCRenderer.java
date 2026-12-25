package com.example.militarymod.client;
import com.example.militarymod.vehicle.HumveeEntity;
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
public class APCRenderer<T extends HumveeEntity> extends EntityRenderer<T> {
    private static final ResourceLocation TEXTURE = new ResourceLocation("militarymod","textures/entity/vehicle_camo.png");
    private final boolean tracked;
    public APCRenderer(EntityRendererProvider.Context context, boolean tracked) { super(context); this.tracked=tracked; this.shadowRadius=1.35F; }
    @Override public void render(T entity,float yaw,float partialTick,PoseStack stack,MultiBufferSource buffers,int light) {
        stack.pushPose(); stack.translate(0.0D,0.12D,0.0D);
        stack.mulPose(com.mojang.math.Vector3f.YP.rotationDegrees(180.0F-yaw));
        VertexConsumer out=buffers.getBuffer(RenderType.entityCutoutNoCull(TEXTURE)); PoseStack.Pose pose=stack.last();
        cube(pose,out,light,-0.98F,0.34F,-1.38F,0.98F,0.82F,1.38F,0xFF45533A);
        quad(pose,out,light,0xFF65734D,p(-0.96F,0.82F,-1.30F),p(0.96F,0.82F,-1.30F),p(0.82F,1.22F,-0.78F),p(-0.82F,1.22F,-0.78F));
        cube(pose,out,light,-0.82F,0.82F,-0.78F,0.82F,1.35F,1.05F,0xFF596747);
        // Roof-mounted remote weapon station silhouette (arcade visual only).
        cylinder(pose,out,light,0.0F,1.37F,0.08F,0.38F,0xFF30382B);
        cube(pose,out,light,-0.24F,1.34F,-0.18F,0.24F,1.58F,0.32F,0xFF46513A);
        cube(pose,out,light,-0.075F,1.49F,-0.88F,0.075F,1.62F,-0.16F,0xFF20251E);
        quad(pose,out,light,0xFF3A4632,p(-0.82F,0.82F,1.05F),p(0.82F,0.82F,1.05F),p(0.82F,1.20F,1.32F),p(-0.82F,1.20F,1.32F));
        cube(pose,out,light,-1.035F,0.58F,-0.45F,-0.99F,1.10F,0.72F,0xFF687650);
        cube(pose,out,light,0.99F,0.58F,-0.45F,1.035F,1.10F,0.72F,0xFF687650);
        for(int i=0;i<3;i++){float z=-0.24F+i*0.40F;cube(pose,out,light,-1.045F,1.02F,z,-1.038F,1.13F,z+0.20F,0xFF1D3336);cube(pose,out,light,1.038F,1.02F,z,1.045F,1.13F,z+0.20F,0xFF1D3336);}
        cube(pose,out,light,-0.28F,1.35F,-0.18F,0.28F,1.40F,0.68F,0xFF30392C);
        cube(pose,out,light,-0.22F,1.40F,0.02F,0.22F,1.49F,0.42F,0xFF75805A);
        for(int i=0;i<4;i++)cube(pose,out,light,-0.70F+i*0.46F,0.52F,1.385F,-0.66F+i*0.46F,0.91F,1.405F,0xFF252B25);
        if(tracked){
            cube(pose,out,light,-1.16F,0.22F,-1.18F,-1.02F,0.62F,1.18F,0xFF171A18);
            cube(pose,out,light,1.02F,0.22F,-1.18F,1.16F,0.62F,1.18F,0xFF171A18);
            for(int i=0;i<6;i++){float z=-0.94F+i*0.37F;cylinder(pose,out,light,-1.19F,0.42F,z,0.19F,0xFF70776A);cylinder(pose,out,light,1.19F,0.42F,z,0.19F,0xFF70776A);}
        }else{
            for(int i=0;i<4;i++){float z=-0.91F+i*0.60F;cylinder(pose,out,light,-1.02F,0.43F,z,0.31F,0xFF171A18);cylinder(pose,out,light,1.02F,0.43F,z,0.31F,0xFF171A18);cylinder(pose,out,light,-1.045F,0.43F,z,0.15F,0xFF7C8474);cylinder(pose,out,light,1.045F,0.43F,z,0.15F,0xFF7C8474);}
        }
        cube(pose,out,light,-0.82F,0.73F,-1.405F,-0.60F,0.84F,-1.38F,0xFFE1D6A0);
        cube(pose,out,light,0.60F,0.73F,-1.405F,0.82F,0.84F,-1.38F,0xFFE1D6A0);
        cube(pose,out,light,-0.42F,0.32F,-1.45F,-0.22F,0.42F,-1.39F,0xFF252A24);
        cube(pose,out,light,0.22F,0.32F,-1.45F,0.42F,0.42F,-1.39F,0xFF252A24);
        // Periscope blocks, roof grab rails and armored side-panel seams.
        for(int side : new int[]{-1,1}){
            float x=side*1.052F;
            for(int i=0;i<4;i++){float z=-0.60F+i*0.46F;quad(pose,out,light,0xFF30392E,p(x,0.62F,z),p(x,0.62F,z+0.025F),p(x,1.10F,z+0.025F),p(x,1.10F,z));}
            cube(pose,out,light,x*0.985F,1.22F,-0.36F,x*0.985F+side*0.025F,1.31F,-0.18F,0xFF1D3033);
            cube(pose,out,light,x*0.985F,1.22F,0.38F,x*0.985F+side*0.025F,1.31F,0.56F,0xFF1D3033);
        }
        // Guarded headlights, front ribs and rear utility lights.
        for(int side : new int[]{-1,1}){
            cube(pose,out,light,side*0.73F-0.07F,0.72F,-1.43F,side*0.73F+0.07F,0.88F,-1.39F,0xFF252B25);
            cube(pose,out,light,side*0.76F-0.035F,0.37F,-1.48F,side*0.76F+0.035F,0.48F,-1.40F,0xFF9A3D32);
        }
        for(int i=0;i<6;i++){float x=-0.68F+i*0.27F;quad(pose,out,light,0xFF30382D,p(x,0.84F,-1.405F),p(x+0.035F,0.84F,-1.405F),p(x+0.035F,1.13F,-1.405F),p(x,1.13F,-1.405F));}

        stack.popPose(); super.render(entity,yaw,partialTick,stack,buffers,light);
    }
    private static float[] p(float x,float y,float z){return new float[]{x,y,z};}
    private static void cube(PoseStack.Pose q,VertexConsumer o,int l,float x1,float y1,float z1,float x2,float y2,float z2,int c){
        quad(q,o,l,c,p(x1,y2,z1),p(x2,y2,z1),p(x2,y2,z2),p(x1,y2,z2));quad(q,o,l,c,p(x1,y1,z2),p(x2,y1,z2),p(x2,y1,z1),p(x1,y1,z1));
        quad(q,o,l,c,p(x1,y1,z1),p(x1,y1,z2),p(x1,y2,z2),p(x1,y2,z1));quad(q,o,l,c,p(x2,y1,z2),p(x2,y1,z1),p(x2,y2,z1),p(x2,y2,z2));
        quad(q,o,l,c,p(x1,y1,z2),p(x1,y2,z2),p(x2,y2,z2),p(x2,y1,z2));quad(q,o,l,c,p(x2,y1,z1),p(x2,y2,z1),p(x1,y2,z1),p(x1,y1,z1));
    }
    private static void cylinder(PoseStack.Pose q,VertexConsumer o,int l,float x,float y,float z,float r,int c){
        for(int i=0;i<12;i++){double a=i*Math.PI*2/12,b=(i+1)*Math.PI*2/12;float y1=y+(float)Math.cos(a)*r,z1=z+(float)Math.sin(a)*r,y2=y+(float)Math.cos(b)*r,z2=z+(float)Math.sin(b)*r;quad(q,o,l,c,p(x-0.11F,y1,z1),p(x+0.11F,y1,z1),p(x+0.11F,y2,z2),p(x-0.11F,y2,z2));}
    }
    private static void quad(PoseStack.Pose q,VertexConsumer o,int l,int c,float[] a,float[] b,float[] d,float[] e){tri(q,o,l,c,a,b,d);tri(q,o,l,c,a,d,e);}
    private static void tri(PoseStack.Pose q,VertexConsumer o,int l,int c,float[] a,float[] b,float[] d){
        float ux=b[0]-a[0],uy=b[1]-a[1],uz=b[2]-a[2],vx=d[0]-a[0],vy=d[1]-a[1],vz=d[2]-a[2],nx=uy*vz-uz*vy,ny=uz*vx-ux*vz,nz=ux*vy-uy*vx,len=(float)Math.sqrt(nx*nx+ny*ny+nz*nz);if(len<1E-6F)return;nx/=len;ny/=len;nz/=len;
        vertex(q,o,l,c,a,nx,ny,nz);vertex(q,o,l,c,b,nx,ny,nz);vertex(q,o,l,c,d,nx,ny,nz);
    }
    private static void vertex(PoseStack.Pose q,VertexConsumer o,int l,int c,float[] v,float nx,float ny,float nz){Matrix4f m=q.pose();Matrix3f n=q.normal();o.vertex(m,v[0],v[1],v[2]).color((c>>16)&255,(c>>8)&255,c&255,(c>>>24)&255).uv(v[0]*0.22F+0.5F, v[2]*0.22F+0.5F).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(l).normal(n,nx,ny,nz).endVertex();}
    @Override public ResourceLocation getTextureLocation(T entity){return TEXTURE;}
}
