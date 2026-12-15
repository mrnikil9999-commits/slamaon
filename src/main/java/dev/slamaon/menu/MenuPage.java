package dev.slamaon.menu;

import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.client.gui.screens.options.SkinCustomizationScreen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.gui.screens.multiplayer.SafetyScreen;
import net.minecraft.network.chat.Component;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public final class MenuPage extends Screen {
    private static final String[] TITLES={"ГАРДЕРОБ","ПРОФИЛЬ","ДРУЗЬЯ","МОДЫ","НАСТРОЙКИ"};
    private final Screen parent;
    private final int page;
    private final SakuraScene scene=new SakuraScene();
    private final List<ModContainer> mods;
    private int offset;
    private int panelX,panelY,panelW,panelH;
    public MenuPage(Screen parent,int page) {
        super(Component.literal(TITLES[page]));this.parent=parent;this.page=page;
        mods=new ArrayList<>(FabricLoader.getInstance().getAllMods());
        mods.sort(Comparator.comparing(m->m.getMetadata().getName().toLowerCase(java.util.Locale.ROOT)));
    }
    @Override protected void init() {
        panelW=Math.min(350,width-24);panelH=Math.min(260,height-24);panelX=(width-panelW)/2;panelY=(height-panelH)/2;
        int x=panelX+15,w=panelW-30,y=panelY+47;
        switch(page) {
            case 0 -> {
                button(x,panelY+panelH-85,w,"Образ меню: "+new String[]{"Бамбуковый страж","Сакура","Лесной странник"}[SlamaonClient.settings.character],()->{
                    SlamaonClient.settings.character=(SlamaonClient.settings.character+1)%3;SlamaonClient.save();rebuildWidgets();
                });
                button(x,panelY+panelH-58,w,"Настроить части скина",()->minecraft.gui.setScreen(new SkinCustomizationScreen(this,minecraft.options)));
            }
            case 1 -> button(x,panelY+panelH-58,w,"Настройки скина",()->minecraft.gui.setScreen(new SkinCustomizationScreen(this,minecraft.options)));
            case 2 -> {
                var b=button(x,y+110,w,"Открыть список серверов",()->minecraft.gui.setScreen(minecraft.options.skipMultiplayerWarning?new JoinMultiplayerScreen(this):new SafetyScreen(this)));
                b.active=minecraft.allowsMultiplayer();
            }
            case 3 -> {
                button(x,y+panelH-105,(w-5)/2,"Назад по списку",()->{offset=Math.max(0,offset-rows());});
                button(x+(w+5)/2,y+panelH-105,(w-5)/2,"Далее по списку",()->{offset=Math.min(Math.max(0,mods.size()-rows()),offset+rows());});
            }
            case 4 -> {
                button(x,y,w,"Анимации: "+on(SlamaonClient.settings.animations),()->{SlamaonClient.settings.animations=!SlamaonClient.settings.animations;saveRefresh();});
                button(x,y+27,w,"Параллакс: "+on(SlamaonClient.settings.parallax),()->{SlamaonClient.settings.parallax=!SlamaonClient.settings.parallax;saveRefresh();});
                button(x,y+54,w,"Частицы: "+new String[]{"выключены","умеренно","много"}[SlamaonClient.settings.particles],()->{SlamaonClient.settings.particles=(SlamaonClient.settings.particles+1)%3;saveRefresh();});
                button(x,y+91,w,"Настройки Minecraft",()->minecraft.gui.setScreen(new OptionsScreen(this,minecraft.options)));
            }
        }
        button(x,panelY+panelH-31,w,"Вернуться",this::onClose);
    }
    private String on(boolean value) { return value?"включены":"выключены"; }
    private void saveRefresh() { SlamaonClient.save();rebuildWidgets(); }
    private int rows() { return Math.max(1,(panelH-110)/17); }
    private SakuraButton button(int x,int y,int w,String label,Runnable action) {
        return addRenderableWidget(new SakuraButton(x,y,w,22,label,-1,SakuraButton.Kind.SMALL,action));
    }
    @Override public void extractRenderState(GuiGraphicsExtractor g,int mx,int my,float delta) {
        scene.draw(g,width,height,mx,my,false);g.fill(0,0,width,height,0x7707101a);
        MenuArt.frame(g,panelX,panelY,panelW,panelH,0xf00c1d2b,0xff6ba5ae);
        MenuArt.icon(g,page,panelX+12,panelY+10,23);
        MenuArt.text(g,TITLES[page],panelX+43,panelY+16,1,0xffedfff1,false);
        g.horizontalLine(panelX+12,panelX+panelW-13,panelY+37,0xff294956);
        int x=panelX+16,y=panelY+49;
        switch(page) {
            case 0 -> {
                int size=Math.min(78,panelH-137);
                MenuArt.avatar(g,panelX+panelW/2-size/2,y,size,SlamaonClient.settings.character);
                MenuArt.text(g,"Образ меняет персонажа только в меню",panelX+panelW/2,y+size+7,.6f,0xffbbd0ce,true);
            }
            case 1 -> {
                MenuArt.avatar(g,x,y,72,SlamaonClient.settings.character);
                MenuArt.text(g,minecraft.getUser().getName(),x+82,y+12,1,0xfff1ffed,false);
                MenuArt.text(g,"Minecraft Java Edition",x+82,y+30,.7f,0xffb5cfd3,false);
                lines(g,"Скин и учётная запись меняются\nв официальном лаунчере Minecraft.\nОбраз меню выбирается в гардеробе.",x,y+72,panelW-30);
            }
            case 2 -> lines(g,"В Java Edition нет встроенного списка\nдрузей Bedrock. Подключайтесь к общим\nсерверам через сетевую игру.\n\nПриглашения в Realms доступны через\n«Чужие миры» в главном меню.",x,y+8,panelW-30);
            case 3 -> {
                for(int i=0;i<rows()&&i+offset<mods.size();i++) {
                    var m=mods.get(i+offset).getMetadata();
                    String line=m.getName()+"  "+m.getVersion().getFriendlyString();
                    while(font.width(line)*.7f>panelW-34&&line.length()>4) line=line.substring(0,line.length()-4)+"...";
                    MenuArt.text(g,line,x,y+i*17,.7f,i%2==0?0xffdcf6e5:0xff9fbdc7,false);
                }
                MenuArt.text(g,(offset+1)+"–"+Math.min(mods.size(),offset+rows())+" / "+mods.size(),panelX+panelW/2,panelY+panelH-69,.65f,0xff9fbdc7,true);
            }
            case 4 -> MenuArt.text(g,"Настройки сохраняются автоматически",panelX+panelW/2,y+125,.65f,0xff9fbdc7,true);
        }
        super.extractRenderState(g,mx,my,delta);
    }
    private void lines(GuiGraphicsExtractor g,String value,int x,int y,int maxWidth) {
        int lineY=y;
        for(String paragraph:value.split("\n",-1)) {
            for(var line:font.split(Component.literal(paragraph),(int)(maxWidth/.75))) {
                g.pose().pushMatrix();g.pose().translate(x,lineY);g.pose().scale(.75f,.75f);g.text(font,line,0,0,0xffc7dadb);g.pose().popMatrix();lineY+=11;
            }
            if(paragraph.isEmpty()) lineY+=11;
        }
    }
    @Override public void extractBackground(GuiGraphicsExtractor g,int mx,int my,float delta) { }
    @Override public void onClose() { minecraft.gui.setScreen(parent); }
}
