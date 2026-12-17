package dev.slamaon.menu;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.PlayerModelType;
import net.minecraft.world.entity.player.PlayerSkin;
import java.util.function.Supplier;

/** Uses the signed-in account's SkinManager lookup; never resolves a skin from the menu alias. */
public final class AccountSkinWidget extends AbstractWidget {
    private final PreviewModel wide,slim;
    private final Supplier<PlayerSkin> skin;
    private float yaw=15,headX,headY,rotation;
    private double spin;
    private long last;
    private final String requestedName;
    private java.util.concurrent.CompletableFuture<java.util.Optional<PlayerSkin>> namedSkin;
    public AccountSkinWidget(int x,int y,int w,int h) {
        super(x,y,w,h,Component.literal("Скин вашего аккаунта."));
        var mc=Minecraft.getInstance();var models=mc.getEntityModels();
        wide=new PreviewModel(models.bakeLayer(ModelLayers.PLAYER));
        slim=new PreviewModel(models.bakeLayer(ModelLayers.PLAYER_SLIM));
        skin=mc.getSkinManager().createLookup(mc.getGameProfile(),false);
        requestedName=SlamaonClient.settings.skinName.isBlank()?SlamaonClient.accountName():SlamaonClient.settings.skinName;
    }
    private CosmeticCatalog.Slot previewSlot;
    public void previewSlot(CosmeticCatalog.Slot slot) { previewSlot = slot; }

    public void setRotation(float rotation) { this.rotation = rotation; }

    @Override protected void extractWidgetRenderState(GuiGraphicsExtractor g,int mx,int my,float delta) {
        long now=System.nanoTime();float dt=last==0?.016f:Math.min(.1f,(now-last)/1e9f);last=now;
        float blend=SlamaonClient.settings.animations?1-(float)Math.exp(-dt*5):1;
        float targetY=Math.clamp((mx-(getX()+width/2f))*.035f,-13,13);
        float targetX=Math.clamp((my-(getY()+height*.25f))*.025f,-9,9);
        if(SlamaonClient.settings.animations&&SlamaonClient.settings.rotateSkin)spin=(spin+dt*12)%360;
        yaw+=(float)Math.IEEEremainder(15+spin+rotation+targetY-yaw,360)*blend;headY+=(targetY*.012f-headY)*blend;headX+=(targetX*.012f-headX)*blend;
        var value=skin.get();
        boolean explicit=!SlamaonClient.settings.skinName.isBlank();
        boolean standard=value.body().texturePath().getPath().startsWith("textures/entity/player/");
        if((explicit||standard)&&SkinLookup.valid(requestedName)) {
            if(namedSkin==null)namedSkin=SkinLookup.load(requestedName,false);
            var resolved=namedSkin.getNow(java.util.Optional.empty());
            if(resolved.isPresent())value=resolved.get();
        }
        var local = LocalSkin.current();
        if(local != null)value=local;
        var model=value.model()==PlayerModelType.SLIM?slim:wide;
        double t=MenuArt.time();
        model.bob=SlamaonClient.settings.animations?(float)Math.toRadians(Math.cos(Math.toRadians(t*103.2))*2.865+2.865):.05f;
        model.lookX=headX;model.lookY=headY;
        float breathe=SlamaonClient.settings.animations?(float)Math.sin(t*1.6)*.25f:0;
        g.fill(getX()+width/4,getBottom()-3,getRight()-width/4,getBottom()-1,0x50051216);
        var outfit = WardrobeOutfit.equipped();
        model.rightHeld = WardrobeOutfit.get(CosmeticCatalog.Slot.SWORD) != null;
        var tool = previewSlot != null && previewSlot.held() && previewSlot != CosmeticCatalog.Slot.SWORD
            ? previewSlot : WardrobeOutfit.previewTool();
        model.leftHeld = tool != null && WardrobeOutfit.get(tool) != null;
        var texture = value.body().texturePath();
        if (!MenuArt.textureReady(texture)) return;
        float scale = (outfit.isEmpty() ? .97f : .76f) * height / 2.125f;
        if (WardrobeOutfit.get(CosmeticCatalog.Slot.WINGS)!=null) scale=Math.min(scale,width*.36f);
        final float drawingScale=scale;
        float pitch = -5 + breathe;
        if (outfit.isEmpty()) {
            g.skin(model, texture, drawingScale, pitch, yaw, -1.0625f, getX(), getY(), getRight(), getBottom());
        } else {
            WardrobePreviewRenderer.draw(g, () -> {
                g.skin(model, texture, drawingScale, pitch, yaw, -1.0625f, getX(), getY(), getRight(), getBottom());
                for (var item : outfit) {
                    if (item.imported()) continue;
                    if (item.slot().held() && item.slot()!=CosmeticCatalog.Slot.SWORD && item.slot()!=tool) continue;
                    var accessory = CosmeticModel.preview(item, headX, headY, model.bob);
                    if (!MenuArt.textureReady(accessory.texture())) continue;
                    g.skin(accessory, accessory.texture(), drawingScale, pitch, yaw, -1.0625f, getX(), getY(), getRight(), getBottom());
                }
            });
        }
    }
    private static final class PreviewModel extends Model.Simple {
        float bob,lookX,lookY;
        boolean rightHeld,leftHeld;
        PreviewModel(net.minecraft.client.model.geom.ModelPart root) { super(root,RenderTypes::entityTranslucent); }
        @Override public void setupAnim(net.minecraft.util.Unit state) {
            super.setupAnim(state);
            root().getChild("left_arm").zRot=-bob;root().getChild("right_arm").zRot=bob;
            if(leftHeld)root().getChild("left_arm").xRot=-.5f;
            if(rightHeld)root().getChild("right_arm").xRot=-.5f;
            root().getChild("head").xRot=lookX;root().getChild("head").yRot=lookY;
            if(root().hasChild("left_sleeve"))root().getChild("left_sleeve").loadPose(root().getChild("left_arm").storePose());
            if(root().hasChild("right_sleeve"))root().getChild("right_sleeve").loadPose(root().getChild("right_arm").storePose());
            if(root().hasChild("hat"))root().getChild("hat").loadPose(root().getChild("head").storePose());
        }
    }
    @Override public net.minecraft.client.gui.ComponentPath nextFocusPath(net.minecraft.client.gui.navigation.FocusNavigationEvent event) { return null; }
    @Override public boolean mouseClicked(net.minecraft.client.input.MouseButtonEvent event,boolean doubleClick) { return false; }
    @Override protected void updateWidgetNarration(NarrationElementOutput out) { out.add(NarratedElementType.TITLE,getMessage()); }
}
