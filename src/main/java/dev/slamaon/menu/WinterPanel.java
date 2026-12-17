package dev.slamaon.menu;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;

final class WinterPanel {
    static final Identifier NIGHT = MenuArt.id("polar_night");
    static final Identifier STAR = MenuArt.id("snow_star");

    static void draw(GuiGraphicsExtractor g, int x, int y, int w, int h,
                     float opacity, float hover, boolean selected) {
        if (w < 5 || h < 5) return;
        g.fill(x+1,y+2,x+w-1,y+h+2,MenuArt.fade(0x87020d21,opacity));
        MenuArt.image(g,NIGHT,x+1,y+1,w-2,h-2,opacity);
        int edge = selected ? 0xffffdb83 : hover>.5 ? 0xffefffff : 0xff78bddd;
        g.outline(x,y,w,h,MenuArt.fade(edge,opacity));
        g.fillGradient(x+1,y+1,x+w-1,y+h-1,MenuArt.fade(selected?0x9d09988c:0x5838aaff,opacity*(selected?1:hover)),
            MenuArt.fade(0x40131739,opacity));
        double t=MenuArt.time();
        int count=Math.min(w/14,SlamaonClient.settings.particles*(h>30?5:2));
        for (int i=0;i<count;i++) {
            double phase=t*(.22+.04*(i%4))+i*.618+x*.043;
            int px=x+2+Math.floorMod(i*37+y+(int)(Math.sin(phase*3)*3),w-4);
            int py=y+2+(int)((phase-Math.floor(phase))*(h-4));
            g.fill(px,py,px+1,py+1,MenuArt.fade(0xa3e0ffff,opacity*(.55f+hover*.45f)));
        }
        if(selected) g.fill(x+2,y+h-2,x+w-2,y+h-1,MenuArt.fade(edge,opacity));
    }
}
