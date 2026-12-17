package dev.slamaon.menu;

import java.nio.file.*;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicReference;
import javax.swing.JFileChooser;
import javax.swing.SwingUtilities;
import javax.swing.filechooser.FileNameExtensionFilter;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Also usable in fullscreen, under headless launchers and without a shell dialog. */
public final class SkinFiles extends Screen {
    private record Entry(Path path,boolean folder) {}
    private final LocalSkinScreen parent;
    private static Path last = Path.of(System.getProperty("user.home",".")).toAbsolutePath();
    private Path dir = last;
    private List<Entry> files=List.of();
    private int page, request;
    private String message="";
    private boolean started, dialog;
    private final SakuraScene scene=new SakuraScene();

    SkinFiles(LocalSkinScreen parent) {
        super(Component.literal("Выбор PNG"));
        this.parent=parent;
    }

    private void open(Path destination) {
        int ticket=++request;
        dir=destination;
        files=List.of();
        page=0;
        message="Загрузка…";
        rebuildWidgets();
        CompletableFuture.supplyAsync(()->{
            if (destination==null) {
                var roots=new ArrayList<Entry>();
                for(Path p:FileSystems.getDefault().getRootDirectories()) roots.add(new Entry(p,true));
                return List.copyOf(roots);
            }
            try(var paths=Files.list(destination)) {
                return paths.map(p->new Entry(p,Files.isDirectory(p)))
                    .filter(e->e.folder || e.path.toString().toLowerCase(Locale.ROOT).endsWith(".png"))
                    .sorted(Comparator.comparing(Entry::folder).reversed()
                        .thenComparing(e->e.path.getFileName().toString(),String.CASE_INSENSITIVE_ORDER))
                    .toList();
            } catch(java.io.IOException e) { throw new java.util.concurrent.CompletionException(e); }
        }).whenComplete((list,error)->minecraft.execute(()->{
            if(ticket!=request || minecraft.gui.screen()!=this) return;
            files=error==null?list:List.of();
            message=error!=null?"Нет доступа к папке":files.isEmpty()?"Здесь нет PNG":"";
            rebuildWidgets();
        }));
    }

    @Override public void tick() {
        if(!started) { started=true; open(dir); }
    }

    private SakuraButton button(int x,int y,int w,String label,Runnable action) {
        return addRenderableWidget(new SakuraButton(x,y,w,18,label,-1,SakuraButton.Kind.SMALL,action));
    }
    @Override protected void init() {
        int w=Math.min(width-20,370),x=(width-w)/2;
        int rows=Math.max(1,(height-89)/21);
        int pages=Math.max(1,(files.size()+rows-1)/rows);
        page=Math.min(page,pages-1);
        button(x,28,w/3-2,"Вверх",()->open(dir==null?last:dir.getParent()));
        button(x+w/3,28,w/3-2,"Домой",()->open(Path.of(System.getProperty("user.home","."))));
        button(x+2*w/3,28,w-2*w/3,"Диски",()->open(null));
        for(int i=0;i<rows && page*rows+i<files.size();i++) {
            var entry=files.get(page*rows+i);
            var p=entry.path;
            String name=p.getFileName()==null?p.toString():p.getFileName().toString();
            button(x,50+i*21,w,(entry.folder?"▸  ":"PNG  ")+name,()->{
                if(entry.folder) open(p);
                else {
                    last=p.getParent();
                    minecraft.gui.setScreen(parent);
                    parent.onFilesDrop(List.of(p));
                }
            });
        }
        int y=height-26;
        button(x,y,25,"‹",()->{page--;rebuildWidgets();}).active=page>0;
        button(x+28,y,25,"›",()->{page++;rebuildWidgets();}).active=page+1<pages;
        int half=(w-60)/2;
        button(x+56,y,half,"Выбрать файл…",this::nativeDialog).active=!dialog;
        button(x+60+half,y,w-60-half,"Назад   "+(page+1)+" / "+pages,this::onClose);
    }

    /** Opens the platform file chooser on Swing's event thread, without LWJGL tinyfd. */
    private Path choosePng(Path folder) throws Exception {
        AtomicReference<Path> selected=new AtomicReference<>();
        SwingUtilities.invokeAndWait(()->{
            JFileChooser chooser=new JFileChooser(folder.toFile());
            chooser.setDialogTitle("Выберите PNG-скин");
            chooser.setFileSelectionMode(JFileChooser.FILES_ONLY);
            chooser.setAcceptAllFileFilterUsed(false);
            chooser.setFileFilter(new FileNameExtensionFilter("PNG image (*.png)","png"));
            if(chooser.showOpenDialog(null)==JFileChooser.APPROVE_OPTION) {
                Path candidate=chooser.getSelectedFile().toPath();
                if(candidate.getFileName().toString().toLowerCase(Locale.ROOT).endsWith(".png"))
                    selected.set(candidate);
            }
        });
        return selected.get();
    }

    private void nativeDialog() {
        if(dialog) return;
        dialog=true;
        var folder=dir==null?last:dir;
        CompletableFuture.supplyAsync(()->{
            try { return choosePng(folder); }
            catch(Exception e) { throw new java.util.concurrent.CompletionException(e); }
        }).whenComplete((selected,error)->minecraft.execute(()->{
            dialog=false;
            if(minecraft.gui.screen()!=this) return;
            if(error!=null) {
                message="Используйте список папок";
                SlamaonClient.LOG.warn("System file dialog unavailable",error);
            } else if(selected!=null) {
                last=selected.toAbsolutePath().getParent();
                minecraft.gui.setScreen(parent);
                parent.onFilesDrop(List.of(selected));
            } else rebuildWidgets();
        }));
    }

    @Override public void onFilesDrop(List<Path> files) {
        if(files.isEmpty()) return;
        last=files.getFirst().toAbsolutePath().getParent();
        minecraft.gui.setScreen(parent);
        parent.onFilesDrop(files);
    }

    @Override public void extractRenderState(GuiGraphicsExtractor g,int mx,int my,float dt) {
        if(minecraft.level==null) scene.draw(g,width,height,mx,my,false);
        g.fill(0,0,width,height,0xdb08142b);
        String title=dir==null?"Диски":dir.toString();
        MenuArt.text(g,title,width/2f,10,Math.min(.88f,(width-24f)/Math.max(1,MenuArt.width(title))),0xffc7efff,true);
        if(!message.isEmpty()) MenuArt.text(g,message,width/2f,height/2f,.85f,0xffffffff,true);
        super.extractRenderState(g,mx,my,dt);
    }
    @Override public void extractBackground(GuiGraphicsExtractor g,int x,int y,float dt) {}
    @Override public void onClose() { minecraft.gui.setScreen(parent); }
    @Override public boolean isPauseScreen() { return false; }
}
