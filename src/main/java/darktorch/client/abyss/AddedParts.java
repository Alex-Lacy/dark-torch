package darktorch.client.abyss;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.function.Predicate;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;

/**
 * What the Abyss adds to vanilla's bodies. Each one is a second model with the same parts, all of them empty but for what's
 * new, so that vanilla moves it along with the body.
 */
final class AddedParts<S extends LivingEntityRenderState, M extends EntityModel<? super S>> extends RenderLayer<S, M> {
    private final M model;
    private final Identifier skin, glow;
    private final Predicate<S> lit, worn;

    /** The glow is drawn over the skin whenever it's lit. */
    AddedParts(RenderLayerParent<S, M> parent, M model, Identifier skin, Identifier glow, Predicate<S> lit) {
        this(parent, model, skin, glow, lit, s -> true);
    }

    /** The same, for something that isn't always there. */
    AddedParts(RenderLayerParent<S, M> parent, M model, Identifier skin, Identifier glow, Predicate<S> lit, Predicate<S> worn) {
        super(parent);
        this.worn = worn;
        this.model = model;
        this.skin = skin;
        this.glow = glow;
        this.lit = lit;
    }

    @Override
    public void submit(PoseStack pose, SubmitNodeCollector collector, int light, S state, float yRot, float xRot) {
        if (state.isInvisible || state.isBaby || !worn.test(state)) return;
        collector.order(1).submitModel(model, state, pose, RenderTypes.entityTranslucent(skin), light, LivingEntityRenderer.getOverlayCoords(state, 0), state.outlineColor);
        if (lit.test(state)) collector.order(2).submitModel(model, state, pose, RenderTypes.entityTranslucentEmissive(glow), light, OverlayTexture.NO_OVERLAY, state.outlineColor);
    }

    private static CubeListBuilder at(int u, int v) {
        return CubeListBuilder.create().texOffs(u, v);
    }

    private static void empty(PartDefinition root, String name, float x, float y, float z) {
        root.addOrReplaceChild(name, CubeListBuilder.create(), PartPose.offset(x, y, z));
    }

    private static MeshDefinition humanoid(float legs) {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        empty(root, "head", 0, 0, 0);
        empty(root.getChild("head"), "hat", 0, 0, 0);
        empty(root, "body", 0, 0, 0);
        empty(root, "right_arm", -5, 2, 0);
        empty(root, "left_arm", 5, 2, 0);
        empty(root, "right_leg", -legs, 12, 0);
        empty(root, "left_leg", legs, 12, 0);
        return mesh;
    }

    private static MeshDefinition spider() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        empty(root, "head", 0, 15, -3);
        empty(root, "body0", 0, 15, 0);
        empty(root, "body1", 0, 15, 9);
        String[] legs = {"front", "middle_front", "middle_hind", "hind"};
        for (int i = 0; i < 4; i++)
            for (int side : new int[] {-1, 1}) empty(root, (side < 0 ? "right_" : "left_") + legs[i] + "_leg", 4 * side, 15, i - 1);
        return mesh;
    }

    private static MeshDefinition creeper() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        empty(root, "head", 0, 6, 0);
        empty(root, "body", 0, 6, 0);
        for (int side : new int[] {-1, 1}) {
            empty(root, side < 0 ? "right_hind_leg" : "left_hind_leg", 2 * side, 18, 4);
            empty(root, side < 0 ? "right_front_leg" : "left_front_leg", 2 * side, 18, -4);
        }
        return mesh;
    }

    // ---- Chesed's storm mobs. Texture: tools/draw_storm_parts.py. ----

    /** Somebody's lightning rod, through its back. */
    static LayerDefinition rod() {
        MeshDefinition mesh = humanoid(1.9f);
        mesh.getRoot().getChild("body").addOrReplaceChild("rod", at(0, 0).addBox(-0.5f, -14, -0.5f, 1, 22, 1).texOffs(6, 0).addBox(-1.5f, -17, -1.5f, 3, 3, 3).texOffs(20, 0).addBox(-1.5f, -0.6f, -1.5f, 3, 1, 3),
                PartPose.offsetAndRotation(1.8f, 3, 2, -0.75f, 0, 0.3f));
        return LayerDefinition.create(mesh, 128, 128);
    }

    /** A cape and hat of reeds, for the rain. */
    static LayerDefinition reeds() {
        MeshDefinition mesh = humanoid(2);
        PartDefinition root = mesh.getRoot();
        root.getChild("body").addOrReplaceChild("cape", at(34, 20).addBox(-5.5f, 3, -3.5f, 11, 7, 7).texOffs(0, 20).addBox(-5, -0.5f, -3, 10, 6, 6), PartPose.ZERO);
        root.getChild("head").addOrReplaceChild("reed_hat", at(0, 36).addBox(-6.5f, -1, -6.5f, 13, 1, 13).texOffs(54, 36).addBox(-4.5f, -3, -4.5f, 9, 2, 9).texOffs(92, 36).addBox(-2, -5, -2, 4, 2, 4), PartPose.offsetAndRotation(0, -6.8f, 0, 0.09f, 0.3f, 0));
        return LayerDefinition.create(mesh, 128, 128);
    }

    /** Rime that grew into the wind, all on one side. */
    static LayerDefinition rime() {
        MeshDefinition mesh = humanoid(2);
        PartDefinition root = mesh.getRoot();
        root.getChild("head").addOrReplaceChild("rime", at(52, 52).addBox(4.3f, -8.3f, -4.5f, 1, 8, 9).texOffs(0, 52).addBox(5, -8, -3, 6, 1, 1).addBox(5, -6, 1.5f, 6, 1, 1)
                .texOffs(16, 52).addBox(5, -5, -2, 4, 1, 1).addBox(5, -7, 3, 4, 1, 1).addBox(5, -3, 0.5f, 4, 1, 1).texOffs(28, 52).addBox(5, -8.5f, -0.5f, 3, 2, 2), PartPose.ZERO);
        root.getChild("left_arm").addOrReplaceChild("arm_rime", at(40, 52).addBox(0.6f, -2.5f, -1.5f, 2, 5, 3).texOffs(0, 52).addBox(2, -2, -0.5f, 6, 1, 1).texOffs(16, 52).addBox(2, 0, 0.3f, 4, 1, 1).addBox(1, 4, -0.5f, 4, 1, 1), PartPose.ZERO);
        root.getChild("left_leg").addOrReplaceChild("leg_rime", at(16, 52).addBox(1, 2, -0.5f, 4, 1, 1).texOffs(28, 52).addBox(0.6f, 5, -1, 3, 2, 2), PartPose.ZERO);
        return LayerDefinition.create(mesh, 128, 128);
    }

    /** It carries a bubble of rain on its back, with something in it. */
    static LayerDefinition bubble() {
        MeshDefinition mesh = spider();
        mesh.getRoot().getChild("body1").addOrReplaceChild("bubble", at(0, 72).addBox(-4.5f, -8, -4.5f, 9, 8, 9).texOffs(38, 72).addBox(-2.5f, -4.5f, -1, 3, 3, 3), PartPose.offsetAndRotation(0, -3.8f, 1, 0.12f, 0, 0));
        return LayerDefinition.create(mesh, 128, 128);
    }

    /** Insulators off a pole, wired down round its neck. */
    static LayerDefinition insulators() {
        MeshDefinition mesh = creeper();
        PartDefinition root = mesh.getRoot();
        root.getChild("head").addOrReplaceChild("stack", at(0, 92).addBox(-3, -2, -3, 6, 2, 6).texOffs(26, 92).addBox(-2, -3, -2, 4, 1, 4).texOffs(44, 92).addBox(-2.5f, -5, -2.5f, 5, 2, 5).texOffs(66, 92).addBox(-0.5f, -8, -0.5f, 1, 3, 1), PartPose.offset(0, -8, 0));
        root.getChild("body").addOrReplaceChild("wire", at(72, 92).addBox(-4.5f, 1.5f, -2.5f, 9, 1, 5).addBox(-4.5f, 3.5f, -2.5f, 9, 1, 5).addBox(-4.5f, 5.5f, -2.5f, 9, 1, 5), PartPose.ZERO);
        return LayerDefinition.create(mesh, 128, 128);
    }
}
