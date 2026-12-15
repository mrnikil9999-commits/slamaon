package dev.slamaon.menu;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.network.chat.Component;

public final class SakuraButton extends AbstractButton {
    public enum Kind { PLAY, TAB, SIDE, SMALL }
    private final Kind kind;
    private final int icon;
    private final Runnable action;
    private float hover;
    private long last;
    private double pressedUntil;
    public SakuraButton(int x,int y,int w,int h,String label,int icon,Kind kind,Runnable action) {
        super(x,y,w,h,Component.literal(label));this.kind=kind;this.icon=icon;this.action=action;
    }
    @Override public void onPress(InputWithModifiers input) { pressedUntil=System.nanoTime()/1e9+.12;action.run(); }
    @Override protected void extractContents(GuiGraphicsExtractor g,int mx,int my,float delta) {
        long now=System.nanoTime();
        float dt=last==0?.016f:Math.min(.1f,(now-last)/1e9f);last=now;
        float target=isHoveredOrFocused()&&active?1:0;
        hover=SlamaonClient.settings.animations ? hover+(target-hover)*(1-(float)Math.exp(-dt*13)) : target;
        int x=getX(),y=getY()-(int)(hover*2),w=getWidth(),h=getHeight();
        if (now/1e9<pressedUntil) y+=2;
        if (kind==Kind.SIDE) {
            if(hover>.02) MenuArt.frame(g,x,y,w,h,((int)(hover*130)<<24)|0x0b2433,0x776b9baf);
            int size=Math.min(25,h-12);
            int iy=y+1+(int)(Math.sin(MenuArt.time()*2.2+icon)*(1.4+hover));
            MenuArt.icon(g,icon,x+(w-size)/2,iy,size);
            float scale=Math.min(.65f,(w-2f)/net.minecraft.client.Minecraft.getInstance().font.width(getMessage()));
            MenuArt.text(g,getMessage().getString(),x+w/2f,y+h-9,scale,active?0xfff0f7ef:0xff7b8b92,true);
        } else {
            boolean play=kind==Kind.PLAY;
            int edge=active?(hover>.2?0xffd5faff:play?0xffa6e9a1:0xff527b97):0xff45515c;
            MenuArt.frame(g,x,y,w,h,play?0xff205e16:0xf00c1d30,edge);
            int light=play?mix(0xff5ebd2c,0xff85da44,hover):mix(0xff203b50,0xff39627b,hover);
            int dark=play?mix(0xff276f19,0xff3e8b21,hover):0xff0a1626;
            g.fillGradient(x+2,y+2,x+w-2,y+h-4,light,dark);
            g.fill(x+3,y+h-4,x+w-3,y+h-1,play?0xff173e12:0xff060e1a);
            float scale=play?1.35f:Math.min(.68f,(w-25f)/Math.max(1,net.minecraft.client.Minecraft.getInstance().font.width(getMessage())));
            int size=play?18:15;
            int textWidth=(int)(net.minecraft.client.Minecraft.getInstance().font.width(getMessage())*scale);
            int contentWidth=textWidth+(icon>=0?size+5:0);
            int left=x+(w-contentWidth)/2;
            if(icon>=0) {
                int iy=y+(h-size)/2-1+(int)Math.round(Math.sin(MenuArt.time()*2+icon)*.6);
                MenuArt.icon(g,icon,left,iy,size);
            }
            MenuArt.text(g,getMessage().getString(),left+(icon>=0?size+5:0),y+(h-8*scale)/2-1,scale,active?0xfff7fff0:0xff9aa8aa,false);
            if(play) {
                g.horizontalLine(x+4,x+w-5,y+1,0xffe0f9fc);
                for(int i=6;i<w-6;i+=13) g.fill(x+i,y+2,x+i+2,y+3+i%5,0xffcaecf4);
                if(hover>.01) {
                    int shine=x+(int)((MenuArt.time()*.35%1)*(w-8));
                    g.fill(shine+2,y+7,shine+4,y+h-7,0x26edffe5);
                }
            }
        }
        if(isFocused()) g.outline(x-2,y-2,w+4,h+4,0xffe4faff);
    }
    public static int mix(int a,int b,float f) {
        int r=(int)(((a>>16)&255)*(1-f)+((b>>16)&255)*f),g=(int)(((a>>8)&255)*(1-f)+((b>>8)&255)*f),bl=(int)((a&255)*(1-f)+(b&255)*f);
        return 0xff000000|r<<16|g<<8|bl;
    }
    @Override protected void updateWidgetNarration(NarrationElementOutput output) { defaultButtonNarrationText(output); }
}
