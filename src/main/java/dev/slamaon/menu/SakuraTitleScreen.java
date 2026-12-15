package dev.slamaon.menu;

import com.mojang.realmsclient.RealmsMainScreen;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.gui.screens.multiplayer.SafetyScreen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.Component;

public final class SakuraTitleScreen extends Screen {
    private final SakuraScene scene = new SakuraScene();
    private int cx,logoY,logoWidth,nameY,avatarY,avatarSize,playY,groupWidth;
    private long opened;
    public SakuraTitleScreen() { super(Component.literal("Slamaon · Главное меню")); }
    @Override protected void init() {
        opened=System.nanoTime();
        int sideWidth=Math.min(56,Math.max(38,width/9));
        groupWidth=Math.min(320,width-sideWidth-18);
        cx=(width+sideWidth)/2;
        logoWidth=Math.min(Math.min(245,groupWidth-12),(int)(height*.68));
        logoY=Math.max(16,(int)(height*.22));
        nameY=logoY+logoWidth*56/245+7;
        playY=(int)(height*.60);
        avatarSize=Math.max(24,Math.min(96,playY-nameY-16));
        avatarY=playY-avatarSize-6;
        int playWidth=Math.min(194,groupWidth-20);
        add(cx-playWidth/2,playY,playWidth,32,"ИГРАТЬ",5,SakuraButton.Kind.PLAY,this::singleplayer);
        int gap=5,tw=(groupWidth-2*gap)/3,ty=playY+40;
        multiplayerButton(add(cx-groupWidth/2,ty,tw,23,"СЕТЕВАЯ ИГРА",6,SakuraButton.Kind.TAB,this::multiplayer));
        multiplayerButton(add(cx-groupWidth/2+tw+gap,ty,tw,23,"ЧУЖИЕ МИРЫ",7,SakuraButton.Kind.TAB,()->minecraft.gui.setScreen(new RealmsMainScreen(this))));
        add(cx-groupWidth/2+2*(tw+gap),ty,tw,23,"ОДИНОЧНАЯ ИГРА",8,SakuraButton.Kind.TAB,this::singleplayer);
        int sh=Math.min(39,Math.max(29,(height-60)/6));
        int sy=Math.max(26,(height-sh*5)/2);
        String[] labels={"ГАРДЕРОБ","ПРОФИЛЬ","ДРУЗЬЯ","МОДЫ","НАСТРОЙКИ"};
        for(int i=0;i<5;i++) {
            final int page=i;
            add(3,sy+i*sh,sideWidth-4,sh-1,labels[i],i,SakuraButton.Kind.SIDE,()->minecraft.gui.setScreen(new MenuPage(this,page)));
        }
        add(width-23,5,18,18,"",10,SakuraButton.Kind.SMALL,()->minecraft.stop()).setTooltip(Tooltip.create(Component.literal("Выйти из Minecraft")));
        add(width-46,5,18,18,"",11,SakuraButton.Kind.SMALL,()->minecraft.gui.setScreen(new MenuPage(this,4))).setTooltip(Tooltip.create(Component.literal("Анимация и оформление")));
        if(height<240) { // Keep the entire control group visible at small GUI resolutions.
            int shift=Math.max(0,ty+23-(height-22));
            children().forEach(child->{ if(child instanceof SakuraButton b && b.getY()>=playY) b.setY(b.getY()-shift); });
            playY-=shift;
            avatarSize=Math.max(28,Math.min(avatarSize,playY-nameY-12));
            avatarY=playY-avatarSize-7;
        }
    }
    private SakuraButton add(int x,int y,int w,int h,String s,int icon,SakuraButton.Kind kind,Runnable action) {
        return addRenderableWidget(new SakuraButton(x,y,w,h,s,icon,kind,action));
    }
    private void multiplayerButton(SakuraButton b) {
        b.active=minecraft.allowsMultiplayer();
        if(!b.active) b.setTooltip(Tooltip.create(Component.translatable("title.multiplayer.disabled")));
    }
    private void singleplayer() {
        minecraft.gui.setScreen(new SelectWorldScreen(this));
    }
    private void multiplayer() {
        minecraft.gui.setScreen(minecraft.options.skipMultiplayerWarning ? new JoinMultiplayerScreen(this) : new SafetyScreen(this));
    }
    @Override public void extractRenderState(GuiGraphicsExtractor g,int mx,int my,float delta) {
        scene.draw(g,width,height,mx,my,false);
        float intro=SlamaonClient.settings.animations?Math.min(1,(System.nanoTime()-opened)/650_000_000f):1;
        int drop=(int)(Math.pow(1-intro,3)*9);
        g.pose().pushMatrix();g.pose().translate(0,drop);
        MenuArt.logo(g,cx,logoY,logoWidth);
        String name=minecraft.getUser().getName();
        MenuArt.text(g,name+"  /",cx,nameY,.75f,0xfff0fff2,true);
        MenuArt.avatar(g,cx-avatarSize/2,avatarY,avatarSize,SlamaonClient.settings.character);
        g.pose().popMatrix();
        super.extractRenderState(g,mx,my,delta);
        MenuArt.text(g,"Minecraft 26.3  •  Fabric",5,height-11,.6f,0xffd5e0dc,false);
        MenuArt.text(g,"SLAMAON  /  SAKURA",width-5-font.width("SLAMAON  /  SAKURA")*.6f,height-11,.6f,0xffd5e0dc,false);
        if(intro<1) g.fill(0,0,width,height,((int)((1-intro)*150)<<24)|0x07121b);
    }
    @Override public void extractBackground(GuiGraphicsExtractor g,int mx,int my,float delta) { }
    @Override public boolean shouldCloseOnEsc() { return false; }
    @Override public boolean isPauseScreen() { return false; }
    @Override public boolean canInterruptWithAnotherScreen() { return true; }
}
