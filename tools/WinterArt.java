import dev.slamaon.menu.CosmeticCatalog;
import dev.slamaon.menu.CosmeticCatalog.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.nio.file.*;
import java.util.*;
import javax.imageio.ImageIO;

/** Deterministic pixel sprites. Model plates and thumbnails share one palette and mesh. */
public class WinterArt {
    static Path root;
    static final int[][] colors = {
        {0xd63149,0xfff6df,0xffbb39,0x382237},
        {0x368fed,0xeaffff,0x5bfcf0,0x163156},
        {0x9158ce,0xf4f3ff,0xff986b,0x302049},
        {0x128473,0xe0fff7,0xffcb55,0x123541},
        {0xfb713e,0xffedb5,0xffbf47,0x51213e},
        {0x34d8bd,0x9bdcff,0xe9a4ff,0x28225d}
    };
    static BufferedImage image(int w,int h) { return new BufferedImage(w,h,BufferedImage.TYPE_INT_ARGB); }
    static void save(BufferedImage b,String name) throws Exception {
        Path path=root.resolve(name+".png");
        Files.createDirectories(path.getParent());
        ImageIO.write(b,"png",path.toFile());
    }
    static Color shade(int rgb,int n) {
        return new Color(Math.clamp((rgb>>16)+n,0,255),Math.clamp((rgb>>8&255)+n,0,255),Math.clamp((rgb&255)+n,0,255));
    }
    static void texture(Cosmetic c) throws Exception {
        var b=image(128,128);
        var random=new Random(c.id().hashCode());
        for(int y=0;y<128;y++) for(int x=0;x<128;x++) {
            int m=x/64+2*(y/64);
            int grain=random.nextInt(13)-6;
            int stripe=(x+y*2+c.style())%11;
            int value=switch(m) {
                case 0 -> stripe==0?30:stripe<5?6:-14;
                case 1 -> (x+y)%5==0?-17:0;
                case 2 -> stripe<3?48:stripe>8?-20:0;
                default -> (x+2*(y/4))%4==0?19:-5;
            };
            b.setRGB(x,y,shade(colors[c.style()][m],grain+value).getRGB());
        }
        save(b,"cosmetics/"+c.id());
    }

    record Face(double[] x,double[] y,int color) {}
    static void icon(Cosmetic c) throws Exception {
        var boxes=new ArrayList<>(c.boxes());
        boolean back=c.slot()==Slot.CAPE||c.slot()==Slot.WINGS;
        boxes.sort(Comparator.comparingDouble(b->(back?1:-1)*(b.z()+b.depth()/2)+.32*b.x()+.22*b.y()));
        var faces=new ArrayList<Face>();
        double minX=999,minY=999,maxX=-999,maxY=-999;
        for(var b:boxes) {
            if(b.motion()==Motion.SPARK) continue;
            double x=b.x(),y=b.y(),z=back?-b.z()-b.depth():b.z();
            double a=x+.38*z,d=y-.24*z,w=b.width(),h=b.height(),u=.38*b.depth(),v=.24*b.depth();
            int col=colors[c.style()][b.material()];
            faces.add(new Face(new double[]{a,a+u,a+w+u,a+w},new double[]{d,d-v,d-v,d},shade(col,40).getRGB()));
            faces.add(new Face(new double[]{a+w,a+w+u,a+w+u,a+w},new double[]{d,d-v,d+h-v,d+h},shade(col,-42).getRGB()));
            faces.add(new Face(new double[]{a,a+w,a+w,a},new double[]{d,d,d+h,d+h},col));
            minX=Math.min(minX,a); maxX=Math.max(maxX,a+w+u);
            minY=Math.min(minY,d-v); maxY=Math.max(maxY,d+h);
        }
        var b=image(64,64);
        var g=b.createGraphics();
        double scale=56/Math.max(maxX-minX,maxY-minY);
        for(int pass=0;pass<2;pass++) for(var face:faces) {
            Polygon poly=new Polygon();
            for(int j=0;j<4;j++) poly.addPoint((int)Math.round(32+(face.x[j]-(minX+maxX)/2)*scale),
                (int)Math.round(32+(face.y[j]-(minY+maxY)/2)*scale));
            if(pass==0) {
                g.setColor(new Color(0x0b1b38)); g.setStroke(new BasicStroke(4)); g.drawPolygon(poly);
            } else {
                g.setColor(new Color(face.color)); g.fillPolygon(poly);
            }
        }
        g.dispose();
        save(b,"cosmetics/icons/"+c.id());
    }

    static void trim() throws Exception {
        var b=image(512,132);
        var r=new Random(731);
        for(int x=4;x<508;x++) {
            double ridge=Math.sin(.063*x)+.52*Math.cos(.17*x)+.22*Math.sin(.31*x);
            int top=(int)(33+6*ridge)+r.nextInt(2);
            int base=48+(int)(2*Math.sin(x*.15));
            for(int y=top;y<=base;y++) {
                int col=y<top+3?0xffffff:y<top+6?0xe4f8ff:y>base-3?0x548bcc:y>base-6?0x97cef6:0xc2e8ff;
                b.setRGB(x,y,0xff000000|col);
            }
        }
        for(int x=7;x<500;x+=12+r.nextInt(17)) {
            int len=6+r.nextInt(17), radius=2+r.nextInt(4);
            for(int y=0;y<len;y++) {
                int w=radius*(len-y)/len;
                for(int dx=-w;dx<=w;dx++)
                    b.setRGB(x+dx,47+y,0xff000000|(dx==-w?0xf3ffff:dx==w?0x3c77bc:dx<0?0xabf3ff:0x68bdea));
            }
        }
        for(int x=1;x<511;x++) {
            int h=(int)(Math.max(0,1-Math.min(x,512-x)/90.)*(15+5*Math.sin(x*.12)));
            for(int y=0;y<h;y++) b.setRGB(x,123-y,y>=h-3?0xffffffff:y>4?0xffb3e4ff:0xff699edb);
        }
        save(b,"gui/winter_trim");
        b=image(15,15);
        for(int i=0;i<15;i++) {
            b.setRGB(i,7,0xffffffff); b.setRGB(7,i,0xffffffff);
            if(i>=2&&i<=12) { b.setRGB(i,i,0xffc7efff); b.setRGB(14-i,i,0xffc7efff); }
        }
        for(int s:new int[]{-1,1}) for(int t:new int[]{-1,1}) {
            b.setRGB(7+s,7+4*t,0xffffffff); b.setRGB(7+4*t,7+s,0xffffffff);
        }
        save(b,"gui/snow_star");
        b=image(128,36);
        for(int x=0;x<128;x++) {
            int ridge=(int)(27+3*Math.sin(x*.11)+2*Math.cos(x*.17));
            for(int y=0;y<36;y++) {
                int col=y==0?0xd7faff:y<3?0x79bad9:y>=ridge?0x30537b:0x17355d;
                b.setRGB(x,y,shade(col,Math.max(0,15-y)*2).getRGB());
            }
        }
        for(int x:new int[]{8,17,109,119}) {
            int top=x%2==0?9:15;
            for(int y=top;y<32;y++) {
                int w=(y-top)/4+(y-top)%6/2;
                for(int j=-w;j<=w;j++) b.setRGB(x+j,y,Math.abs(j)==w?0xff699bb0:0xff16435a);
            }
        }
        save(b,"gui/polar_night");
    }

    public static void main(String[] args) throws Exception {
        root=Path.of(args[0],"assets/slamaon/textures");
        trim();
        var ids=new HashSet<String>();
        for(var slot:Slot.values()) for(var c:CosmeticCatalog.forSlot(slot)) {
            if(!ids.add(c.id())||c.boxes().isEmpty()) throw new IllegalStateException(c.id());
            for(var b:c.boxes()) if(b.width()<=0||b.height()<=0||b.depth()<=0||
                2*(b.width()+b.depth())>64||b.height()+b.depth()>64) throw new IllegalStateException(b.toString());
            texture(c);
            icon(c);
        }
        System.out.println(ids.size()+" cosmetics baked");
    }
}
