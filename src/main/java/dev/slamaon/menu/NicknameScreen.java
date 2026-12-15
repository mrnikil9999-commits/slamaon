package dev.slamaon.menu;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class NicknameScreen extends Screen {
    private final Screen parent;
    private final SakuraScene scene=new SakuraScene();
    private EditBox field;
    private SakuraButton save,reset;
    private int x,y,w;

    public NicknameScreen(Screen parent) {
        super(Component.literal("Изменить ник"));
        this.parent=parent;
    }

    @Override protected void init() {
        w=Math.min(310,width-30);x=(width-w)/2;y=(height-250)/2;
        field=addRenderableWidget(new EditBox(font,x+16,y+64,w-32,24,Component.literal("Ник в меню")));
        field.setMaxLength(16);
        field.setHint(MenuArt.component("Введите ник"));
        field.setValue(SlamaonClient.displayName());
        field.addFormatter((value,start)->MenuArt.component(value).getVisualOrderText());

        save=addRenderableWidget(new SakuraButton(x+16,y+112,w-32,23,"Сохранить ник меню",-1,SakuraButton.Kind.SMALL,()->{
            SlamaonClient.settings.nickname=field.getValue().strip();
            SlamaonClient.save();
            onClose();
        }));
        field.setResponder(value->save.active=valid(value));
        save.active=valid(field.getValue());

        reset=addRenderableWidget(new SakuraButton(x+16,y+146,w-32,23,"Вернуть имя аккаунта",-1,SakuraButton.Kind.SMALL,()->{
            SlamaonClient.settings.nickname="";
            SlamaonClient.save();
            onClose();
        }));
        reset.active=!SlamaonClient.settings.nickname.isBlank();

        addRenderableWidget(new SakuraButton(x+16,y+180,w-32,23,"Официальная смена ника",-1,SakuraButton.Kind.SMALL,
            ()->minecraft.gui.setScreen(new OfficialNameScreen(this))));
        addRenderableWidget(new SakuraButton(x+16,y+212,w-32,23,"Отмена",-1,SakuraButton.Kind.SMALL,this::onClose));
        setInitialFocus(field);
    }

    private boolean valid(String text) {
        return !text.strip().isEmpty()&&text.codePoints().noneMatch(c->Character.isISOControl(c)||c==0xA7);
    }

    @Override public void extractRenderState(GuiGraphicsExtractor g,int mx,int my,float delta) {
        scene.draw(g,width,height,mx,my,false);
        g.fill(0,0,width,height,0x99061217);
        MenuArt.frame(g,x,y,w,250,0xf00c1d2b,0xff8da4a0);
        MenuArt.text(g,"НИК В МЕНЮ",width/2,y+16,1.3f,0xfff4f4f4,true);
        MenuArt.text(g,"Аккаунт: "+SlamaonClient.accountName(),width/2,y+42,.85f,0xffc7d7d1,true);
        MenuArt.text(g,"Имя аккаунта и имя на серверах не меняются",width/2,y+94,
            Math.min(.72f,(w-20f)/MenuArt.width("Имя аккаунта и имя на серверах не меняются")),
            0xffb5c3c0,true);
        super.extractRenderState(g,mx,my,delta);
    }

    @Override public void extractBackground(GuiGraphicsExtractor g,int mx,int my,float delta) { }
    @Override public void onClose() { minecraft.gui.setScreen(parent); }
}