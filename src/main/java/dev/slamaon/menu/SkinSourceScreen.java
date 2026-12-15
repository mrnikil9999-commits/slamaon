package dev.slamaon.menu;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class SkinSourceScreen extends Screen {
    private final Screen parent;private final SakuraScene scene=new SakuraScene();private EditBox field;private SakuraButton apply;
    private int x,y,w,h;private boolean busy;private String status="Скин аккаунта имеет приоритет в автоматическом режиме.";
    public SkinSourceScreen(Screen parent){super(Component.literal("Источник скина"));this.parent=parent;}
    @Override protected void init(){
        w=Math.min(330,width-24);h=Math.min(230,height-20);x=(width-w)/2;y=(height-h)/2;
        field=addRenderableWidget(new EditBox(font,x+16,y+63,w-32,24,Component.literal("Ник для поиска скина")));
        field.setMaxLength(16);field.setValue(SlamaonClient.settings.skinName.isBlank()?SlamaonClient.accountName():SlamaonClient.settings.skinName);field.addFormatter((value,start)->MenuArt.component(value).getVisualOrderText());
        apply=addRenderableWidget(new SakuraButton(x+16,y+h-94,w-32,23,"Показать скин по нику",-1,SakuraButton.Kind.SMALL,this::load));
        addRenderableWidget(new SakuraButton(x+16,y+h-65,w-32,23,"Скин моего аккаунта",-1,SakuraButton.Kind.SMALL,()->{LocalSkin.clear();SlamaonClient.settings.skinName="";SlamaonClient.save();onClose();}));
        addRenderableWidget(new SakuraButton(x+16,y+h-36,w-32,23,"Отмена",-1,SakuraButton.Kind.SMALL,this::onClose));
        field.setResponder(value->apply.active=!busy&&SkinLookup.valid(value));apply.active=SkinLookup.valid(field.getValue());setInitialFocus(field);
    }
    private void load(){String name=field.getValue();busy=true;field.setEditable(false);apply.active=false;status="Загрузка скина...";
        SkinLookup.load(name,true).whenComplete((skin,error)->minecraft.execute(()->{
            if(minecraft.gui.screen()!=this)return;busy=false;field.setEditable(true);apply.active=SkinLookup.valid(field.getValue());
            if(error==null&&skin.isPresent()){LocalSkin.clear();SlamaonClient.settings.skinName=name;SlamaonClient.save();onClose();}
            else status="Скин не найден. Проверьте ник и подключение.";
        }));
    }
    @Override public void extractRenderState(GuiGraphicsExtractor g,int mx,int my,float delta){
        scene.draw(g,width,height,mx,my,false);g.fill(0,0,width,height,0x99061217);MenuArt.frame(g,x,y,w,h,0xf00c1d2b,0xffacb7a3);
        MenuArt.text(g,"СКИН ПО НИКУ",width/2,y+15,1.2f,0xffffefb8,true);MenuArt.text(g,"Меняется только внешний вид в меню",width/2,y+41,Math.min(.78f,(w-24f)/MenuArt.width("Меняется только внешний вид в меню")),0xffd0ded3,true);
        MenuArt.text(g,status,width/2,y+101,Math.min(.7f,(w-24f)/Math.max(1,MenuArt.width(status))),0xffd7dfca,true);
        super.extractRenderState(g,mx,my,delta);
    }
    @Override public void extractBackground(GuiGraphicsExtractor g,int mx,int my,float delta){}
    @Override public void onClose(){minecraft.gui.setScreen(parent);}
}
