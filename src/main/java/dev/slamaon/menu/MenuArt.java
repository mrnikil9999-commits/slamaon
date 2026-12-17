package dev.slamaon.menu;

import dev.slamaon.menu.mixin.TextureReadinessAccessor;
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
    public static final Identifier BACKGROUND = id("winter_forest");
    public static final Identifier DESIGNER = id("designer_atlas");
    public static final Identifier WHITE = id("white");
    public static final Identifier LOADING = id("loading");
    public static final Identifier WINTER_TRIM = id("winter_trim");

    // Keep the vanilla identifier: the active ResourceManager (including resource packs)
    // owns this texture. Do not register it as a mod-owned SimpleTexture.
    public static final Identifier LOGO = Identifier.withDefaultNamespace("textures/gui/title/minecraft.png");

    public static Identifier id(String name) { return Identifier.fromNamespaceAndPath("slamaon", "textures/gui/" + name + ".png"); }

    public static void registerEarlyTextures(TextureManager manager) {
        List<Identifier> textures=new ArrayList<>(List.of(BACKGROUND, LOADING, DESIGNER, WHITE, WINTER_TRIM, WinterPanel.NIGHT, WinterPanel.STAR));
        for(String name:BedrockAssets.SIZES.keySet()) textures.add(BedrockAssets.id(name));
        for (Identifier id : textures) {
            manager.registerAndLoad(id, new SimpleTexture(id) {
                @Override public TextureContents loadContents(ResourceManager resources) throws IOException {
                    // The initial loading screen may precede Fabric's resource mount.
                    // On every subsequent reload prefer the active pack stack.
                    var resource=resources.getResource(id);
                    try (InputStream stream=resource.isPresent() ? resource.get().open() :
                            MenuArt.class.getResourceAsStream("/assets/slamaon/"+id.getPath())) {
                        if (stream==null) throw new IOException("Missing menu artwork: "+id);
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
    public static boolean textureReady(Identifier id) {
        var texture = Minecraft.getInstance().getTextureManager().getTexture(id);
        var view = ((TextureReadinessAccessor) (Object) texture).slamaon$getTextureViewIfInitialized();
        return view != null && !view.isClosed();
    }

    public static void image(GuiGraphicsExtractor g, Identifier texture, int x, int y, int w, int h) {
        image(g,texture,x,y,w,h,1);
    }
    public static void image(GuiGraphicsExtractor g, Identifier texture, int x, int y, int w, int h, float opacity) {
        if (w <= 0 || h <= 0 || opacity <= 0 || !textureReady(texture)) return;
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
        logo(g, cx, y, width, 1);
    }
    public static void logo(GuiGraphicsExtractor g, int cx, int y, int width, float opacity) {
        if (width <= 0) return;
        int left = cx - width / 2;
        image(g, LOGO, left, y, width, width * 44 / 256, opacity);
        image(g, WINTER_TRIM, left, y - width * 23 / 256, width, width * 66 / 256, opacity);
        double t = time();
        for (int i=0;i<5;i++) {
            float pulse = (float)Math.max(0, Math.sin(t*1.65+i*3.7));
            int size = 3 + Math.round(5*pulse);
            image(g, WinterPanel.STAR, left+width*(9+20*i)/100-size/2,
                y-width*(i%2+1)/100-size/2,size,size,pulse*opacity);
        }
    }
}
