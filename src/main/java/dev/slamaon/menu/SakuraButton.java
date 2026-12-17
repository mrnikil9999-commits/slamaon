package dev.slamaon.menu;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.InputWithModifiers;

public final class SakuraButton extends AbstractButton {
    public enum Kind { PLAY, TAB, SIDE, SMALL, NAME, UPDATE, SERVER, PHONE, HELP }
    private final Kind kind;
    private final int icon;
    private final Runnable action;
    private net.minecraft.sounds.SoundEvent sound;
    public net.minecraft.client.gui.components.Button delegate;
    private float hover;
    private long last;
    private double pressedUntil;
    private final long appeared=System.nanoTime();

    public SakuraButton(int x,int y,int w,int h,String label,int icon,Kind kind,Runnable action) {
        super(x,y,w,h,MenuArt.component(label));
        this.kind=kind;
        this.icon=icon;
        this.action=action;
        this.sound=kind==Kind.TAB||kind==Kind.SIDE ? MenuSounds.TAB : MenuSounds.PRESS;
    }

    public SakuraButton sound(net.minecraft.sounds.SoundEvent sound) {
        this.sound = sound;
        return this;
    }

    @Override public void playDownSound(net.minecraft.client.sounds.SoundManager manager) {
        MenuSounds.play(manager,sound);
    }

    @Override public void onPress(InputWithModifiers input) {
        pressedUntil=System.nanoTime()/1e9+.12;
        if(delegate!=null)delegate.onPress(input);else action.run();
    }

    @Override protected void extractContents(GuiGraphicsExtractor g,int mx,int my,float delta) {
        if(delegate!=null){active=delegate.active;visible=delegate.visible;}
        long now=System.nanoTime();
        float dt=last==0?.016f:Math.min(.1f,(now-last)/1e9f);
        last=now;
        float target=isHoveredOrFocused()&&active?1:0;
        hover=SlamaonClient.settings.animations?hover+(target-hover)*(1-(float)Math.exp(-dt*13)):target;
        float eased=hover*hover*(3-2*hover);
        boolean pressed=now/1e9<pressedUntil;
        int x=getX(),y=getY(),w=getWidth(),h=getHeight();
        float alpha=SlamaonClient.settings.animations?Math.min(1,(now-appeared)/220_000_000f):1;

        g.pose().pushMatrix();
        float size=1+(kind==Kind.TAB||kind==Kind.SIDE?.025f:.009f)*eased;
        if(kind!=Kind.NAME) {
            g.pose().translate(x+w/2f,y+h/2f-(pressed?-1.5f:eased*1.2f));
            g.pose().scale(size,size);
            g.pose().translate(-x-w/2f,-y-h/2f);
        }

        if(kind==Kind.NAME) {
            int pillW=w-24;
            WinterPanel.draw(g,x,y,pillW,h,alpha,eased,false);
            DesignerAtlas.draw(g,DesignerAtlas.Card.PENCIL,x+pillW+4,y+(h-16)/2,16,16,alpha);
            float scale=Math.min(.82f,(pillW-16f)/Math.max(1,MenuArt.width(getMessage().getString())));
            g.enableScissor(x+5,y+3,x+pillW-5,y+h-3);
            MenuArt.text(g,getMessage().getString(),x+pillW/2f,y+(h-8*scale)/2+2,scale,MenuArt.fade(0xfff5f0d7,alpha),true);
            g.disableScissor();
        } else if(kind==Kind.SIDE) {
            WinterPanel.draw(g,x,y,w,h,alpha,eased,kind==Kind.PLAY&&active);
            int is=Math.min(27,h*2/3);
            g.pose().pushMatrix();
            g.pose().translate(0,-eased);
            MenuArt.icon(g,icon,x+(w-is)/2,y+2,is);
            g.pose().popMatrix();
            float scale=Math.min(.78f,(w-6f)/Math.max(1,MenuArt.width(getMessage().getString())));
            MenuArt.text(g,getMessage().getString(),x+w/2f,y+h-10,scale,MenuArt.fade(0xfff4f3df,alpha),true);
        } else if(kind==Kind.TAB) {
            WinterPanel.draw(g,x,y,w,h,alpha,eased,kind==Kind.PLAY&&active);
            int badge=Math.min(21,h-13);
            if(badge>=9) {
                if(icon==0) MenuArt.image(g,CosmeticModel.icon(CosmeticCatalog.forSlot(CosmeticCatalog.Slot.HAT).getFirst()),
                    x+(w-badge)/2,y+2,badge,badge,alpha);
                else MenuArt.icon(g,icon,x+(w-badge)/2,y+2,badge);
            }
            float scale=Math.min(.8f,(w-9f)/Math.max(1,MenuArt.width(getMessage().getString())));
            MenuArt.text(g,getMessage().getString(),x+w/2f,y+h-10,scale,MenuArt.fade(active?0xffeef8ff:0xff9aa7ad,alpha),true);
        } else if(kind==Kind.PLAY) {
            WinterPanel.draw(g,x,y,w,h,alpha,eased,kind==Kind.PLAY&&active);
            float scale=Math.min(1.25f,(w*.62f)/Math.max(1,MenuArt.width(getMessage().getString())));
            int textWidth=Math.round(MenuArt.width(getMessage().getString())*scale);
            int iconSize=Math.max(14,Math.min(25,(int)(h*.65f)));
            int gap=6;
            int contentWidth=iconSize+gap+textWidth;
            int left=x+(w-contentWidth)/2;
            int iconY=y+(h-iconSize)/2;
            int px=left+iconSize/5;
            for(int row=0;row<iconSize;row++) {
                int reach=Math.max(1,(iconSize-1-Math.abs(2*row+1-iconSize))*3/4);
                g.fill(px+1,iconY+row+1,px+reach+2,iconY+row+2,MenuArt.fade(0xff183c32,alpha));
                g.fill(px,iconY+row,px+reach,iconY+row+1,MenuArt.fade(row<iconSize/2?0xfff5ffed:0xffb7e9c2,alpha));
            }
            MenuArt.text(g,getMessage().getString(),left+iconSize+gap,y+(h-8*scale)/2+1,
                scale,MenuArt.fade(0xfff4ffe4,alpha),false);
            if(eased>.01) {
                int shine=x+(int)((MenuArt.time()*.24%1)*w);
                g.enableScissor(x+5,y+4,x+w-5,y+h-4);
                g.fillGradient(shine,y+4,shine+8,y+h-4,MenuArt.fade(0x24ffffff,eased),MenuArt.fade(0x02ffffff,eased));
                g.disableScissor();
            }
        } else if(kind==Kind.PHONE||kind==Kind.HELP) {
            WinterPanel.draw(g,x,y,w,h,alpha,eased,kind==Kind.PLAY&&active);
            if(kind==Kind.PHONE) {
                int px=x+w/2-3,py=y+h/2-6;
                g.outline(px,py,7,12,0xffe6d3a6);
                g.fill(px+2,py+2,px+5,py+8,0xff87d2e6);
                g.fill(px+3,py+10,px+4,py+11,0xfffff4d0);
            } else MenuArt.text(g,"?",x+w/2f,y+(h-12)/2,1.3f,0xfff6efd6,true);
        } else {
            WinterPanel.draw(g,x,y,w,h,alpha,eased,kind==Kind.PLAY&&active);
            if(delegate!=null)MenuArt.icon(g,6,x+5,y+5,Math.max(8,h-10));
            float scale=Math.min(kind==Kind.UPDATE?.85f:1f,(w-(delegate!=null?34f:12f))/Math.max(1,MenuArt.width(getMessage().getString())));
            MenuArt.text(g,getMessage().getString(),x+w/2f,y+(h-8*scale)/2,scale,
                MenuArt.fade(active?0xffeff8f6:0xff99a8ad,alpha),true);
        }

        if(eased>.01&&kind!=Kind.NAME)g.outline(x+1,y+1,w-2,h-2,MenuArt.fade(0xfff5e6ae,eased*.8f));
        if(isFocused())g.outline(x-1,y-1,w+2,h+2,0xffffefb8);
        g.pose().popMatrix();
    }

    @Override protected void updateWidgetNarration(NarrationElementOutput out) {
        defaultButtonNarrationText(out);
    }
}