package com.example.militarymod.client;

import com.example.militarymod.vehicle.ApacheEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Matrix3f;
import com.mojang.math.Matrix4f;
import com.mojang.math.Vector3f;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

/** Faceted, non-block-shaped Apache silhouette with glazed cockpit, tail rotor and animated main rotor. */
public class ApacheRenderer extends EntityRenderer<ApacheEntity> {
    private static final ResourceLocation TEX = new ResourceLocation("militarymod","textures/entity/vehicle_camo.png");
    public ApacheRenderer(EntityRendererProvider.Context c) { super(c); shadowRadius=1.65F; }

    @Override public void render(ApacheEntity e,float yaw,float partial,PoseStack ps,MultiBufferSource buffers,int light) {
        ps.pushPose();
        ps.translate(0,0.12,0);
        ps.mulPose(Vector3f.YP.rotationDegrees(180-yaw));
        VertexConsumer v=buffers.getBuffer(RenderType.entityCutoutNoCull(TEX));
        PoseStack.Pose pose=ps.last();

        // Main armored fuselage: tapered nose, broad shoulders and narrow rear cabin.
        quad(pose,v,light,0xFF485344,P(-.38f,.55f,-1.85f),P(.38f,.55f,-1.85f),P(.60f,.83f,-.95f),P(-.60f,.83f,-.95f));
        quad(pose,v,light,0xFF59634D,P(-.60f,.83f,-.95f),P(.60f,.83f,-.95f),P(.67f,1.05f,-.10f),P(-.67f,1.05f,-.10f));
        quad(pose,v,light,0xFF414B3E,P(-.67f,1.05f,-.10f),P(.67f,1.05f,-.10f),P(.43f,.90f,1.10f),P(-.43f,.90f,1.10f));
        quad(pose,v,light,0xFF303A32,P(-.38f,.55f,-1.85f),P(-.43f,.90f,1.10f),P(.43f,.90f,1.10f),P(.38f,.55f,-1.85f));
        quad(pose,v,light,0xFF354035,P(-.38f,.55f,-1.85f),P(-.60f,.83f,-.95f),P(-.67f,1.05f,-.10f),P(-.43f,.90f,1.10f));
        quad(pose,v,light,0xFF354035,P(.38f,.55f,-1.85f),P(.60f,.83f,-.95f),P(.67f,1.05f,-.10f),P(.43f,.90f,1.10f));

        // Two-piece armored cockpit glazing, sloped and tinted.
        quad(pose,v,light,0xFF172F3A,P(-.36f,.91f,-1.72f),P(0,.99f,-1.82f),P(0,1.45f,-.98f),P(-.48f,1.36f,-.93f));
        quad(pose,v,light,0xFF1B3742,P(0,.99f,-1.82f),P(.36f,.91f,-1.72f),P(.48f,1.36f,-.93f),P(0,1.45f,-.98f));
        quad(pose,v,light,0xFF243E46,P(-.48f,1.36f,-.93f),P(0,1.45f,-.98f),P(0,1.47f,-.22f),P(-.48f,1.39f,-.20f));
        quad(pose,v,light,0xFF243E46,P(0,1.45f,-.98f),P(.48f,1.36f,-.93f),P(.48f,1.39f,-.20f),P(0,1.47f,-.22f));
        quad(pose,v,light,0xFF59634D,P(-.48f,1.39f,-.20f),P(0,1.47f,-.22f),P(0,1.48f,.35f),P(-.42f,1.36f,.42f));
        quad(pose,v,light,0xFF59634D,P(0,1.47f,-.22f),P(.48f,1.39f,-.20f),P(.42f,1.36f,.42f),P(0,1.48f,.35f));

        // Engine deck and twin exhaust housings.
        box(pose,v,light,0xFF333D34,-.42f,1.03f,.25f,.42f,.26f,.95f);
        tubeZ(pose,v,light,0xFF252A27,-.28f,1.31f,.62f,.13f,.72f,10);
        tubeZ(pose,v,light,0xFF252A27,.28f,1.31f,.62f,.13f,.72f,10);
        // Long tapered tail boom and vertical stabilizer.
        tubeZ(pose,v,light,0xFF505B48,0,1.00f,1.05f,.24f,3.55f,10);
        quad(pose,v,light,0xFF3B4639,P(-.08f,1.02f,3.72f),P(.08f,1.02f,3.72f),P(.13f,2.02f,3.88f),P(-.13f,2.02f,3.88f));
        quad(pose,v,light,0xFF59634D,P(-.13f,2.02f,3.88f),P(.13f,2.02f,3.88f),P(.13f,2.02f,4.05f),P(-.13f,2.02f,4.05f));
        // Horizontal tailplane and end plates.
        box(pose,v,light,0xFF46513F,-.95f,1.08f,3.12f,1.90f,.10f,.32f);
        box(pose,v,light,0xFF3B4639,-.99f,1.05f,3.05f,.12f,.34f,.48f);
        box(pose,v,light,0xFF3B4639,.87f,1.05f,3.05f,.12f,.34f,.48f);

        // Stub wings / weapon pylons, shaped as tapered airfoils.
        wing(pose,v,light,-1.48f,0xFF4A5543);
        wing(pose,v,light,1.48f,0xFF4A5543);
        // Four rocket pods and two compact missile rails.
        pod(pose,v,light,-1.47f,-.48f,0xFF343B32);
        pod(pose,v,light,-1.47f,.54f,0xFF343B32);
        pod(pose,v,light,1.47f,-.48f,0xFF343B32);
        pod(pose,v,light,1.47f,.54f,0xFF343B32);
        // Landing gear struts and wheels.
        strut(pose,v,light,-.57f,-.80f); strut(pose,v,light,.57f,-.80f);
        strut(pose,v,light,-.43f,.92f); strut(pose,v,light,.43f,.92f);

        // Main rotor mast and animated four-blade rotor.
        tubeY(pose,v,light,0xFF242925,0,1.52f,.25f,.09f,.38f,10);
        ps.pushPose(); ps.translate(0,1.93,0.15); ps.mulPose(Vector3f.YP.rotationDegrees(e.getRotorAngle(partial)));
        PoseStack.Pose rp=ps.last();
        for(int i=0;i<4;i++){ ps.pushPose(); ps.mulPose(Vector3f.YP.rotationDegrees(i*90)); blade(ps.last(),v,light); ps.popPose(); }
        ps.popPose();

        // Tail rotor: vertical two-blade assembly, spinning independently.
        tubeX(pose,v,light,0xFF252B26,0,1.60f,3.88f,.055f,.35f,8);
        ps.pushPose(); ps.translate(0,1.60,3.88); ps.mulPose(Vector3f.ZP.rotationDegrees(e.getRotorAngle(partial)*1.8f));
        bladeTail(ps.last(),v,light); ps.popPose();

        // Sensor turret beneath the nose.
        tubeY(pose,v,light,0xFF222A27,0,.50f,-1.48f,.18f,.24f,12);

        // Distinct airframe details for the transport variants.
        if (e instanceof com.example.militarymod.vehicle.ChinookEntity) {
            // CH-47 cargo cabin, rear loading ramp and tandem rotor pylons.
            box(pose,v,light,0xFF4B5745,-.57f,.91f,-.05f,1.14f,.18f,2.10f);
            box(pose,v,light,0xFF30392F,-.48f,.34f,1.92f,.96f,.12f,.88f);
            box(pose,v,light,0xFF65705A,-.46f,.39f,2.30f,.92f,.10f,.68f);
            tubeY(pose,v,light,0xFF252B26,0,1.63f,-1.02f,.10f,.48f,10);
            tubeY(pose,v,light,0xFF252B26,0,1.63f,2.02f,.10f,.48f,10);
            for (int i=0;i<4;i++) {
                ps.pushPose(); ps.translate(0,1.91,-1.02); ps.mulPose(Vector3f.YP.rotationDegrees(e.getRotorAngle(partial)+i*90));
                blade(ps.last(),v,light); ps.popPose();
                ps.pushPose(); ps.translate(0,1.91,2.02); ps.mulPose(Vector3f.YP.rotationDegrees(-e.getRotorAngle(partial)+i*90));
                blade(ps.last(),v,light); ps.popPose();
            }
            for (int side : new int[]{-1,1}) {
                for (int i=0;i<3;i++) box(pose,v,light,0xFF1C343B,side*.586f,1.12f,-.55f+i*.58f,.035f,.24f,.34f);
                tubeZ(pose,v,light,0xFF252B27,side*.78f,.72f,.25f,.075f,.55f,10);
            }
        } else if (e instanceof com.example.militarymod.vehicle.BlackHawkEntity) {
            // UH-60 troop cabin, sliding-door rails and side gun housings.
            box(pose,v,light,0xFF414C3D,0,.82f,.10f,1.20f,.56f,1.72f);
            for (int side : new int[]{-1,1}) {
                box(pose,v,light,0xFF202A25,side*.615f,.98f,.12f,.045f,.42f,1.12f);
                box(pose,v,light,0xFF65705A,side*.65f,1.24f,.12f,.045f,.055f,1.24f);
                tubeZ(pose,v,light,0xFF252B27,side*.82f,.80f,-.02f,.09f,.72f,10);
                tubeX(pose,v,light,0xFF252B27,side*.82f,.80f,-.02f,.09f,.44f,10);
                box(pose,v,light,0xFF333D34,side*.68f,.66f,.10f,.16f,.12f,.34f);
            }
            box(pose,v,light,0xFF46513F,-.72f,.84f,.48f,1.44f,.10f,.24f);
        } else if (e instanceof com.example.militarymod.vehicle.LittleBirdEntity) {
            // MH-6 compact cabin, exposed troop benches and high landing skids.
            box(pose,v,light,0xFF202A25,-.80f,.68f,-.05f,1.60f,.10f,.16f);
            box(pose,v,light,0xFF202A25,-.80f,.68f,.66f,1.60f,.10f,.16f);
            for (int side : new int[]{-1,1}) {
                tubeZ(pose,v,light,0xFF303831,side*.72f,.68f,.28f,.045f,1.30f,8);
                box(pose,v,light,0xFF59634D,side*.70f,.92f,.20f,.20f,.12f,1.12f);
                tubeY(pose,v,light,0xFF252B27,side*.70f,.40f,-.62f,.035f,.54f,8);
                tubeY(pose,v,light,0xFF252B27,side*.70f,.40f,.92f,.035f,.54f,8);
            }
            box(pose,v,light,0xFF30392F,0,.60f,1.10f,.20f,.16f,.76f);
        }
        ps.popPose();
        super.render(e,yaw,partial,ps,buffers,light);
    }

    private static void wing(PoseStack.Pose p,VertexConsumer v,int l,float x,int c){
        quad(p,v,l,c,new float[]{x-.10f,.87f,-.45f},new float[]{x+.10f,.87f,-.45f},new float[]{x+.13f,.82f,.72f},new float[]{x-.13f,.82f,.72f});
        quad(p,v,l,0xFF30392F,new float[]{x-.10f,.87f,-.45f},new float[]{x-.13f,.82f,.72f},new float[]{x-.13f,.72f,.72f},new float[]{x-.10f,.77f,-.45f});
        quad(p,v,l,0xFF30392F,new float[]{x+.10f,.87f,-.45f},new float[]{x+.13f,.82f,.72f},new float[]{x+.13f,.72f,.72f},new float[]{x+.10f,.77f,-.45f});
    }
    private static void pod(PoseStack.Pose p,VertexConsumer v,int l,float x,float z,int c){
        tubeZ(p,v,l,c,x,.68f,z,.105f,.76f,10);
        quad(p,v,l,0xFF92958A,new float[]{x-.07f,.68f,z-.39f},new float[]{x+.07f,.68f,z-.39f},new float[]{x+.07f,.68f,z-.34f},new float[]{x-.07f,.68f,z-.34f});
    }
    private static void strut(PoseStack.Pose p,VertexConsumer v,int l,float x,float z){
        tubeY(p,v,l,0xFF252B26,x,.27f,z,.045f,.50f,8);
        tubeX(p,v,l,0xFF171B19,x,.18f,z,.16f,.12f,10);
    }
    private static void blade(PoseStack.Pose p,VertexConsumer v,int l){
        quad(p,v,l,0xFF252B27,new float[]{-.10f,0,.20f},new float[]{.10f,0,.20f},new float[]{.16f,.01f,5.25f},new float[]{-.16f,.01f,5.25f});
        quad(p,v,l,0xFF414941,new float[]{-.10f,0,.20f},new float[]{-.16f,.01f,5.25f},new float[]{-.13f,-.035f,5.25f},new float[]{-.08f,-.03f,.20f});
    }
    private static void bladeTail(PoseStack.Pose p,VertexConsumer v,int l){
        quad(p,v,l,0xFF252B27,new float[]{-.08f,0,.10f},new float[]{.08f,0,.10f},new float[]{.10f,2.05f,.10f},new float[]{-.10f,2.05f,.10f});
        quad(p,v,l,0xFF252B27,new float[]{-.08f,0,-.10f},new float[]{.08f,0,-.10f},new float[]{.10f,-2.05f,-.10f},new float[]{-.10f,-2.05f,-.10f});
    }
    private static void box(PoseStack.Pose p,VertexConsumer v,int l,int c,float x,float y,float z,float sx,float sy,float sz){
        float a=x-sx/2,b=x+sx/2,d=y-sy/2,e=y+sy/2,f=z-sz/2,g=z+sz/2;
        quad(p,v,l,c,P(a,d,f),P(b,d,f),P(b,e,f),P(a,e,f)); quad(p,v,l,c,P(b,d,g),P(a,d,g),P(a,e,g),P(b,e,g));
        quad(p,v,l,c,P(a,d,g),P(a,d,f),P(a,e,f),P(a,e,g)); quad(p,v,l,c,P(b,d,f),P(b,d,g),P(b,e,g),P(b,e,f));
        quad(p,v,l,c,P(a,e,f),P(b,e,f),P(b,e,g),P(a,e,g)); quad(p,v,l,c,P(a,d,g),P(b,d,g),P(b,d,f),P(a,d,f));
    }
    private static void tubeZ(PoseStack.Pose p,VertexConsumer v,int l,int c,float x,float y,float z,float r,float len,int n){
        for(int i=0;i<n;i++){double a=i*2*Math.PI/n,b=(i+1)*2*Math.PI/n;
            quad(p,v,l,c,P(x+(float)Math.cos(a)*r,y+(float)Math.sin(a)*r,z-len/2),P(x+(float)Math.cos(b)*r,y+(float)Math.sin(b)*r,z-len/2),P(x+(float)Math.cos(b)*r,y+(float)Math.sin(b)*r,z+len/2),P(x+(float)Math.cos(a)*r,y+(float)Math.sin(a)*r,z+len/2));}
    }
    private static void tubeY(PoseStack.Pose p,VertexConsumer v,int l,int c,float x,float y,float z,float r,float len,int n){
        for(int i=0;i<n;i++){double a=i*2*Math.PI/n,b=(i+1)*2*Math.PI/n;
            quad(p,v,l,c,P(x+(float)Math.cos(a)*r,y-len/2,z+(float)Math.sin(a)*r),P(x+(float)Math.cos(b)*r,y-len/2,z+(float)Math.sin(b)*r),P(x+(float)Math.cos(b)*r,y+len/2,z+(float)Math.sin(b)*r),P(x+(float)Math.cos(a)*r,y+len/2,z+(float)Math.sin(a)*r));}
    }
    private static void tubeX(PoseStack.Pose p,VertexConsumer v,int l,int c,float x,float y,float z,float r,float len,int n){
        for(int i=0;i<n;i++){double a=i*2*Math.PI/n,b=(i+1)*2*Math.PI/n;
            quad(p,v,l,c,P(x-len/2,y+(float)Math.cos(a)*r,z+(float)Math.sin(a)*r),P(x+len/2,y+(float)Math.cos(a)*r,z+(float)Math.sin(a)*r),P(x+len/2,y+(float)Math.cos(b)*r,z+(float)Math.sin(b)*r),P(x-len/2,y+(float)Math.cos(b)*r,z+(float)Math.sin(b)*r));}
    }
    private static float[] P(float x,float y,float z){return new float[]{x,y,z};}
    private static void quad(PoseStack.Pose p,VertexConsumer v,int l,int c,float[] a,float[] b,float[] d,float[] e){tri(p,v,l,c,a,b,d);tri(p,v,l,c,a,d,e);}
    private static void tri(PoseStack.Pose p,VertexConsumer v,int l,int c,float[] a,float[] b,float[] d){
        float ux=b[0]-a[0],uy=b[1]-a[1],uz=b[2]-a[2],vx=d[0]-a[0],vy=d[1]-a[1],vz=d[2]-a[2];
        float nx=uy*vz-uz*vy,ny=uz*vx-ux*vz,nz=ux*vy-uy*vx,ln=(float)Math.sqrt(nx*nx+ny*ny+nz*nz);if(ln<1e-6)return;nx/=ln;ny/=ln;nz/=ln;
        vert(p,v,l,c,a,nx,ny,nz);vert(p,v,l,c,b,nx,ny,nz);vert(p,v,l,c,d,nx,ny,nz);
    }
    private static void vert(PoseStack.Pose p,VertexConsumer v,int l,int c,float[] a,float nx,float ny,float nz){
        Matrix4f m=p.pose();Matrix3f n=p.normal();
        v.vertex(m,a[0],a[1],a[2]).color((c>>16)&255,(c>>8)&255,c&255,(c>>>24)&255).uv(a[0]*.22f+.5f, a[2]*.22f+.5f)
         .overlayCoords(OverlayTexture.NO_OVERLAY).uv2(l).normal(n,nx,ny,nz).endVertex();
    }
    @Override public ResourceLocation getTextureLocation(ApacheEntity e){return TEX;}
}
