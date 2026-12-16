package dev.slamaon.menu;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.renderer.rendertype.RenderTypes;

/**
 * An extruded, beveled ice arrow for the Play button.
 *
 * The dark outer prism gives the icon depth; the inset front prism forms a
 * bright glacial face. Small snow highlights catch the light when the button
 * is hovered. All pieces are one model so the GUI skin renderer submits one
 * consistent 3D surface.
 */
public final class PlayIcon3D {
    private static final float[] ROW_WIDTHS={2,6,10,14,14,10,6,2};
    private static final Model.Simple MODEL=create();

    private static Model.Simple create() {
        var mesh=new MeshDefinition();
        var root=mesh.getRoot();

        var body=CubeListBuilder.create();
        for(int row=0;row<ROW_WIDTHS.length;row++) {
            body.texOffs(0,row*8).addBox(
                -8,-8+row*2,-1.5f,
                ROW_WIDTHS[row],2,3
            );
        }
        root.addOrReplaceChild("ice_extrusion",body,PartPose.ZERO);

        var face=CubeListBuilder.create();
        for(int row=0;row<ROW_WIDTHS.length;row++) {
            float faceWidth=Math.max(.65f,ROW_WIDTHS[row]-1.5f);
            face.texOffs(0,64+row*6).addBox(
                -7.25f,-7.95f+row*2,-2.65f,
                faceWidth,1.9f,1.15f
            );
        }
        root.addOrReplaceChild("glacier_face",face,PartPose.ZERO);

        var snow=CubeListBuilder.create().texOffs(0,112);
        snow.addBox(-6.5f,-6.8f,-4.0f,2.4f,.55f,.35f);
        snow.addBox(-2.8f,-5.75f,-4.0f,2.4f,.55f,.35f);
        snow.addBox(.8f,-4.7f,-4.0f,2.0f,.55f,.35f);
        snow.addBox(-5.4f,-2.5f,-4.0f,.75f,.75f,.3f);
        snow.addBox(1.0f,1.0f,-4.0f,.55f,.55f,.3f);
        root.addOrReplaceChild("snow_glints",snow,PartPose.ZERO);

        return new Model.Simple(
            LayerDefinition.create(mesh,64,128).bakeRoot(),
            RenderTypes::entityTranslucent
        );
    }

    public static void draw(GuiGraphicsExtractor g,int x,int y,int size,float hover) {
        if (!MenuArt.textureReady(MenuArt.PLAY_ICON)) return;
        double t=MenuArt.time();
        float yaw=18+(float)Math.sin(t*.72)*1.6f+hover*11;
        float pitch=-6+(float)Math.cos(t*.9)*.8f-hover*2.5f;
        float roll=-1.0625f+hover*1.25f;
        int bob=Math.round((float)Math.sin(t*1.7)*.35f-hover*.35f);
        g.skin(MODEL,MenuArt.PLAY_ICON,.97f*size/2.125f,pitch,yaw,roll,
            x,y+bob,x+size,y+size);
    }
}