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
        void slamaon$setLocal(boolean local, Cosmetic left, Cosmetic right);
        boolean slamaon$isLocal();
        Cosmetic slamaon$held(boolean left);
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
        submitHand(pose, collector, light, state, appearance.slamaon$held(true), true);
        submitHand(pose, collector, light, state, appearance.slamaon$held(false), false);
        for (Cosmetic item : equipped) {
            if (item.slot().held()) continue;
            pose.pushPose();
            try {
                model.root().translateAndRotate(pose);
                Joint joint = item.boxes().getFirst().joint();
                switch (joint) {
                    case HEAD -> model.head.translateAndRotate(pose);
                    case BODY -> model.body.translateAndRotate(pose);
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

    private void submitHand(PoseStack pose, SubmitNodeCollector collector, int light,
                            AvatarRenderState state, Cosmetic item, boolean left) {
        if (item == null) return;
        var model = getParentModel();
        pose.pushPose();
        try {
            model.root().translateAndRotate(pose);
            (left ? model.leftArm : model.rightArm).translateAndRotate(pose);
            pose.translate((left ? 1 : -1) / 16f, 9.5f / 16f, -1.5f / 16f);
            pose.rotate(com.mojang.math.Axis.XP, 1.15f);
            CosmeticModel.submit(item, pose, collector, light, state.outlineColor);
        } finally {
            pose.popPose();
        }
    }
}
