package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.EntityRenderState;

/**
 * The great scales over the hall of the Disputers. The root is the point the beam turns on, so it's the middle of the
 * model and not its feet. {@code chain} goes up from there, 8 blocks of it. {@code beam} is 15 blocks long, and
 * {@code left_chain} (the Elder's, +x) and {@code right_chain} (the Younger's) hang from its ends; turn them back by as
 * much as the beam is tilted and they hang straight. {@code left_pan} and {@code right_pan} are at the ends of those,
 * {@link #HANG} pixels down, on their own floors: each is 5 blocks across with a low rim.
 * Painted by tools/draw_disputers_hall.py, which has the same numbers.
 */
public class ScalesModel extends EntityModel<EntityRenderState> {
    /** How far the floor of a pan is below the beam, and how far from the middle, in pixels. */
    public static final float HANG = 88, REACH = 118;
    /** The eighth of a turn between one edge of a pan and the next. */
    private static final float EDGE = 0.785398F;

    public ScalesModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition chain = root.addOrReplaceChild("chain", CubeListBuilder.create()
                .texOffs(160, 130).addBox(-4, -16, -1.5F, 8, 4, 3), PartPose.ZERO);
        for (int i = 0; i < 14; i++)
            chain.addOrReplaceChild("link_" + i, CubeListBuilder.create().texOffs(160, 137).addBox(-3, -10, -1, 6, 10, 2), PartPose.offsetAndRotation(0, -14 - i * 8, 0, 0, i % 2 * 1.570796F, 0));

        PartDefinition beam = root.addOrReplaceChild("beam", CubeListBuilder.create()
                // The hub, a collar each side of it, and the shackle the chain holds it by.
                .texOffs(0, 130).addBox(-9, -9, -6, 18, 18, 12)
                .texOffs(90, 222).addBox(-13, -8, -6, 4, 16, 12)
                .texOffs(90, 222).mirror().addBox(9, -8, -6, 4, 16, 12).mirror(false)
                .texOffs(88, 130).addBox(-3, -14, -2.5F, 6, 5, 5)
                // The tongue, pointing down: it shows the tilt from anywhere under it.
                .texOffs(110, 130).addBox(-2, 9, -1.5F, 4, 20, 3)
                .texOffs(124, 130).addBox(-1, 29, -1, 2, 8, 2), PartPose.ZERO);
        for (int face = -1; face <= 1; face += 2)
            beam.addOrReplaceChild(face < 0 ? "front_sun" : "back_sun", CubeListBuilder.create()
                    .texOffs(132, 130).addBox(-6, -6, 5.8F, 12, 12, 1), PartPose.rotation(0, face < 0 ? 3.141593F : 0, EDGE));
        for (int side = -1; side <= 1; side += 2) {
            String name = side < 0 ? "right" : "left";
            // The left half is the right one turned about, so that both are drawn once.
            PartDefinition arm = beam.addOrReplaceChild(name + "_arm", CubeListBuilder.create()
                    .texOffs(0, 162).addBox(-54, -6, -5, 41, 12, 10)
                    .texOffs(0, 222).addBox(-57, -7, -5.5F, 3, 14, 11)
                    .texOffs(0, 184).addBox(-94, -4.5F, -4, 37, 9, 8)
                    .texOffs(28, 222).addBox(-97, -5.5F, -4.5F, 3, 11, 9)
                    .texOffs(0, 202).addBox(-120, -3, -3, 23, 6, 6)
                    // The hook at the end.
                    .texOffs(52, 222).addBox(-124, -6, -2.5F, 4, 10, 5)
                    .texOffs(70, 222).addBox(-122, -9, -2, 5, 3, 4), PartPose.rotation(0, side < 0 ? 0 : 3.141593F, 0));
            // Scrollwork over and under the thick of the arm.
            arm.addOrReplaceChild(name + "_scroll", CubeListBuilder.create()
                    .texOffs(124, 162).addBox(-46, -16, 0, 34, 10, 0)
                    .texOffs(124, 172).addBox(-46, 6, 0, 34, 10, 0), PartPose.ZERO);

            PartDefinition hung = beam.addOrReplaceChild(name + "_chain", CubeListBuilder.create()
                    .texOffs(192, 130).addBox(-3, 12, -3, 6, 6, 6), PartPose.offset(side * REACH, 3, 0));
            for (int i = 0; i < 2; i++)
                hung.addOrReplaceChild(name + "_link_" + i, CubeListBuilder.create().texOffs(160, 137).addBox(-3, -2, -1, 6, 10, 2), PartPose.offsetAndRotation(0, i * 6, 0, 0, i * 1.570796F, 0));
            // Four chains from the ball to the rim.
            for (int i = 0; i < 4; i++) {
                PartDefinition turned = hung.addOrReplaceChild(name + "_turn_" + i, CubeListBuilder.create(), PartPose.offsetAndRotation(0, 16, 0, 0, EDGE + i * 1.570796F, 0));
                turned.addOrReplaceChild(name + "_cord_" + i, CubeListBuilder.create()
                        .texOffs(216, 130).addBox(-1.5F, 0, 0, 3, 78, 0).texOffs(222, 127).addBox(0, 0, -1.5F, 0, 78, 3), PartPose.rotation(0.516F, 0, 0));
            }
            pan(hung.addOrReplaceChild(name + "_pan", CubeListBuilder.create(), PartPose.offset(0, HANG - 2, 0)), name, side > 0 ? 0 : 64);
        }
        return LayerDefinition.create(mesh, 256, 256);
    }

    /** An eight-sided dish: strips for its floor, and eight edges standing round them. */
    private static void pan(PartDefinition pan, String name, int v) {
        pan.addOrReplaceChild(name + "_floor", CubeListBuilder.create().texOffs(0, v).addBox(-39, 0, -16, 78, 2, 32)
                .texOffs(96, 200).addBox(-10, 2, -10, 20, 3, 20).texOffs(176, 200).addBox(-3, 5, -3, 6, 5, 6), PartPose.ZERO);
        for (int half = 0; half < 2; half++)
            pan.addOrReplaceChild(name + "_end_" + half, CubeListBuilder.create()
                    .texOffs(0, v + 34).addBox(-36, 0, 16, 72, 2, 8)
                    .texOffs(0, v + 44).addBox(-28, 0, 24, 56, 2, 8)
                    .texOffs(128, v + 44).addBox(-20, 0, 32, 40, 2, 7), PartPose.rotation(0, half * 3.141593F, 0));
        for (int i = 0; i < 8; i++)
            pan.addOrReplaceChild(name + "_rim_" + i, CubeListBuilder.create()
                    .texOffs(160, v + 34).addBox(-17, -5, 38, 34, 8, 2), PartPose.offsetAndRotation(0, i % 2 * 0.1F, 0, 0, i * EDGE, 0));
    }
}
