package com.example.militarymod.client;

import com.example.militarymod.network.MissionNetwork;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.TextComponent;

/** Five server-validated campaign epilogues. */
public final class CampaignEndingScreen extends Screen {
    private static final String[][] ENDINGS = {
            {"heroic_dawn","HEROIC DAWN","The convoy and the team make it home."},
            {"broken_shield","BROKEN SHIELD","The convoy is lost, but the team survives."},
            {"last_stand","LAST STAND","The team sacrifices its future to protect the evacuees."},
            {"shadow_protocol","SHADOW PROTOCOL","The hidden truth behind the operation is exposed."},
            {"home_together","HOME TOGETHER","The team, convoy and allied community return together."}
    };

    public CampaignEndingScreen() { super(new TextComponent("Choose the Epilogue")); }

    @Override protected void init() {
        clearWidgets();
        int w=Math.min(320,width-24), x=(width-w)/2;
        int h=Math.min(30,Math.max(22,(height-90)/5));
        int top=Math.max(48,(height-h*5)/2);
        for(int i=0;i<ENDINGS.length;i++){
            final String id=ENDINGS[i][0];
            addRenderableWidget(new Button(x,top+i*h,w,h-2,new TextComponent(ENDINGS[i][1]),
                    b->{ MissionNetwork.chooseEnding(id); onClose(); }));
        }
        addRenderableWidget(new Button(x, height - 52, w, 20, new TextComponent("OPEN OPERATIONS BOARD"),\n                b -> MissionNetwork.openOperationsBoard()));\n        addRenderableWidget(new Button(x,height-28,w,20,new TextComponent("BACK TO CAMPAIGN"),
                b->minecraft.setScreen(new StoryCampaignScreen())));
    }

    @Override public void render(PoseStack pose,int mx,int my,float partial){
        renderBackground(pose);
        fill(pose,0,0,width,height,0xEF080F18);
        fill(pose,0,0,width,3,0xFFFFC66D);
        drawCenteredString(pose,font,"IRON HORIZON  //  FINAL DEBRIEF",width/2,18,0xFFFFD28A);
        drawCenteredString(pose,font,"YOUR DECISIONS DEFINE THE EPILOGUE",width/2,36,0xFFFFFFFF);
        super.render(pose,mx,my,partial);
    }
    @Override public boolean isPauseScreen(){return false;}
}
