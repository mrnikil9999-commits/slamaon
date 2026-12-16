package dev.slamaon.menu;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;

/** Sharp source artwork reconstructed from the user's designer reference. No pre-rendered labels. */
public final class DesignerAtlas {
    public enum Card {
        PLAY(0,0,1536,256), NETWORK(0,256,512,160), WARDROBE(512,256,512,160), SINGLE(1024,256,512,160),
        MODS(0,416,256,256), SETTINGS(256,416,256,256), CORAL(512,416,256,256), TEAL(768,416,256,256),
        UPDATES(1024,416,512,256), DEVELOPER(48,672,768,208), PENCIL(832,672,192,192),
        VERSION(1024,672,512,96), SERVER(1024,768,512,96);
        final int x,y,w,h;
        Card(int x,int y,int w,int h) {this.x=x;this.y=y;this.w=w;this.h=h;}
    }
    public static void draw(GuiGraphicsExtractor g,Card c,int x,int y,int w,int h,float alpha) {
        if (!MenuArt.textureReady(MenuArt.DESIGNER)) return;
        g.blit(RenderPipelines.GUI_TEXTURED,MenuArt.DESIGNER,x,y,c.x,c.y,w,h,c.w,c.h,1536,1024,MenuArt.fade(0xffffffff,alpha));
    }
    public static int badgeWidth(int logoWidth) { return Math.round(logoWidth*.72f); }
    public static int badgeHeight(int logoWidth) { return Math.round(badgeWidth(logoWidth)*.25f); }
    public static void developer(GuiGraphicsExtractor g,int cx,int y,int logoWidth) {
        int w=badgeWidth(logoWidth),h=badgeHeight(logoWidth);
        draw(g,Card.DEVELOPER,cx-w/2,y,w,h,1);
        // Text fits the central emerald inset, excluding gold scrollwork and the bevel.
        float boxW=w*.44f,boxH=h*.40f,boxY=y+h*.30f,padding=1.1f,gap=1.0f;
        int lineWidth=Math.max(MenuArt.width("Разработчик"),MenuArt.width("Саламон"));
        float scale=Math.min(.78f,Math.min((boxW-4)/lineWidth,(boxH-padding*2-gap)/18));
        float lineHeight=9*scale,blockHeight=lineHeight*2+gap;
        float textY=boxY+(boxH-blockHeight)/2+1.0f;
        MenuArt.text(g,"Разработчик",cx,textY,scale,0xffffefb8,true);
        MenuArt.text(g,"Саламон",cx,textY+lineHeight+gap,scale,0xffffefb8,true);
    }
}
