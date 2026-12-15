package dev.slamaon.menu;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.renderer.rendertype.RenderTypes;

/** A real lit, extruded voxel triangle, rendered through Minecraft's GUI model renderer. */
public final class PlayIcon3D {
    private static final Model.Simple MODEL=create();
    private static Model.Simple create() {
        var mesh=new MeshDefinition();var cubes=CubeListBuilder.create().texOffs(0,0);
        for(int row=0;row<16;row++) {
            float w=2+2*(7.5f-Math.abs(row-7.5f));
            cubes.addBox(-8,-8+row*2,-1.5f,w,2,3);
        }
        mesh.getRoot().addOrReplaceChild("arrow",cubes,PartPose.ZERO);
        return new Model.Simple(LayerDefinition.create(mesh,1,1).bakeRoot(),RenderTypes::entityTranslucent);
    }
    public static void draw(GuiGraphicsExtractor g,int x,int y,int size,float hover) {
        float turn=18+(float)Math.sin(MenuArt.time()*.8)*4+hover*9;
        g.skin(MODEL,MenuArt.WHITE,.97f*size/2.125f,-5,turn,-1.0625f,x,y,x+size,y+size);
    }
}
