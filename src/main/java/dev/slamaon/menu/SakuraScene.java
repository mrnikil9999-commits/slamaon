package dev.slamaon.menu;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import java.util.Random;

public final class SakuraScene {
    private static final float[] X = new float[100], Y = new float[100], SPEED = new float[100], PHASE = new float[100];
    static {
        Random r = new Random(0x5A4A2026);
        for (int i=0;i<100;i++) { X[i]=r.nextFloat();Y[i]=r.nextFloat();SPEED[i]=0.5f+r.nextFloat();PHASE[i]=r.nextFloat()*6.28f; }
    }
    private float mouseX, mouseY;
    private long lastFrame;
    public void draw(GuiGraphicsExtractor g, int w, int h, int mx, int my, boolean loading) {
        draw(g,w,h,mx,my,loading,1);
    }
    public void draw(GuiGraphicsExtractor g, int w, int h, int mx, int my, boolean loading, float opacity) {
        double t = MenuArt.time();
        long now = System.nanoTime();
        float dt = lastFrame == 0 ? 0.016f : Math.min(0.1f, (now-lastFrame)/1e9f);
        lastFrame = now;
        float blend = 1 - (float)Math.exp(-dt * 3);
        float tx = SlamaonClient.settings.parallax && SlamaonClient.settings.animations && !loading ? (mx / (float)Math.max(w,1)-0.5f)*8 : 0;
        float ty = SlamaonClient.settings.parallax && SlamaonClient.settings.animations && !loading ? (my / (float)Math.max(h,1)-0.5f)*5 : 0;
        mouseX += (tx-mouseX)*blend; mouseY += (ty-mouseY)*blend;
        // Cover crop: no stretching, works for both the portrait reference and desktop windows.
        float cover = Math.max((w+22)/1672f, (h+22)/941f);
        int iw=(int)Math.ceil(1672*cover), ih=(int)Math.ceil(941*cover);
        int dx=(w-iw)/2+(int)(mouseX+Math.sin(t*0.075)*3), dy=(h-ih)/2+(int)(mouseY+Math.cos(t*0.09)*2);
        MenuArt.image(g, MenuArt.BACKGROUND, dx, dy, iw, ih,opacity);
        g.fillGradient(0,0,w,h,MenuArt.fade(0x220e151e,opacity),MenuArt.fade(0x05080d10,opacity));
        g.fillGradient(0,h*2/3,w,h,MenuArt.fade(0x00051418,opacity),MenuArt.fade(0x99051418,opacity));
        g.fillGradient(0,0,w,h/4,MenuArt.fade(0x25090f1a,opacity),MenuArt.fade(0x00090f1a,opacity));
        int count = SlamaonClient.settings.particles == 2 ? 72 : SlamaonClient.settings.particles == 1 ? 28 : 0;
        for (int i=0; i<count; i++) {
            float depth = i%3==0 ? 1.6f : i%3==1 ? 1 : .55f;
            int px = (int)(wrap(X[i]+t*0.008*SPEED[i]+Math.sin(t*.4+PHASE[i])*.025)*(w+30))-15;
            int py = (int)(wrap(Y[i]+t*.025*SPEED[i])*(h+20))-10;
            int size = Math.max(1,(int)(depth * Math.max(.8,w/600f)));
            int color = i%3==2 ? 0x88f5c2dd : 0xeef9d4e4;
            if (i%5==0) {
                int a=(int)(55+55*(Math.sin(t*1.6+PHASE[i])+1)/2);
                g.fill(px-2,py-2,px+size+2,py+size+2,MenuArt.fade((a/4<<24)|0xdafa94,opacity));
                g.fill(px,py,px+size,py+size,MenuArt.fade((a<<24)|0xf4ffc8,opacity));
            } else {
                g.pose().pushMatrix();g.pose().translate(px,py);g.pose().rotate((float)(Math.sin(t+PHASE[i])*.8));
                g.fill(0,0,size*2,size,MenuArt.fade(color,opacity));g.fill(size/2,size,size*2,size+Math.max(1,size/2),MenuArt.fade(0x99e99cbc,opacity));g.pose().popMatrix();
            }
        }
        // Thin shifting highlights across the water create a second independent motion layer.
        if (SlamaonClient.settings.animations && SlamaonClient.settings.particles>0) {
            for(int i=0;i<12;i++) {
                int px=(int)(w*(.18+X[i]*.65)+Math.sin(t*.6+i)*7), py=(int)(h*(.57+Y[i]*.2));
                int a=(int)(8+12*(Math.sin(t*1.2+i)+1));
                g.fill(px,py,px+4+(int)(X[i]*15),py+1,MenuArt.fade((a<<24)|0xf7dfbb,opacity));
            }
        }
    }
    private static double wrap(double d) { return d-Math.floor(d); }
}
