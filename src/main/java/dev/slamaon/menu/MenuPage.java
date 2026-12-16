package dev.slamaon.menu;

import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.SkinCustomizationScreen;
import net.minecraft.network.chat.Component;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public final class MenuPage extends Screen {
    private final Screen parent;
    private final int page;
    private final SakuraScene scene=new SakuraScene();
    private final List<ModContainer> mods;
    private int offset,x,y,w,h;

    public MenuPage(Screen parent,int page) {
        super(Component.literal(page==0?"Гардероб":page==3?"Моды":"Анимации меню"));
        this.parent=parent;
        this.page=page;
        mods=new ArrayList<>(FabricLoader.getInstance().getAllMods());
        mods.sort(Comparator.comparing(m->m.getMetadata().getName().toLowerCase(java.util.Locale.ROOT)));
    }

    @Override protected void init() {
        w=Math.min(350,width-24);h=Math.min(272,height-24);x=(width-w)/2;y=(height-h)/2;
        int bx=x+15,bw=w-30;
        if(page==0) {
            int skinH=Math.max(50,Math.min(105,h-163));
            addRenderableWidget(new AccountSkinWidget(width/2-skinH/2,y+43,skinH,skinH));
            button(bx,y+h-112,bw,"Скин: "+(SlamaonClient.settings.skinName.isBlank()?"аккаунт / автоматически":SlamaonClient.settings.skinName),
                ()->minecraft.gui.setScreen(new SkinSourceScreen(this)));
            button(bx,y+h-85,bw,"Части скина",()->minecraft.gui.setScreen(new SkinCustomizationScreen(this,minecraft.options)));
            button(bx,y+h-58,bw,"Загрузить PNG-скин",()->minecraft.gui.setScreen(new LocalSkinScreen(this)));
        } else if(page==3) {
            for(int i=0;i<rows()&&i+offset<mods.size();i++) {
                var mod=mods.get(i+offset);
                String label=mod.getMetadata().getName();
                button(bx,y+44+i*24,bw,label,()->ModSettings.open(this,mod));
            }

            SakuraButton previous=button(bx,y+h-112,(bw-5)/2,"Назад",()->{
                offset=Math.max(0,offset-rows());
                rebuildWidgets();
            });
            previous.active=offset>0;

            int lastPageOffset=mods.isEmpty()?0:((mods.size()-1)/rows())*rows();
            SakuraButton next=button(bx+(bw+5)/2,y+h-112,(bw-5)/2,"Далее",()->{
                offset=Math.min(lastPageOffset,offset+rows());
                rebuildWidgets();
            });
            next.active=offset<lastPageOffset;

            button(bx,y+h-58,bw,"Анимации меню",()->minecraft.gui.setScreen(new MenuPage(this,4)));
        } else {
            int stride = Math.clamp((h - 72) / 5, 15, 28);
            int row = y + 42;
            animationOption(bx, row, bw, stride, "Анимации: " + on(SlamaonClient.settings.animations), () -> {
                SlamaonClient.settings.animations = !SlamaonClient.settings.animations;
                saveRefresh();
            });
            row += stride;
            if (VideoBackground.isAvailable()) {
                animationOption(bx, row, bw, stride, "Фон: " + (VideoBackground.isConfigured() ? "видео" : "зимний лес"), () -> {
                    SlamaonClient.settings.videoBackground = !SlamaonClient.settings.videoBackground;
                    if (!VideoBackground.isConfigured()) VideoBackground.close();
                    saveRefresh();
                });
                row += stride;
            }
            animationOption(bx, row, bw, stride, "Вращение игрока: " + on(SlamaonClient.settings.rotateSkin), () -> {
                SlamaonClient.settings.rotateSkin = !SlamaonClient.settings.rotateSkin;
                saveRefresh();
            });
            if (!VideoBackground.isConfigured()) {
                animationOption(bx, row + stride, bw, stride, "Параллакс: " + on(SlamaonClient.settings.parallax), () -> {
                    SlamaonClient.settings.parallax = !SlamaonClient.settings.parallax;
                    saveRefresh();
                });
                animationOption(bx, row + stride * 2, bw, stride,
                    "Листва: " + new String[]{"выключена", "умеренно", "много"}[SlamaonClient.settings.particles], () -> {
                        SlamaonClient.settings.particles = (SlamaonClient.settings.particles + 1) % 3;
                        saveRefresh();
                    });
            }
        }
        button(bx,y+h-31,bw,"Вернуться",this::onClose);
    }

    private void animationOption(int x, int y, int width, int stride, String label, Runnable action) {
        addRenderableWidget(new SakuraButton(x, y, width, stride - 2, label, -1, SakuraButton.Kind.SMALL, action));
    }

    private int rows() { return Math.max(1,(h-160)/24); }
    private String on(boolean value) { return value?"включены":"выключены"; }
    private void saveRefresh() { SlamaonClient.save();rebuildWidgets(); }

    private SakuraButton button(int bx,int by,int bw,String label,Runnable action) {
        return addRenderableWidget(new SakuraButton(bx,by,bw,23,label,-1,SakuraButton.Kind.SMALL,action));
    }

    @Override public void extractRenderState(GuiGraphicsExtractor g,int mx,int my,float delta) {
        scene.draw(g,width,height,mx,my,false);
        g.fill(0,0,width,height,0x8807101a);
        MenuArt.frame(g,x,y,w,h,0xf00c1d2b,0xff8da4a0);
        MenuArt.icon(g,page==0?0:page==3?3:4,x+12,y+10,23);
        MenuArt.text(g,getTitle().getString(),x+43,y+16,1.1f,0xfff4f4f4,false);
        g.horizontalLine(x+12,x+w-13,y+37,0xff465752);
        if(page==3) {
            if(mods.isEmpty()) {
                MenuArt.text(g,"Нет установленных модов",width/2,y+82,.85f,0xffacbdb6,true);
                MenuArt.text(g,"0 / 0",width/2,y+h-80,.8f,0xffacbdb6,true);
            } else {
                MenuArt.text(g,(offset+1)+"–"+Math.min(mods.size(),offset+rows())+" / "+mods.size(),
                    width/2,y+h-80,.8f,0xffacbdb6,true);
            }
        }
        super.extractRenderState(g,mx,my,delta);
    }

    @Override public void extractBackground(GuiGraphicsExtractor g,int mx,int my,float delta) { }
    @Override public void onClose() { minecraft.gui.setScreen(parent); }
}