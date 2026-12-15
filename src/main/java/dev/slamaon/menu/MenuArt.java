package dev.slamaon.menu;

import net.minecraft.client.Minecraft;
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

public final class MenuArt {
    public static final Identifier BACKGROUND = id("sakura");
    public static final Identifier ICONS = id("icons");
    public static final Identifier AVATARS = id("avatars");
    public static final Identifier LOADING = id("loading");
    public static final Identifier LOGO = Identifier.withDefaultNamespace("textures/gui/title/minecraft.png");
    public static Identifier id(String name) { return Identifier.fromNamespaceAndPath("slamaon", "textures/gui/" + name + ".png"); }
    public static void registerEarlyTextures(TextureManager manager) {
        // Classpath loading is deliberate: this also works before the first resource reload finishes.
        for (Identifier id : new Identifier[]{BACKGROUND, ICONS, AVATARS, LOADING}) {
            manager.registerAndLoad(id, new SimpleTexture(id) {
                @Override public TextureContents loadContents(ResourceManager resources) throws IOException {
                    String path = "/assets/" + id.getNamespace() + "/" + id.getPath();
                    try (InputStream stream = MenuArt.class.getResourceAsStream(path)) {
                        if (stream == null) throw new IOException("Missing menu artwork: " + path);
                        return new TextureContents(NativeImage.read(stream), null);
                    }
                }
            });
        }
    }
    public static double time() { return SlamaonClient.settings.animations ? System.nanoTime() / 1_000_000_000.0 : 0; }
    public static void image(GuiGraphicsExtractor g, Identifier texture, int x, int y, int w, int h) {
        image(g,texture,x,y,w,h,1);
    }
    public static void image(GuiGraphicsExtractor g, Identifier texture, int x, int y, int w, int h, float opacity) {
        g.blit(RenderPipelines.GUI_TEXTURED,texture,x,y,0,0,w,h,1,1,1,1,fade(0xffffffff,opacity));
    }
    public static int fade(int color,float opacity) { return ((int)((color>>>24)*Math.clamp(opacity,0,1))<<24)|(color&0xffffff); }
    public static void icon(GuiGraphicsExtractor g, int index, int x, int y, int size) {
        g.blit(ICONS, x, y, x + size, y + size, index / 12f, (index + 1) / 12f, 0, 1);
    }
    public static void avatar(GuiGraphicsExtractor g, int x, int y, int size, int variant) {
        double t = time();
        int bob = (int)Math.round(Math.sin(t * 1.8) * 2);
        g.fill(x + size / 5, y + size + 3, x + size * 4 / 5, y + size + 5, 0x44061515);
        g.blit(AVATARS, x, y + bob, x + size, y + bob + size, variant / 3f, (variant + 1) / 3f, 0, 1);
    }
    public static void text(GuiGraphicsExtractor g, String text, float x, float y, float scale, int color, boolean centered) {
        var font = Minecraft.getInstance().font;
        g.pose().pushMatrix();
        g.pose().translate(x, y);
        g.pose().scale(scale, scale);
        g.text(font, text, centered ? -font.width(text) / 2 : 0, 0, color, true);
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
        float scale=width/245f;
        g.pose().pushMatrix();g.pose().translate(cx,y);g.pose().scale(scale,scale);
        image(g, LOGO, -122, 0, 245, 42);
        int badgeW=98,by=35;
        frame(g,-badgeW/2,by,badgeW,21,0xff195679,0xff8be1f7);
        g.fillGradient(-badgeW/2+2,by+2,badgeW/2-2,by+10,0xff368ab5,0xff1a5277);
        for(int i=3;i<badgeW-3;i+=9) g.fill(-badgeW/2+i,by,-badgeW/2+i+2,by+4+i%3,0xffc7f5ff);
        text(g,"МОД",0,by+4,1.7f,0xffe6faff,true);
        g.pose().popMatrix();
    }
}
