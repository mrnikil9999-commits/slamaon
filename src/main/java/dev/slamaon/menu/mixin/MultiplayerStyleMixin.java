package dev.slamaon.menu.mixin;
import dev.slamaon.menu.*;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(JoinMultiplayerScreen.class)
public abstract class MultiplayerStyleMixin extends Screen {
 protected MultiplayerStyleMixin(){super(Component.literal("Сетевая игра"));}
 @Inject(method="init",at=@At("TAIL"))
 private void menusalamon$style(CallbackInfo ci){
  for(var child:java.util.List.copyOf(children()))if(child instanceof Button old){
   var button=new SakuraButton(old.getX(),old.getY(),old.getWidth(),old.getHeight(),old.getMessage().getString(),-1,SakuraButton.Kind.SMALL,()->{});
   button.delegate=old;button.active=old.active;removeWidget(old);addRenderableWidget(button);
  }
 }
}
