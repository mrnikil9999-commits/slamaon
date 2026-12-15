package dev.slamaon.menu;

import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;

import java.nio.file.Path;
import java.util.List;

public final class LocalSkinScreen extends Screen {
    private final Screen parent;
    private EditBox path;
    private String status="Перетащите PNG в окно или вставьте путь к файлу";
    private boolean busy,applied;
    private String draft="";

    public LocalSkinScreen(Screen parent) {
        super(Component.literal("Загрузить скин"));
        this.parent=parent;
    }

    @Override protected void init() {
        int x=width/2-150,y=height/2-95;
        path=addRenderableWidget(new EditBox(font,x,y+34,300,24,Component.literal("Путь к PNG")));
        path.setMaxLength(1024);
        path.setValue(draft);
        path.setResponder(value->draft=value);

        addRenderableWidget(new SakuraButton(x,y+72,300,23,
            "Модель: "+(SlamaonClient.settings.localSlim?"узкие руки":"обычная"),
            -1,SakuraButton.Kind.SMALL,()->{
                SlamaonClient.settings.localSlim=!SlamaonClient.settings.localSlim;
                LocalSkin.refreshModel();
                SlamaonClient.save();
                rebuildWidgets();
            }));

        addRenderableWidget(new SakuraButton(x,y+102,300,23,"Загрузить PNG",-1,SakuraButton.Kind.SMALL,()->{
            try { load(Path.of(path.getValue().strip().replace("\"",""))); }
            catch(Exception error) { status="Проверьте путь к PNG"; }
        }));

        addRenderableWidget(new SakuraButton(x,y+132,147,23,"Скин аккаунта",-1,SakuraButton.Kind.SMALL,()->{
            LocalSkin.clear();
            applied=true;
            onClose();
        }));
        addRenderableWidget(new SakuraButton(x+153,y+132,147,23,"Назад",-1,SakuraButton.Kind.SMALL,this::onClose));
        setInitialFocus(path);
    }

    private void load(Path file) {
        if(busy)return;
        busy=true;
        status="Загрузка...";
        LocalSkin.load(file).whenComplete((value,error)->minecraft.execute(()->{
            if(minecraft.gui.screen()!=this)return;
            busy=false;
            if(error==null) {
                applied=true;
                onClose();
            } else {
                status="Нужен PNG 64×64 или 64×32, до 4 МБ";
            }
        }));
    }

    @Override public void onFilesDrop(List<Path> files) {
        if(!files.isEmpty())load(files.getFirst());
    }

    @Override public void extractRenderState(GuiGraphicsExtractor g,int mx,int my,float delta) {
        new SakuraScene().draw(g,width,height,mx,my,false);
        MenuArt.frame(g,width/2-164,height/2-110,328,220,0xf00c1d2b,0xff8da4a0);
        MenuArt.text(g,"ЗАГРУЗИТЬ СКИН",width/2,height/2-94,1.1f,0xffffffff,true);
        MenuArt.text(g,status,width/2,height/2+74,
            Math.min(.7f,300f/Math.max(1,MenuArt.width(status))),0xffd0e7e9,true);
        super.extractRenderState(g,mx,my,delta);
    }

    @Override public void extractBackground(GuiGraphicsExtractor g,int x,int y,float delta) { }

    @Override public void onClose() {
        if(!applied)LocalSkin.cancelPending();
        minecraft.gui.setScreen(parent);
    }
}