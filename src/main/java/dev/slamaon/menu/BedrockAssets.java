package dev.slamaon.menu;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Map;

/** Original, unmodified UI sprites from Mojang/bedrock-samples. */
public final class BedrockAssets {
    public static final String[] ICONS={"hangar","hangar","hangar","add-ons_nav_icon36x36","settings_glyph_color_2x","chevron_new_white_right","servers","world_glyph_color_2x","world_glyph_color_2x_black_outline","arrow_left_white","close_x_button","pencil_edit_icon"};
    public static final Map<String,int[]> SIZES;
    static {
        try(var in=BedrockAssets.class.getResourceAsStream("/assets/slamaon/bedrock_textures.json")) {
            if(in==null) throw new IllegalStateException("Missing Bedrock sprite manifest");
            SIZES=new Gson().fromJson(new InputStreamReader(in,StandardCharsets.UTF_8),new TypeToken<Map<String,int[]>>(){}.getType());
        } catch(Exception e) { throw new ExceptionInInitializerError(e); }
    }
    public static Identifier id(String name) { return MenuArt.id("bedrock/"+name.toLowerCase(java.util.Locale.ROOT)); }
    public static void icon(GuiGraphicsExtractor g,int index,int x,int y,int size) {
        String name=ICONS[index];int[] s=SIZES.get(name);
        float fit=Math.min(size/(float)s[0],size/(float)s[1]);
        int w=Math.round(s[0]*fit),h=Math.round(s[1]*fit);
        MenuArt.image(g,id(name),x+(size-w)/2,y+(size-h)/2,w,h);
    }
    public static void panel(GuiGraphicsExtractor g,String name,int x,int y,int w,int h,float alpha) {
        Identifier texture = id(name);
        if (!MenuArt.textureReady(texture)) return;
        int[] s=SIZES.get(name);int sw=s[0],sh=s[1];
        // Bedrock JSON nine-slice border. Corners stay pixel sharp at every window size.
        int b=sw==5&&sh==5?2:1;
        int[] sx={0,b,sw-b,sw},sy={0,b,sh-b,sh};
        int[] dx={x,x+b,x+w-b,x+w},dy={y,y+b,y+h-b,y+h};
        for(int row=0;row<3;row++) for(int col=0;col<3;col++) {
            g.blit(RenderPipelines.GUI_TEXTURED,texture,dx[col],dy[row],sx[col],sy[row],dx[col+1]-dx[col],dy[row+1]-dy[row],sx[col+1]-sx[col],sy[row+1]-sy[row],sw,sh,MenuArt.fade(0xffffffff,alpha));
        }
    }
}
