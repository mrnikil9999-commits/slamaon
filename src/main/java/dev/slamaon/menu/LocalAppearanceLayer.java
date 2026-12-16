package dev.slamaon.menu;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.slamaon.menu.CosmeticCatalog.Cosmetic;
import dev.slamaon.menu.CosmeticCatalog.Joint;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;

public final class LocalAppearanceLayer extends RenderLayer<AvatarRenderState, PlayerModel> {
    public interface LocalState {
        void slamaon$setLocal(boolean local, boolean leftOccupied, boolean rightOccupied);
        boolean slamaon$isLocal();
        boolean slamaon$handOccupied(boolean left);
    }

    public LocalAppearanceLayer(RenderLayerParent<AvatarRenderState, PlayerModel> parent) { super(parent); }

    @Override public void submit(PoseStack pose, SubmitNodeCollector collector, int light,
                                 AvatarRenderState state, float angle, float distance) {
        LocalState appearance = (LocalState) (Object) state;
        if (!appearance.slamaon$isLocal() || state.isInvisible) return;
        var equipped = WardrobeOutfit.equipped();
        if (equipped.isEmpty()) return;
        var model = getParentModel();
        model.setupAnim(state);
        for (Cosmetic item : equipped) {
            pose.pushPose();
            try {
                model.root().translateAndRotate(pose);
                Joint joint = item.boxes().getFirst().joint();
                switch (joint) {
                    case HEAD -> model.head.translateAndRotate(pose);
                    case BODY -> model.body.translateAndRotate(pose);
                    case RIGHT_HAND, LEFT_HAND -> {
                        boolean left = joint == Joint.LEFT_HAND;
                        if (appearance.slamaon$handOccupied(left)) {
                            model.body.translateAndRotate(pose);
                            pose.translate((left ? 7 : -7) / 16f, .95f, .15f);
                            pose.rotate(com.mojang.math.Axis.ZP, left ? .55f : -.55f);
                            pose.scale(.68f, .68f, .68f);
                        } else hand(pose, left ? model.leftArm : model.rightArm, left);
                    }
                    case SHOULDER -> {
                        model.body.translateAndRotate(pose);
                        pose.translate(-9 / 16f, -1 / 16f, 0.5f / 16f);
                    }
                }
                CosmeticModel.submit(item, pose, collector, light, state.outlineColor);
            } finally {
                pose.popPose();
            }
        }
    }

    public static void hand(PoseStack pose, net.minecraft.client.model.geom.ModelPart arm, boolean left) {
        arm.translateAndRotate(pose);
        pose.translate((left ? 1 : -1) / 16f, 9.5f / 16f, -1.5f / 16f);
        pose.rotate(com.mojang.math.Axis.XP, -.8f);
    }
}
