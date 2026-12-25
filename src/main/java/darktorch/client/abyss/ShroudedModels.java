package darktorch.client.abyss;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** The bodies of Binah's shrouded dead. The parts have vanilla's names, so vanilla moves them. Textures: tools/draw_shrouded.py. */
final class ShroudedModels {
    private ShroudedModels() {}

    private static CubeListBuilder at(int u, int v) {
        return CubeListBuilder.create().texOffs(u, v);
    }

    private static CubeDeformation out(float by) {
        return new CubeDeformation(by);
    }

    /** Tied up in a winding sheet, with a knot on top of its head. */
    static LayerDefinition zombie() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition head = root.addOrReplaceChild("head", at(0, 0).addBox(-4, -8, -4, 8, 8, 8, out(0.3f)), PartPose.ZERO);
        head.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.ZERO);
        head.addOrReplaceChild("knot", at(32, 0).addBox(-2, -1, -2, 4, 1, 4).texOffs(56, 0).addBox(-2.5f, -4, -2.5f, 5, 3, 5).texOffs(80, 0).addBox(-2.5f, -3.5f, 2.6f, 5, 9, 0), PartPose.offsetAndRotation(0, -8.1f, 1, -0.45f, 0.5f, 0));
        PartDefinition body = root.addOrReplaceChild("body", at(0, 16).addBox(-4, 0, -2, 8, 12, 4, out(0.3f))
                .texOffs(0, 34).addBox(-4, 0, -2, 8, 1, 4, out(0.6f)).texOffs(0, 34).addBox(-4, 8, -2, 8, 1, 4, out(0.6f)), PartPose.ZERO);
        body.addOrReplaceChild("train", at(32, 34).addBox(-4, 0, 0, 8, 14, 0), PartPose.offsetAndRotation(0, 8.5f, 2.7f, 0.42f, 0, 0));
        PartDefinition right = root.addOrReplaceChild("right_arm", at(24, 16).addBox(-3, -2, -2, 4, 12, 4).texOffs(40, 16).addBox(-3, -2, -2, 4, 8, 4, out(0.35f)), PartPose.offset(-5, 2, 0));
        right.addOrReplaceChild("right_strip", at(56, 28).addBox(0, 0, 0, 0, 5, 6), PartPose.offset(-1.5f, 1.5f, 2));
        PartDefinition left = root.addOrReplaceChild("left_arm", at(24, 16).mirror().addBox(-1, -2, -2, 4, 12, 4).texOffs(40, 16).addBox(-1, -2, -2, 4, 8, 4, out(0.35f)), PartPose.offset(5, 2, 0));
        left.addOrReplaceChild("left_strip", at(56, 28).addBox(0, 0, 0, 0, 5, 6), PartPose.offset(2, 4, 2));
        root.addOrReplaceChild("right_leg", at(56, 16).addBox(-2, 0, -2, 4, 12, 4, out(0.1f)), PartPose.offset(-1.9f, 12, 0));
        root.addOrReplaceChild("left_leg", at(56, 16).mirror().addBox(-2, 0, -2, 4, 12, 4, out(0.12f)), PartPose.offset(1.9f, 12, 0));
        return LayerDefinition.create(mesh, 128, 128);
    }

    /** Buried at sea, sewn into sailcloth, with a round shot to take him down. */
    static LayerDefinition drowned() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition head = root.addOrReplaceChild("head", at(0, 0).addBox(-4, -8, -4, 8, 8, 8, out(0.3f)), PartPose.ZERO);
        head.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.ZERO);
        head.addOrReplaceChild("weed", at(56, 34).addBox(-1.5f, 0, 0, 3, 9, 0), PartPose.offsetAndRotation(4.5f, -8.4f, -1, 0, 1.57f, 0.05f));
        PartDefinition body = root.addOrReplaceChild("body", at(0, 16).addBox(-4, 0, -2, 8, 12, 4).texOffs(0, 48).addBox(-4, 0, -2, 8, 12, 4, out(0.4f)), PartPose.ZERO);
        body.addOrReplaceChild("weeds", at(32, 34).addBox(-2.5f, 0, 0, 5, 12, 0), PartPose.offsetAndRotation(2, 0.5f, 2.6f, 0.15f, 0, -0.1f));
        root.addOrReplaceChild("right_arm", at(24, 16).addBox(-3, -2, -2, 4, 12, 4).texOffs(40, 16).addBox(-3, -2, -2, 4, 8, 4, out(0.3f)), PartPose.offset(-5, 2, 0));
        root.addOrReplaceChild("left_arm", at(24, 16).mirror().addBox(-1, -2, -2, 4, 12, 4).texOffs(40, 16).addBox(-1, -2, -2, 4, 8, 4, out(0.3f)), PartPose.offset(5, 2, 0));
        PartDefinition right = root.addOrReplaceChild("right_leg", at(56, 16).addBox(-2, 0, -2, 4, 12, 4, out(0.1f)).texOffs(56, 0).addBox(-2, 9, -2, 4, 1, 4, out(0.35f)), PartPose.offset(-1.9f, 12, 0));
        right.addOrReplaceChild("shot", at(32, 0).addBox(-2.5f, -2.5f, -2.5f, 5, 5, 5), PartPose.offsetAndRotation(-3.6f, 9.4f, 1.5f, 0.2f, 0.3f, 0));
        root.addOrReplaceChild("left_leg", at(56, 16).mirror().addBox(-2, 0, -2, 4, 12, 4, out(0.12f)), PartPose.offset(1.9f, 12, 0));
        return LayerDefinition.create(mesh, 128, 128);
    }

    /** Black bones in a cowl and what's left of the sheet. */
    static LayerDefinition skeleton() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition head = root.addOrReplaceChild("head", at(0, 0).addBox(-4, -8, -4, 8, 8, 8), PartPose.ZERO);
        head.addOrReplaceChild("hat", at(32, 0).addBox(-4, -8, -4, 8, 9, 8, out(0.7f)), PartPose.ZERO);
        PartDefinition body = root.addOrReplaceChild("body", at(0, 16).addBox(-4, 0, -2, 8, 12, 4).texOffs(32, 17).addBox(-5, -0.4f, -3, 10, 5, 6).texOffs(64, 17).addBox(-4, 9.5f, -2.5f, 8, 8, 5, out(0.1f)), PartPose.ZERO);
        body.addOrReplaceChild("train", at(32, 34).addBox(-4, 0, 0, 8, 16, 0), PartPose.offsetAndRotation(0, 1, 3.1f, 0.13f, 0, 0));
        root.addOrReplaceChild("right_arm", at(24, 16).addBox(-1, -2, -1, 2, 12, 2).texOffs(56, 34).addBox(-1, 2, -1, 2, 5, 2, out(0.3f)), PartPose.offset(-5, 2, 0));
        root.addOrReplaceChild("left_arm", at(24, 16).mirror().addBox(-1, -2, -1, 2, 12, 2), PartPose.offset(5, 2, 0));
        root.addOrReplaceChild("right_leg", at(24, 16).addBox(-1, 0, -1, 2, 12, 2), PartPose.offset(-2, 12, 0));
        root.addOrReplaceChild("left_leg", at(24, 16).mirror().addBox(-1, 0, -1, 2, 12, 2).texOffs(56, 34).addBox(-1, 5, -1, 2, 5, 2, out(0.3f)), PartPose.offset(2, 12, 0));
        return LayerDefinition.create(mesh, 128, 128);
    }

    /** A sheet that goes about without anybody in it, though there's still a face. */
    static LayerDefinition shroud() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition body = mesh.getRoot().addOrReplaceChild("body", at(0, 12).addBox(-3, -2, -8, 5, 3, 9), PartPose.rotation(-0.1f, 0, 0));
        PartDefinition tail = body.addOrReplaceChild("tail_base", at(30, 0).addBox(-2, 0, 0, 3, 2, 6), PartPose.offset(0, -2, 1));
        PartDefinition tip = tail.addOrReplaceChild("tail_tip", at(30, 10).addBox(-1, 0, 0, 1, 1, 6), PartPose.offset(0, 0.5f, 6));
        tip.addOrReplaceChild("tail_rag", at(42, 28).addBox(-2.5f, 0, 0, 5, 14, 0), PartPose.offsetAndRotation(-0.5f, 0.5f, 1, 1.35f, 0, 0));
        for (int side : new int[] {1, -1}) {
            String s = side > 0 ? "left" : "right";
            boolean left = side > 0;
            PartDefinition base = body.addOrReplaceChild(s + "_wing_base", at(50, 0).mirror(!left).addBox(left ? 0 : -6, 0, 0, 6, 2, 9), PartPose.offsetAndRotation(left ? 2 : -3, -2, -8, 0, 0, 0.1f * side));
            base.addOrReplaceChild(s + "_base_rag", at(0, 28).mirror(!left).addBox(left ? 0 : -6, 0, 0, 6, 7, 0), PartPose.offsetAndRotation(0, 1, 9, 1.25f, 0, 0));
            PartDefinition end = base.addOrReplaceChild(s + "_wing_tip", at(50, 14).mirror(!left).addBox(left ? 0 : -13, 0, 0, 13, 1, 9), PartPose.offsetAndRotation(6 * side, 0, 0, 0, 0, 0.1f * side));
            end.addOrReplaceChild(s + "_tip_rag", at(14, 28).mirror(!left).addBox(left ? 0 : -13, 0, 0, 13, 8, 0), PartPose.offsetAndRotation(0, 0.5f, 9, 1.25f, 0, 0));
        }
        body.addOrReplaceChild("head", at(0, 0).addBox(-4, -3, -5, 7, 5, 5), PartPose.offsetAndRotation(0, 1, -7, 0.2f, 0, 0));
        return LayerDefinition.create(mesh, 128, 64);
    }
}
