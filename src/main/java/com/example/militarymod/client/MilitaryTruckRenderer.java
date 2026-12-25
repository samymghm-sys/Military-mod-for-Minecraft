package com.example.militarymod.client;

import com.example.militarymod.vehicle.MilitaryTruckEntity;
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

/**
 * Faceted military cargo truck mesh with an extended open cargo bed.
 */
public class MilitaryTruckRenderer extends EntityRenderer<MilitaryTruckEntity> {
    private static final ResourceLocation TEXTURE =
            new ResourceLocation("militarymod", "textures/entity/vehicle_camo.png");

    public MilitaryTruckRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 1.0F;
    }

    @Override
    public void render(MilitaryTruckEntity entity, float entityYaw, float partialTick, PoseStack stack,
                       MultiBufferSource buffers, int light) {
        stack.pushPose();
        stack.translate(0.0D, 0.18D, 0.0D);
        stack.mulPose(com.mojang.math.Vector3f.YP.rotationDegrees(180.0F - entityYaw));
        VertexConsumer out = buffers.getBuffer(RenderType.entityCutoutNoCull(TEXTURE));
        PoseStack.Pose pose = stack.last();

        // Lower armored chassis and sloped hood.
        quad(pose, out, light, 0xFF45533A, p(-0.78F,0.38F,-1.18F), p(0.78F,0.38F,-1.18F), p(0.82F,0.63F,-0.72F), p(-0.82F,0.63F,-0.72F));
        quad(pose, out, light, 0xFF596747, p(-0.82F,0.63F,-0.72F), p(0.82F,0.63F,-0.72F), p(0.70F,0.82F,-0.12F), p(-0.70F,0.82F,-0.12F));
        quad(pose, out, light, 0xFF3D4934, p(-0.82F,0.38F,-0.72F), p(-0.82F,0.63F,-0.72F), p(-0.70F,0.82F,-0.12F), p(-0.70F,0.42F,0.98F));
        quad(pose, out, light, 0xFF3D4934, p(0.82F,0.38F,-0.72F), p(0.82F,0.63F,-0.72F), p(0.70F,0.82F,-0.12F), p(0.70F,0.42F,0.98F));
        quad(pose, out, light, 0xFF4D5B3D, p(-0.70F,0.42F,0.98F), p(0.70F,0.42F,0.98F), p(0.78F,0.62F,1.18F), p(-0.78F,0.62F,1.18F));

        // Cabin: angled windshield, roof and rear glass.
        quad(pose, out, light, 0xFF263A40, p(-0.64F,0.86F,-0.18F), p(0.64F,0.86F,-0.18F), p(0.58F,1.34F,0.20F), p(-0.58F,1.34F,0.20F));
        quad(pose, out, light, 0xFF596747, p(-0.58F,1.34F,0.20F), p(0.58F,1.34F,0.20F), p(0.58F,1.36F,0.82F), p(-0.58F,1.36F,0.82F));
        quad(pose, out, light, 0xFF24383D, p(-0.58F,1.34F,0.82F), p(0.58F,1.34F,0.82F), p(0.64F,0.83F,1.05F), p(-0.64F,0.83F,1.05F));
        quad(pose, out, light, 0xFF536044, p(-0.70F,0.82F,-0.12F), p(-0.64F,0.86F,-0.18F), p(-0.58F,1.34F,0.20F), p(-0.58F,1.34F,0.82F));
        quad(pose, out, light, 0xFF536044, p(0.70F,0.82F,-0.12F), p(0.64F,0.86F,-0.18F), p(0.58F,1.34F,0.20F), p(0.58F,1.34F,0.82F));

        // Side windows, doors, handles and armor strips.
        quad(pose, out, light, 0xFF20343A, p(-0.724F,0.91F,0.02F), p(-0.724F,1.27F,0.27F), p(-0.724F,1.27F,0.70F), p(-0.724F,0.91F,0.87F));
        quad(pose, out, light, 0xFF20343A, p(0.724F,0.91F,0.02F), p(0.724F,1.27F,0.27F), p(0.724F,1.27F,0.70F), p(0.724F,0.91F,0.87F));
        quad(pose, out, light, 0xFF66734D, p(-0.83F,0.48F,-0.05F), p(-0.83F,0.48F,0.78F), p(-0.73F,0.84F,0.82F), p(-0.73F,0.84F,-0.05F));
        quad(pose, out, light, 0xFF66734D, p(0.83F,0.48F,-0.05F), p(0.83F,0.48F,0.78F), p(0.73F,0.84F,0.82F), p(0.73F,0.84F,-0.05F));
        quad(pose, out, light, 0xFF242A24, p(-0.845F,0.64F,0.22F), p(-0.845F,0.68F,0.22F), p(-0.845F,0.68F,0.38F), p(-0.845F,0.64F,0.38F));
        quad(pose, out, light, 0xFF242A24, p(0.845F,0.64F,0.22F), p(0.845F,0.68F,0.22F), p(0.845F,0.68F,0.38F), p(0.845F,0.64F,0.38F));

        // Front grille, vertical slats, headlights and heavy bumpers.
        quad(pose, out, light, 0xFF20251F, p(-0.42F,0.43F,-1.205F), p(0.42F,0.43F,-1.205F), p(0.42F,0.69F,-1.205F), p(-0.42F,0.69F,-1.205F));
        for (int i=0;i<7;i++) {
            float x=-0.34F+i*0.113F;
            quad(pose,out,light,0xFF89917C,p(x,0.45F,-1.214F),p(x+0.025F,0.45F,-1.214F),p(x+0.025F,0.67F,-1.214F),p(x,0.67F,-1.214F));
        }
        quad(pose,out,light,0xFFE0D8A2,p(-0.70F,0.62F,-1.20F),p(-0.49F,0.62F,-1.20F),p(-0.49F,0.76F,-1.20F),p(-0.70F,0.76F,-1.20F));
        quad(pose,out,light,0xFFE0D8A2,p(0.49F,0.62F,-1.20F),p(0.70F,0.62F,-1.20F),p(0.70F,0.76F,-1.20F),p(0.49F,0.76F,-1.20F));
        quad(pose,out,light,0xFF252B25,p(-0.88F,0.34F,-1.25F),p(0.88F,0.34F,-1.25F),p(0.88F,0.45F,-1.25F),p(-0.88F,0.45F,-1.25F));

        // Extended cargo chassis, tall sideboards, tailgate and canvas-covered supply load.
        quad(pose,out,light,0xFF46533A,p(-0.76F,0.42F,0.18F),p(0.76F,0.42F,0.18F),p(0.76F,0.56F,2.08F),p(-0.76F,0.56F,2.08F));
        quad(pose,out,light,0xFF596747,p(-0.80F,0.56F,0.18F),p(-0.80F,1.30F,0.18F),p(-0.80F,1.30F,2.08F),p(-0.80F,0.56F,2.08F));
        quad(pose,out,light,0xFF596747,p(0.80F,0.56F,0.18F),p(0.80F,1.30F,0.18F),p(0.80F,1.30F,2.08F),p(0.80F,0.56F,2.08F));
        quad(pose,out,light,0xFF4A573D,p(-0.80F,0.56F,2.08F),p(-0.80F,1.30F,2.08F),p(0.80F,1.30F,2.08F),p(0.80F,0.56F,2.08F));
        quad(pose,out,light,0xFF394632,p(-0.80F,1.30F,0.18F),p(0.80F,1.30F,0.18F),p(0.80F,1.30F,2.08F),p(-0.80F,1.30F,2.08F));
        // Canvas roof over the load area.
        quad(pose,out,light,0xFF65704C,p(-0.72F,1.82F,0.30F),p(0.72F,1.82F,0.30F),p(0.72F,1.82F,1.98F),p(-0.72F,1.82F,1.98F));
        quad(pose,out,light,0xFF4A563B,p(-0.72F,1.30F,0.30F),p(-0.72F,1.82F,0.30F),p(-0.72F,1.82F,1.98F),p(-0.72F,1.30F,1.98F));
        quad(pose,out,light,0xFF4A563B,p(0.72F,1.30F,0.30F),p(0.72F,1.82F,0.30F),p(0.72F,1.82F,1.98F),p(0.72F,1.30F,1.98F));
        // Reinforced bed rails.
        for (int i=0;i<5;i++) {
            float z=0.35F+i*0.40F;
            quad(pose,out,light,0xFF30392B,p(-0.815F,0.68F,z),p(-0.815F,0.74F,z),p(-0.815F,0.74F,z+0.035F),p(-0.815F,0.68F,z+0.035F));
            quad(pose,out,light,0xFF30392B,p(0.815F,0.68F,z),p(0.815F,0.74F,z),p(0.815F,0.74F,z+0.035F),p(0.815F,0.68F,z+0.035F));
        }

        // Four segmented rubber tires with recessed hubs and central caps.
        float wheelAngle = entity.getWheelAngle(partialTick);
        wheelRotated(stack,out,light,-0.88F,0.48F,-0.78F,wheelAngle);
        wheelRotated(stack,out,light, 0.88F,0.48F,-0.78F,wheelAngle);
        wheelRotated(stack,out,light,-0.88F,0.48F, 0.78F,wheelAngle);
        wheelRotated(stack,out,light, 0.88F,0.48F, 0.78F,wheelAngle);

        // Roof rack, antenna and rear spare-wheel carrier.
        quad(pose,out,light,0xFF30372B,p(-0.52F,1.39F,0.24F),p(0.52F,1.39F,0.24F),p(0.52F,1.39F,0.77F),p(-0.52F,1.39F,0.77F));
        quad(pose,out,light,0xFF252A24,p(-0.48F,1.42F,0.28F),p(0.48F,1.42F,0.28F),p(0.48F,1.42F,0.32F),p(-0.48F,1.42F,0.32F));
        quad(pose,out,light,0xFF252A24,p(-0.48F,1.42F,0.69F),p(0.48F,1.42F,0.69F),p(0.48F,1.42F,0.73F),p(-0.48F,1.42F,0.73F));
        quad(pose,out,light,0xFF252A24,p(0.42F,1.42F,0.30F),p(0.46F,1.42F,0.30F),p(0.46F,1.42F,0.72F),p(0.42F,1.42F,0.72F));

        stack.popPose();
        super.render(entity, entityYaw, partialTick, stack, buffers, light);
    }

    private static void wheelRotated(PoseStack stack, VertexConsumer out, int light, float x, float y, float z, float angle) {
        stack.pushPose();
        stack.translate(x, y, z);
        stack.mulPose(com.mojang.math.Vector3f.XP.rotationDegrees(angle));
        stack.translate(-x, -y, -z);
        wheel(stack.last(), out, light, x, y, z);
        stack.popPose();
    }

    private static void wheel(PoseStack.Pose pose, VertexConsumer out, int light, float x, float y, float z) {
        final int segments=16;
        float radius=0.37F, halfWidth=0.16F;
        for(int i=0;i<segments;i++) {
            double a=i*Math.PI*2/segments, b=(i+1)*Math.PI*2/segments;
            float y1=y+(float)Math.cos(a)*radius, z1=z+(float)Math.sin(a)*radius;
            float y2=y+(float)Math.cos(b)*radius, z2=z+(float)Math.sin(b)*radius;
            quad(pose,out,light,0xFF171A18,
                p(x-halfWidth,y1,z1),p(x+halfWidth,y1,z1),p(x+halfWidth,y2,z2),p(x-halfWidth,y2,z2));
            triangle(pose,out,light,0xFF59605A,p(x+halfWidth*1.02F,y,z),p(x+halfWidth*1.02F,y1*0.78F+y*0.22F,z1*0.78F+z*0.22F),p(x+halfWidth*1.02F,y2*0.78F+y*0.22F,z2*0.78F+z*0.22F));
            triangle(pose,out,light,0xFF59605A,p(x-halfWidth*1.02F,y,z),p(x-halfWidth*1.02F,y2*0.78F+y*0.22F,z2*0.78F+z*0.22F),p(x-halfWidth*1.02F,y1*0.78F+y*0.22F,z1*0.78F+z*0.22F));
        }
        // Hub ring and central cap.
        cylinderX(pose,out,light,x-halfWidth*1.04F,x+halfWidth*1.04F,y,z,0.19F,0xFF899084,12);
        cylinderX(pose,out,light,x-halfWidth*1.10F,x+halfWidth*1.10F,y,z,0.075F,0xFF303630,12);
    }

    private static void cylinderX(PoseStack.Pose pose, VertexConsumer out, int light,
                                  float x1,float x2,float cy,float cz,float r,int color,int n) {
        for(int i=0;i<n;i++) {
            double a=i*Math.PI*2/n,b=(i+1)*Math.PI*2/n;
            float y1=cy+(float)Math.cos(a)*r,z1=cz+(float)Math.sin(a)*r;
            float y2=cy+(float)Math.cos(b)*r,z2=cz+(float)Math.sin(b)*r;
            quad(pose,out,light,color,p(x1,y1,z1),p(x2,y1,z1),p(x2,y2,z2),p(x1,y2,z2));
        }
    }

    private static float[] p(float x,float y,float z) { return new float[]{x,y,z}; }

    private static void quad(PoseStack.Pose pose, VertexConsumer out, int light, int color,
                             float[] a,float[] b,float[] c,float[] d) {
        triangle(pose,out,light,color,a,b,c);
        triangle(pose,out,light,color,a,c,d);
    }

    private static void triangle(PoseStack.Pose pose, VertexConsumer out, int light, int color,
                                 float[] a,float[] b,float[] c) {
        float ux=b[0]-a[0], uy=b[1]-a[1], uz=b[2]-a[2];
        float vx=c[0]-a[0], vy=c[1]-a[1], vz=c[2]-a[2];
        float nx=uy*vz-uz*vy, ny=uz*vx-ux*vz, nz=ux*vy-uy*vx;
        float len=(float)Math.sqrt(nx*nx+ny*ny+nz*nz);
        if(len<1.0E-6F) return;
        nx/=len; ny/=len; nz/=len;
        vertex(pose,out,light,color,a,nx,ny,nz);
        vertex(pose,out,light,color,b,nx,ny,nz);
        vertex(pose,out,light,color,c,nx,ny,nz);
    }

    private static void vertex(PoseStack.Pose pose, VertexConsumer out, int light, int color,
                               float[] v,float nx,float ny,float nz) {
        Matrix4f matrix=pose.pose();
        Matrix3f normal=pose.normal();
        out.vertex(matrix,v[0],v[1],v[2])
           .color((color>>16)&255,(color>>8)&255,color&255,(color>>>24)&255)
           .uv(v[0]*0.22F+0.5F, v[2]*0.22F+0.5F)
           .overlayCoords(OverlayTexture.NO_OVERLAY)
           .uv2(light)
           .normal(normal,nx,ny,nz)
           .endVertex();
    }

    @Override
    public ResourceLocation getTextureLocation(MilitaryTruckEntity entity) { return TEXTURE; }
}
