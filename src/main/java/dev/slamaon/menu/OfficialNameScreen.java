package dev.slamaon.menu;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.ConfirmScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Actual account changes require availability/eligibility and an explicit in-game confirmation. */
public final class OfficialNameScreen extends Screen {
    private final Screen parent;
    private final SakuraScene scene=new SakuraScene();
    private EditBox field;
    private SakuraButton check,cancel;
    private boolean busy,done,changing;
    private String status="",draftName;
    private int x,y,w,h;

    public OfficialNameScreen(Screen parent) {
        super(Component.literal("Ник аккаунта Minecraft"));
        this.parent=parent;
    }

    @Override protected void init() {
        w=Math.min(350,width-24);h=Math.min(250,height-20);x=(width-w)/2;y=(height-h)/2;
        field=addRenderableWidget(new EditBox(font,x+16,y+74,w-32,23,Component.literal("Новое имя Minecraft")));
        field.setMaxLength(16);
        field.setValue(draftName==null?SlamaonClient.accountName():draftName);
        field.addFormatter((value,start)->MenuArt.component(value).getVisualOrderText());
        check=addRenderableWidget(new SakuraButton(x+16,y+h-66,w-32,23,"Проверить и изменить",-1,SakuraButton.Kind.SMALL,this::checkName));
        cancel=addRenderableWidget(new SakuraButton(x+16,y+h-38,w-32,23,"Вернуться",-1,SakuraButton.Kind.SMALL,this::onClose));
        field.setResponder(value->{draftName=value;update();});
        update();
        setInitialFocus(field);
    }

    private void update() {
        field.setEditable(!busy&&!done);
        check.active=!busy&&!done&&AccountNameService.valid(field.getValue())
            &&!field.getValue().equals(SlamaonClient.accountName());
        cancel.active=!changing;
    }

    private void checkName() {
        String name=field.getValue();
        busy=true;
        status="Проверка имени и аккаунта...";
        update();
        AccountNameService.check(minecraft.getUser(),name).whenComplete((value,error)->minecraft.execute(()->{
            if(minecraft.gui.screen()!=this)return;
            busy=false;
            update();
            if(error!=null) {
                status=AccountNameService.message(error);
                return;
            }
            minecraft.gui.setScreen(new ConfirmScreen(approved->{
                minecraft.gui.setScreen(this);
                if(approved)apply(name);
                else {status="Смена отменена.";update();}
            },MenuArt.component("Изменить ник Minecraft?"),
                MenuArt.component("Новое имя: "+name+". Это изменит официальный ник аккаунта. Следующая смена обычно доступна через 30 дней. После смены нужно перезапустить игру."),
                MenuArt.component("Изменить имя"),MenuArt.component("Отмена")));
        }));
    }

    private void apply(String name) {
        busy=true;changing=true;status="Сохранение имени...";update();
        AccountNameService.change(minecraft.getUser(),name).whenComplete((value,error)->minecraft.execute(()->{
            busy=false;changing=false;
            if(error!=null) {
                status=AccountNameService.message(error);
                update();
                return;
            }
            SlamaonClient.accountNameOverride=value;
            SlamaonClient.settings.nickname="";
            SlamaonClient.save();
            done=true;
            status="Имя изменено. Перезапустите игру для входа с новым именем.";
            update();
        }));
    }

    @Override public void extractRenderState(GuiGraphicsExtractor g,int mx,int my,float delta) {
        scene.draw(g,width,height,mx,my,false);
        g.fill(0,0,width,height,0x99061217);
        MenuArt.frame(g,x,y,w,h,0xf00c1d2b,0xffacb7a3);
        MenuArt.text(g,"НИК MINECRAFT",width/2,y+14,1.3f,0xffffefb8,true);
        MenuArt.text(g,"Официальное имя аккаунта",width/2,y+38,.85f,0xffcbd9d0,true);
        MenuArt.text(g,"Сейчас: "+SlamaonClient.accountName(),width/2,y+55,.8f,0xffe6efdf,true);
        int yy=y+105;
        for(var line:font.split(MenuArt.component(status),(int)((w-32)/.75f))) {
            g.pose().pushMatrix();
            g.pose().translate(x+16,yy);
            g.pose().scale(.75f,.75f);
            g.text(font,line,0,0,0xffe7d5b0);
            g.pose().popMatrix();
            yy+=10;
            if(yy>y+h-101)break;
        }
        MenuArt.text(g,"Обычно имя меняется раз в 30 дней",width/2,y+h-90,
            Math.min(.72f,(w-28f)/MenuArt.width("Обычно имя меняется раз в 30 дней")),0xffb6c8c0,true);
        super.extractRenderState(g,mx,my,delta);
    }

    @Override public boolean shouldCloseOnEsc() { return !changing; }
    @Override public void extractBackground(GuiGraphicsExtractor g,int mx,int my,float delta) { }
    @Override public void onClose() { if(!changing)minecraft.gui.setScreen(parent); }
}