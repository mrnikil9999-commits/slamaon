package dev.slamaon.menu;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.gui.screens.multiplayer.SafetyScreen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;
import net.minecraft.network.chat.Component;

public final class SakuraTitleScreen extends Screen {
    private final SakuraScene scene=new SakuraScene();
    private int cx,logoY,logoWidth,badgeY;
    private long opened;
    public SakuraTitleScreen() { super(Component.literal("MenuSalamoN")); }
    @Override protected void init() {
        opened=System.nanoTime();cx=width/2;
        int groupWidth=Math.min(360,(int)(width*.78f));
        logoWidth=Math.min(260,Math.min((int)(width*.57),(int)(height*.68)));
        logoY=Math.max(15,(int)(height*(width<height?.20:.14)));badgeY=logoY+logoWidth*39/256;
        int badgeH=DesignerAtlas.badgeHeight(logoWidth);
        int nameY=badgeY+badgeH+3;
        int playY=(int)(height*.67),playWidth=Math.min(228,(int)(width*.42));
        int playH=Math.clamp((int)(height*.09),32,44),tabH=Math.clamp((int)(height*.074),27,44);
        int avatarH=Math.max(34,Math.min(135,Math.min((int)(height*.20),playY-nameY-34)));
        int nameW=Math.min(groupWidth-10,Math.max(88,(int)(MenuArt.width(SlamaonClient.displayName())*.82)+20));
        add(cx-nameW/2,nameY,nameW+24,20,SlamaonClient.displayName(),11,SakuraButton.Kind.NAME,()->minecraft.gui.setScreen(new NicknameScreen(this)))
            .setTooltip(Tooltip.create(Component.literal("Изменить ник")));
        addRenderableWidget(new AccountSkinWidget(cx-avatarH/2,playY-avatarH-8,avatarH,avatarH));
        add(cx-playWidth/2,playY,playWidth,playH,"ИГРАТЬ",5,SakuraButton.Kind.PLAY,()->minecraft.gui.setScreen(new SelectWorldScreen(this)));
        int gap=5,tw=(groupWidth-2*gap)/3,ty=playY+playH+7;
        multiplayer(add(cx-groupWidth/2,ty,tw,tabH,"СЕТЕВАЯ ИГРА",6,SakuraButton.Kind.TAB,this::servers));
        add(cx-groupWidth/2+tw+gap,ty,tw,tabH,"ГАРДЕРОБ",0,SakuraButton.Kind.TAB,()->minecraft.gui.setScreen(new MenuPage(this,0)));
        add(cx-groupWidth/2+2*(tw+gap),ty,tw,tabH,"ОДИНОЧНАЯ ИГРА",8,SakuraButton.Kind.TAB,()->minecraft.gui.setScreen(new SelectWorldScreen(this)));
        int sw=Math.min(52,Math.max(36,width/10)),sh=Math.max(35,sw*4/5+5),sy=(int)(height*.37);
        add(4,sy,sw,sh,"МОДЫ",3,SakuraButton.Kind.SIDE,()->minecraft.gui.setScreen(new MenuPage(this,3)));
        add(4,sy+sh+5,sw,sh,"НАСТРОЙКИ",4,SakuraButton.Kind.SIDE,()->minecraft.gui.setScreen(new OptionsScreen(this,minecraft.options)));
        add(cx+playWidth/2+7,playY,20,playH,"",-1,SakuraButton.Kind.PHONE,()->minecraft.gui.setScreen(new OptionsScreen(this,minecraft.options)))
            .setTooltip(Tooltip.create(Component.literal("Настройки Minecraft")));
        add(width-20,4,16,16,"×",-1,SakuraButton.Kind.SMALL,()->minecraft.stop()).setTooltip(Tooltip.create(Component.literal("Выйти из Minecraft")));
    }
    private void servers() { minecraft.gui.setScreen(minecraft.options.skipMultiplayerWarning?new JoinMultiplayerScreen(this):new SafetyScreen(this)); }
    private void multiplayer(SakuraButton b) { b.active=minecraft.allowsMultiplayer();if(!b.active)b.setTooltip(Tooltip.create(Component.translatable("title.multiplayer.disabled"))); }
    private SakuraButton add(int x,int y,int w,int h,String text,int icon,SakuraButton.Kind kind,Runnable action) { return addRenderableWidget(new SakuraButton(x,y,w,h,text,icon,kind,action)); }
    @Override public void extractRenderState(GuiGraphicsExtractor g,int mx,int my,float delta) {
        scene.draw(g,width,height,mx,my,false);
        MenuArt.logo(g,cx,logoY,logoWidth);DesignerAtlas.developer(g,cx,badgeY,logoWidth);
        super.extractRenderState(g,mx,my,delta);
        MenuArt.text(g,"MenuSalamoN  •  Fabric 26.3",width-8-MenuArt.width("MenuSalamoN  •  Fabric 26.3")*.6f,height-12,.6f,0xffd0e7e9,false);
        float intro=SlamaonClient.settings.animations?Math.min(1,(System.nanoTime()-opened)/300_000_000f):1;
        if(intro<1) g.fill(0,0,width,height,((int)((1-intro)*115)<<24)|0x07121b);
    }
    @Override public void extractBackground(GuiGraphicsExtractor g,int mx,int my,float delta) { }
    @Override public boolean shouldCloseOnEsc() { return false; }
    @Override public boolean isPauseScreen() { return false; }
    @Override public boolean canInterruptWithAnotherScreen() { return true; }
}
