package dev.slamaon.menu;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.slamaon.menu.CosmeticCatalog.Box;
import dev.slamaon.menu.CosmeticCatalog.Cosmetic;
import dev.slamaon.menu.CosmeticCatalog.Joint;
import dev.slamaon.menu.CosmeticCatalog.Motion;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Unit;

import java.util.IdentityHashMap;
import java.util.Map;

public final class CosmeticModel extends Model.Simple {
    private static final Map<Cosmetic, CosmeticModel> PREVIEW = new IdentityHashMap<>();
    private static final Map<Cosmetic, CosmeticModel> WORLD = new IdentityHashMap<>();

    private final Cosmetic item;
    private final net.minecraft.client.model.geom.ModelPart[] parts;
    private final Identifier texture;
    private final boolean preview;
    private float headPitch, headYaw, armSwing;

    private CosmeticModel(Cosmetic item, boolean preview) {
        super(bake(item), RenderTypes::entityTranslucent);
        this.item = item;
        parts = new net.minecraft.client.model.geom.ModelPart[item.boxes().size()];
        var rootJoint = root().getChild("joint");
        for (int i=0;i<parts.length;i++) parts[i]=rootJoint.getChild("box"+i);
        this.preview = preview;
        texture = Identifier.fromNamespaceAndPath("slamaon", "textures/cosmetics/" + item.id() + ".png");
    }

    public static CosmeticModel preview(Cosmetic item, float pitch, float yaw, float arms) {
        CosmeticModel model = PREVIEW.computeIfAbsent(item, key -> new CosmeticModel(key, true));
        model.headPitch = pitch;
        model.headYaw = yaw;
        model.armSwing = arms;
        return model;
    }

    private static final Map<Cosmetic, Identifier> ICONS = new IdentityHashMap<>();
    public static Identifier icon(Cosmetic item) {
        return ICONS.computeIfAbsent(item, key -> {
            String path = "textures/cosmetics/icons/" + key.id() + ".png";
            if (key.imported() && CosmeticModel.class.getResource("/assets/slamaon/"+path)==null)
                return WinterPanel.STAR;
            return Identifier.fromNamespaceAndPath("slamaon",path);
        });
    }

    public Identifier texture() { return texture; }

    public static void submit(Cosmetic item, PoseStack pose, SubmitNodeCollector collector, int light, int outline) {
        CosmeticModel model = WORLD.computeIfAbsent(item, key -> new CosmeticModel(key, false));
        collector.submitModel(model, Unit.INSTANCE, pose, RenderTypes.entityTranslucent(model.texture),
            light, OverlayTexture.NO_OVERLAY, outline);
    }

    private static net.minecraft.client.model.geom.ModelPart bake(Cosmetic item) {
        var mesh = new MeshDefinition();
        var joint = mesh.getRoot().addOrReplaceChild("joint", CubeListBuilder.create(), PartPose.ZERO);
        for (int i = 0; i < item.boxes().size(); i++) {
            Box box = item.boxes().get(i);
            float x = pivotX(box), y = pivotY(box), z = pivotZ(box);
            var cubes = CubeListBuilder.create().texOffs(box.material() % 2 * 64, box.material() / 2 * 64)
                .addBox(box.x() - x, box.y() - y, box.z() - z, box.width(), box.height(), box.depth());
            joint.addOrReplaceChild("box" + i, cubes, PartPose.offset(x, y, z));
        }
        return LayerDefinition.create(mesh, 128, 128).bakeRoot();
    }

    private static float pivotX(Box box) {
        return switch (box.motion()) {
            case SPARK -> box.x()+box.width()/2;
            case LEFT_WING -> -2;
            case RIGHT_WING -> 2;
            default -> 0;
        };
    }

    private static float pivotY(Box box) {
        return switch (box.motion()) {
            case LEFT_WING, RIGHT_WING -> 3;
            case CHARM, SPARK -> box.y();
            case CAPE -> 2;
            default -> 0;
        };
    }

    private static float pivotZ(Box box) {
        return switch (box.motion()) {
            case SPARK -> box.z()+box.depth()/2;
            case LEFT_WING, RIGHT_WING, CAPE -> 4;
            default -> 0;
        };
    }

    @Override public void setupAnim(Unit state) {
        super.setupAnim(state);
        var joint = root().getChild("joint");
        Joint anchor = item.boxes().getFirst().joint();
        if (preview) {
            switch (anchor) {
                case HEAD -> { joint.xRot = headPitch; joint.yRot = headYaw; }
                case RIGHT_HAND -> { joint.x = -6.5f; joint.y = 10.3f; joint.z = -5.8f; joint.zRot = armSwing; joint.xRot = .95f; }
                case LEFT_HAND -> { joint.x = 6.5f; joint.y = 10.3f; joint.z = -5.8f; joint.zRot = -armSwing; joint.xRot = .95f; }
                case SHOULDER -> { joint.x = -9; joint.y = -1; joint.z = .5f; }
                case BODY -> { }
            }
        }
        double t = SlamaonClient.settings.animations ? System.nanoTime() / 1e9 : 0;
        double phase = t * (2.1 + item.style() * .24) + item.style() * .47;
        float wave = (float) Math.sin(phase);
        for (int i = 0; i < item.boxes().size(); i++) {
            Box box = item.boxes().get(i);
            var part = parts[i];
            Motion motion = box.motion();
            switch (motion) {
                case LEFT_WING, RIGHT_WING -> {
                    int direction = motion == Motion.LEFT_WING ? -1 : 1;
                    float reach = Math.abs(box.x()+box.width()/2)-2;
                    double beat = phase-reach*.048;
                    part.yRot = -direction * (.34f + (float)Math.sin(beat)*.23f);
                    part.zRot = direction * (.04f + (float)Math.cos(beat)*.13f);
                    part.y = 3 + wave*.38f;
                }
                case CAPE -> part.xRot = .16f + wave * .12f;
                case FLOAT -> { part.y = wave * .85f; part.x = (float) Math.sin(phase * .47) * .45f; }
                case SPARK -> {
                    part.y = pivotY(box) - 1.1f + wave * 1.1f;
                    part.x = pivotX(box) + (float) Math.cos(phase) * .85f;
                    part.yRot = (float) (phase % (2 * Math.PI));
                    part.visible = SlamaonClient.settings.particles>0 &&
                        (!SlamaonClient.settings.animations || Math.sin(phase * 2.4) > -.6);
                }
                case CHARM -> { part.zRot = wave * .22f; part.yRot = wave * .27f; }
                case ORNAMENT -> {
                    part.y = wave * (.16f + .035f * (item.style() % 3));
                    part.z = (float) Math.cos(phase) * .22f;
                }
                case STILL -> { }
            }
        }
    }
}
