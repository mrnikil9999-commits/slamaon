package dev.slamaon.menu;

import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FontDescription;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.texture.SimpleTexture;
import net.minecraft.client.renderer.texture.TextureContents;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;
import com.mojang.blaze3d.platform.NativeImage;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

public final class MenuArt {
    public static volatile int backgroundWidth=1672,backgroundHeight=941;
    public static final Identifier BACKGROUND = id("sakura");
    public static final Identifier DESIGNER = id("designer_atlas");
    public static final Identifier WHITE = id("white");
    public static final Identifier LOADING = id("loading");
    public static final Identifier PLAY_ICON = id("play_icon_ice");

    // Keep the vanilla identifier: the active ResourceManager (including resource packs)
    // owns this texture. Do not register it as a mod-owned SimpleTexture.
    public static final Identifier LOGO = Identifier.withDefaultNamespace("textures/gui/title/minecraft.png");

    public static Identifier id(String name) { return Identifier.fromNamespaceAndPath("slamaon", "textures/gui/" + name + ".png"); }

    public static void registerEarlyTextures(TextureManager manager) {
        List<Identifier> textures=new ArrayList<>(List.of(BACKGROUND, LOADING, DESIGNER, WHITE, PLAY_ICON));
        for(String name:BedrockAssets.SIZES.keySet()) textures.add(BedrockAssets.id(name));
        for (Identifier id : textures) {
            manager.registerAndLoad(id, new SimpleTexture(id) {
                @Override public TextureContents loadContents(ResourceManager resources) throws IOException {
                    // Resolve through Minecraft's resource stack so resource packs can override
                    // the mod's GUI artwork without depending on the mod class loader.
                    var resource=resources.getResource(id)
                        .orElseThrow(() -> new IOException("Missing menu artwork: " + id));
                    try (InputStream stream=resource.open()) {
                        NativeImage image=NativeImage.read(stream);
                        if(id.equals(BACKGROUND)){backgroundWidth=image.getWidth();backgroundHeight=image.getHeight();}
                        return new TextureContents(image,null);
                    }
                }
            });
        }
    }

    private static long lastClock=System.nanoTime();
    private static double clock;
    public static synchronized double time() {
        long now=System.nanoTime();
        if(SlamaonClient.settings.animations) clock+=Math.min(.1,(now-lastClock)/1e9);
        lastClock=now;return clock;
    }
    public static Component component(String text) { return Component.literal(text).withStyle(s->s.withFont(new FontDescription.Resource(Identifier.fromNamespaceAndPath("slamaon","bedrock")))); }
    public static int width(String text) { return Minecraft.getInstance().font.width(component(text)); }
    public static void image(GuiGraphicsExtractor g, Identifier texture, int x, int y, int w, int h) {
        image(g,texture,x,y,w,h,1);
    }
    public static void image(GuiGraphicsExtractor g, Identifier texture, int x, int y, int w, int h, float opacity) {
        g.blit(RenderPipelines.GUI_TEXTURED,texture,x,y,0,0,w,h,1,1,1,1,fade(0xffffffff,opacity));
    }
    public static int fade(int color,float opacity) { return ((int)((color>>>24)*Math.clamp(opacity,0,1))<<24)|(color&0xffffff); }
    public static void icon(GuiGraphicsExtractor g, int index, int x, int y, int size) {
        BedrockAssets.icon(g,index,x,y,size);
    }

    public static void text(GuiGraphicsExtractor g, String text, float x, float y, float scale, int color, boolean centered) {
        var font = Minecraft.getInstance().font;
        g.pose().pushMatrix();
        g.pose().translate(x, y);
        g.pose().scale(scale, scale);
        g.text(font, component(text), centered ? -width(text) / 2 : 0, 0, color, true);
        g.pose().popMatrix();
    }
    public static void frame(GuiGraphicsExtractor g, int x, int y, int w, int h, int fill, int edge) {
        g.fill(x + 2, y + 3, x + w - 2, y + h + 3, 0x80020c15);
        g.fill(x + 2, y, x + w - 2, y + h, fill);
        g.fill(x, y + 2, x + w, y + h - 2, fill);
        g.horizontalLine(x + 2, x + w - 3, y, edge);
        g.horizontalLine(x + 2, x + w - 3, y + h - 1, edge);
        g.verticalLine(x, y + 1, y + h - 2, edge);
        g.verticalLine(x + w - 1, y + 1, y + h - 2, edge);
    }
    public static void logo(GuiGraphicsExtractor g, int cx, int y, int width) {
        int height=width*44/256;
        int left=cx-width/2;
        image(g,LOGO,left,y,width,height);

        // A crisp snow cap and short icicles sit on the vanilla logo without replacing
        // its texture, preserving the original art and resource-pack compatibility.
        for(int i=0;i<23;i++) {
            int sx=left+3+i* Math.max(1,(width-8)/23);
            int sw=Math.max(2,width/27);
            int capY=y+1+(i%4==0?0:i%3==0?2:1);
            g.fill(sx,capY,sx+sw,capY+2,0xfff7fcff);
            if(sw>3)g.fill(sx+1,capY+2,sx+sw-1,capY+4,0xffd9efff);
            if(i%4==1) {
                int drop=2+(i%3);
                g.fill(sx+sw-2,capY+3,sx+sw,capY+3+drop,0xffc5e8fb);
            }
        }
        g.horizontalLine(left+width/12,left+width-width/12,y+height-2,0x88d7f0ff);
    }
}