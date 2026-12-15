package dev.slamaon.menu;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.fabricmc.loader.api.*;
public final class ModSettings {
 public static void open(Screen parent,ModContainer mod){
  if(mod.getMetadata().getId().equals("slamaon")){Minecraft.getInstance().gui.setScreen(new MenuPage(parent,4));return;}
  try{
   Class<?> api=Class.forName("com.terraformersmc.modmenu.api.ModMenuApi");
   for(Object entry:FabricLoader.getInstance().getEntrypoints("modmenu",api)){
    Object factory=null;
    for(var container:FabricLoader.getInstance().getEntrypointContainers("modmenu",api))if(container.getProvider().getMetadata().getId().equals(mod.getMetadata().getId()))factory=api.getMethod("getModConfigScreenFactory").invoke(container.getEntrypoint());
    var supplied=(java.util.Map<?,?>)api.getMethod("getProvidedConfigScreenFactories").invoke(entry);if(factory==null)factory=supplied.get(mod.getMetadata().getId());
    if(factory!=null){Object screen=Class.forName("com.terraformersmc.modmenu.api.ConfigScreenFactory").getMethod("create",Screen.class).invoke(factory,parent);if(screen instanceof Screen s){Minecraft.getInstance().gui.setScreen(s);return;}}
   }
  }catch(Exception e){SlamaonClient.LOG.debug("No compatible configuration screen",e);}
  Minecraft.getInstance().gui.setScreen(new net.minecraft.client.gui.screens.ConfirmScreen(ok->{Minecraft.getInstance().gui.setScreen(parent);},MenuArt.component(mod.getMetadata().getName()),MenuArt.component("Этот мод не предоставил экран настроек. Файлы находятся в папке config. Для экранов других модов установите совместимый Mod Menu.")));
 }
}
