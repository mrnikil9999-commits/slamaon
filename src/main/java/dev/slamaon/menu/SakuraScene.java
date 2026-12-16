package dev.slamaon.menu;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import java.util.Random;

/** Continuous time, three depth layers, official Bedrock cherry petal sprite atlas. */
public final class SakuraScene {
    private static final float[] X=new float[108],Y=new float[108],SPEED=new float[108],PHASE=new float[108];
    static {
        Random r=new Random(0x5A4A2026);
        for(int i=0;i<X.length;i++) {X[i]=r.nextFloat();Y[i]=r.nextFloat();SPEED[i]=.6f+r.nextFloat();PHASE[i]=r.nextFloat()*6.28f;}
    }
    private float mouseX,mouseY;
    private long lastFrame;
    public void draw(GuiGraphicsExtractor g,int w,int h,int mx,int my,boolean loading) { draw(g,w,h,mx,my,loading,1); }
    public void draw(GuiGraphicsExtractor g,int w,int h,int mx,int my,boolean loading,float opacity) {
        if(VideoBackground.draw(g,w,h,opacity))return;
        double t=MenuArt.time();long now=System.nanoTime();
        float dt=lastFrame==0?.016f:Math.min(.1f,(now-lastFrame)/1e9f);lastFrame=now;
        float blend=1-(float)Math.exp(-dt*3.5);
        float tx=SlamaonClient.settings.parallax&&SlamaonClient.settings.animations&&!loading?(mx/(float)Math.max(w,1)-.5f)*9:0;
        float ty=SlamaonClient.settings.parallax&&SlamaonClient.settings.animations&&!loading?(my/(float)Math.max(h,1)-.5f)*5:0;
        mouseX+=(tx-mouseX)*blend;mouseY+=(ty-mouseY)*blend;
        float cover=Math.max((w+30)/(float)MenuArt.backgroundWidth,(h+30)/(float)MenuArt.backgroundHeight);
        int iw=(int)Math.ceil(MenuArt.backgroundWidth*cover),ih=(int)Math.ceil(MenuArt.backgroundHeight*cover);
        float dx=(w-iw)/2f+mouseX+(float)Math.sin(t*.12)*3,dy=(h-ih)/2f+mouseY+(float)Math.cos(t*.09)*2;
        g.enableScissor(0,0,w,h);
        g.pose().pushMatrix();g.pose().translate(dx,dy);
        MenuArt.image(g,MenuArt.BACKGROUND,0,0,iw,ih,opacity);g.pose().popMatrix();
        g.fillGradient(0,0,w,h,MenuArt.fade(0x180d171f,opacity),MenuArt.fade(0x07141d1c,opacity));
        // Dappled canopy shadows move independently from the camera and leaves.
        for(int i=0;i<10;i++) {
            float sx=w*(.04f+i*.12f)+(float)Math.sin(t*.19+PHASE[i])*9;
            g.pose().pushMatrix();g.pose().translate(sx,-h*.1f);g.pose().rotate(-.27f+(float)Math.sin(t*.13+i)*.025f);
            for(int j=0;j<3;j++) {
                int size=(int)(w*(.016f+j*.018f));
                g.fillGradient(-size,0,size,(int)(h*1.3),MenuArt.fade(0x070b1821,opacity),MenuArt.fade(0x020b1821,opacity));
            }
            g.pose().popMatrix();
        }
        // Broad translucent shafts pulse slowly as foliage passes in front of the sun.
        for(int i=0;i<4;i++) {
            float sx=w*(.18f+i*.09f)+(float)Math.sin(t*.11+i)*5;
            int a=(int)(5+3*(Math.sin(t*.23+i)+1));
            g.pose().pushMatrix();g.pose().translate(sx,-h*.2f);g.pose().rotate(-.28f+(float)Math.sin(t*.09+i)*.015f);
            int beam=Math.max(9,w/25);
            g.fillGradient(-beam,0,beam,(int)(h*1.25),MenuArt.fade((a<<24)|0xffe6b2,opacity),MenuArt.fade(0x00ffe6b2,opacity));
            g.pose().popMatrix();
        }
        int count=SlamaonClient.settings.particles==2?96:SlamaonClient.settings.particles==1?36:0;
        var petalTexture = BedrockAssets.id("cherry_petal_atlas");
        if (!MenuArt.textureReady(petalTexture)) count = 0;
        for(int i=0;i<count;i++) {
            int layer=i%3;float depth=layer==0?.65f:layer==1?1.1f:1.75f;
            float px=(float)(wrap(X[i]+t*.006*SPEED[i]+Math.sin(t*.48+PHASE[i])*.035)*(w+36))-18;
            float py=(float)(wrap(Y[i]+t*.018*SPEED[i]*depth)*(h+28))-14;
            float size=Math.max(2,Math.min(7,h/180f*depth));
            float a=opacity*(layer==0?.38f:layer==1?.7f:.95f);
            if(py>h*.64f) {
                int shadow=(int)(8*(1-(py-h*.64)/(h*.36)));
                g.fill((int)px+2,(int)py+5,(int)(px+size*2)+3,(int)py+6,MenuArt.fade((Math.max(0,shadow)<<24)|0x06121b,opacity));
            }
            g.pose().pushMatrix();g.pose().translate(px+mouseX*depth*.35f,py+mouseY*depth*.2f);
            g.pose().rotate((float)(PHASE[i]+t*(i%2==0?.34:-.29)));
            g.pose().scale(.3f+(float)Math.abs(Math.cos(t*.8+PHASE[i]))*.7f,1);
            int tile=i%12;
            g.blit(RenderPipelines.GUI_TEXTURED,petalTexture,0,0,(tile%4)*3,(tile/4)*3,(int)Math.ceil(size),(int)Math.ceil(size),3,3,12,9,MenuArt.fade(0xffffffff,a));
            g.pose().popMatrix();
        }
        // Water glints travel at a slower speed than the airborne particles.
        for(int i=0;i<15;i++) {
            int px=(int)(w*(.16+X[i]*.7)+Math.sin(t*.45+i)*7),py=(int)(h*(.60+Y[i]*.2));
            int a=(int)(6+10*(Math.sin(t*1.1+i)+1));
            g.fillGradient(px,py,px+5+(int)(X[i]*15),py+2,MenuArt.fade((a<<24)|0xfce6b8,opacity),MenuArt.fade(0x00fce6b8,opacity));
        }
        g.fillGradient(0,h*3/4,w,h,MenuArt.fade(0x00051418,opacity),MenuArt.fade(0xa0051418,opacity));
        g.fillGradient(0,0,w,h/5,MenuArt.fade(0x30090f1a,opacity),MenuArt.fade(0x00090f1a,opacity));
        g.disableScissor();
    }
    private static double wrap(double value) { return value-Math.floor(value); }
}
