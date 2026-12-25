package darktorch.client.abyss;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** What each reskinned creature has that vanilla's hasn't, on empty copies of vanilla's bodies (see AddedParts). Written by tools/kin.py; change it there. */
final class KinParts {
    private KinParts() {}

    static LayerDefinition snuffer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create(), PartPose.offset(0, 6, 0));
        root.addOrReplaceChild("body", CubeListBuilder.create(), PartPose.offset(0, 6, 0));
        root.addOrReplaceChild("right_hind_leg", CubeListBuilder.create(), PartPose.offset(-2, 18, 4));
        root.addOrReplaceChild("left_hind_leg", CubeListBuilder.create(), PartPose.offset(2, 18, 4));
        root.addOrReplaceChild("right_front_leg", CubeListBuilder.create(), PartPose.offset(-2, 18, -4));
        root.addOrReplaceChild("left_front_leg", CubeListBuilder.create(), PartPose.offset(2, 18, -4));
        PartDefinition bell = head.addOrReplaceChild("bell", CubeListBuilder.create().texOffs(0, 0).addBox(-5, -4, -5, 10, 3, 10).texOffs(64, 0).addBox(-4, -6, -4, 8, 2, 8).texOffs(96, 0).addBox(-3, -8, -3, 6, 2, 6).texOffs(0, 13).addBox(-2, -10, -2, 4, 2, 4).texOffs(24, 13).addBox(-1, -11, -1, 2, 1, 2), PartPose.offsetAndRotation(0, -5.4f, 0, -0.06f, 0, 0));
        bell.addOrReplaceChild("handle", CubeListBuilder.create().texOffs(40, 0).addBox(-0.5f, -0.5f, 0.5f, 1, 1, 11).texOffs(16, 13).addBox(-1.5f, -1.5f, 11.5f, 3, 3, 1), PartPose.offsetAndRotation(0, -10, 0, 0.42f, 0, 0));
        return LayerDefinition.create(mesh, 128, 128);
    }

    static LayerDefinition pitchCreeper() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create(), PartPose.offset(0, 6, 0));
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create(), PartPose.offset(0, 6, 0));
        root.addOrReplaceChild("right_hind_leg", CubeListBuilder.create(), PartPose.offset(-2, 18, 4));
        root.addOrReplaceChild("left_hind_leg", CubeListBuilder.create(), PartPose.offset(2, 18, 4));
        root.addOrReplaceChild("right_front_leg", CubeListBuilder.create(), PartPose.offset(-2, 18, -4));
        root.addOrReplaceChild("left_front_leg", CubeListBuilder.create(), PartPose.offset(2, 18, -4));
        head.addOrReplaceChild("cap", CubeListBuilder.create().texOffs(0, 0).addBox(-4, -9, -4, 8, 2, 8, new CubeDeformation(0.55f)).texOffs(94, 0).addBox(-4.7f, -7, -4.8f, 2, 4, 1).texOffs(16, 10).addBox(-1.6f, -7, -4.8f, 1, 2, 1).texOffs(54, 0).addBox(0.6f, -7, -4.8f, 1, 5, 1).texOffs(110, 0).addBox(2.8f, -7, -4.8f, 2, 3, 1).texOffs(38, 0).addBox(-4.9f, -7, -2, 1, 5, 2).texOffs(116, 0).addBox(-4.9f, -7, 1.5f, 1, 3, 1).texOffs(58, 0).addBox(3.9f, -7, -1, 1, 4, 2).texOffs(44, 0).addBox(3.9f, -7, 2, 1, 6, 1).texOffs(64, 0).addBox(-3, -7, 3.8f, 2, 5, 1).texOffs(120, 0).addBox(1, -7, 3.8f, 3, 3, 1), PartPose.ZERO);
        head.addOrReplaceChild("wick", CubeListBuilder.create().texOffs(0, 10).addBox(-1, -2, -1, 2, 2, 2).texOffs(8, 10).addBox(-0.5f, -5, -0.5f, 1, 3, 1), PartPose.offsetAndRotation(0.6f, -9.4f, 0.5f, -0.1f, 0, 0.12f));
        body.addOrReplaceChild("yoke", CubeListBuilder.create().texOffs(70, 0).addBox(-4, 0, -2, 8, 2, 4, new CubeDeformation(0.5f)).texOffs(48, 0).addBox(-4.6f, 2, -2.9f, 2, 6, 1).texOffs(12, 10).addBox(-1, 2, -2.9f, 1, 3, 1).texOffs(100, 0).addBox(1.6f, 2, -2.9f, 2, 4, 1).texOffs(32, 0).addBox(-2, 2, 1.9f, 2, 7, 1).texOffs(106, 0).addBox(2, 2, 1.9f, 1, 4, 1), PartPose.ZERO);
        return LayerDefinition.create(mesh, 128, 128);
    }

    static LayerDefinition lampBearer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create(), PartPose.ZERO);
        head.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.ZERO);
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create(), PartPose.ZERO);
        root.addOrReplaceChild("right_arm", CubeListBuilder.create(), PartPose.offset(-5, 2, 0));
        root.addOrReplaceChild("left_arm", CubeListBuilder.create(), PartPose.offset(5, 2, 0));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create(), PartPose.offset(-1.9f, 12, 0));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create(), PartPose.offset(1.9f, 12, 0));
        head.addOrReplaceChild("hood", CubeListBuilder.create().texOffs(4, 0).addBox(-4, -8, -4, 8, 8, 8, new CubeDeformation(0.62f)).texOffs(80, 0).addBox(-2, -8, 4.4f, 4, 5, 2), PartPose.ZERO);
        PartDefinition pole = body.addOrReplaceChild("pole", CubeListBuilder.create().texOffs(0, 0).addBox(-0.5f, -25, -0.5f, 1, 32, 1).texOffs(92, 0).addBox(-1, -8, -1, 2, 3, 2), PartPose.offsetAndRotation(6.6f, 9, 2.4f, 0.5f, 0, 0.06f));
        PartDefinition hook = pole.addOrReplaceChild("hook", CubeListBuilder.create().texOffs(100, 0).addBox(-0.5f, -0.5f, -3.5f, 1, 1, 4).texOffs(12, 33).addBox(-0.5f, 0.5f, -3.5f, 1, 2, 1), PartPose.offsetAndRotation(0, -25, 0, -0.5f, 0, -0.06f));
        hook.addOrReplaceChild("lantern", CubeListBuilder.create().texOffs(110, 0).addBox(-1.5f, 0, -1.5f, 3, 1, 3).texOffs(36, 0).addBox(-2.5f, 1, -2.5f, 5, 6, 5).texOffs(0, 33).addBox(-1.5f, 7, -1.5f, 3, 1, 3), PartPose.offset(0, 2.4f, -3));
        body.addOrReplaceChild("shawl", CubeListBuilder.create().texOffs(56, 0).addBox(-4, 0, -2, 8, 5, 4, new CubeDeformation(0.6f)), PartPose.ZERO);
        return LayerDefinition.create(mesh, 128, 128);
    }

    static LayerDefinition torchEater() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create(), PartPose.ZERO);
        head.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.ZERO);
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create(), PartPose.ZERO);
        root.addOrReplaceChild("right_arm", CubeListBuilder.create(), PartPose.offset(-5, 2, 0));
        root.addOrReplaceChild("left_arm", CubeListBuilder.create(), PartPose.offset(5, 2, 0));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create(), PartPose.offset(-1.9f, 12, 0));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create(), PartPose.offset(1.9f, 12, 0));
        head.addOrReplaceChild("jaw", CubeListBuilder.create().texOffs(30, 0).addBox(-4, 0, -6, 8, 3, 7).texOffs(110, 0).addBox(-3.5f, -1.6f, -5.8f, 1, 2, 1).texOffs(114, 0).addBox(-1.4f, -1.2f, -5.8f, 1, 2, 1).texOffs(118, 0).addBox(0.8f, -1.6f, -5.8f, 1, 2, 1).texOffs(122, 0).addBox(2.6f, -1, -5.8f, 1, 2, 1), PartPose.offsetAndRotation(0, -1.6f, 1, 0.5f, 0, 0));
        PartDefinition belly = body.addOrReplaceChild("belly", CubeListBuilder.create().texOffs(0, 0).addBox(-4.5f, -4, -4.2f, 9, 8, 6).texOffs(60, 0).addBox(-3.5f, 3.6f, -3.4f, 7, 2, 5), PartPose.offset(0, 8, -1.4f));
        belly.addOrReplaceChild("stub_a", CubeListBuilder.create().texOffs(84, 0).addBox(-0.5f, -0.5f, -4, 1, 1, 4), PartPose.offsetAndRotation(-2.4f, -2, -4, 0.35f, 0.35f, 0));
        belly.addOrReplaceChild("stub_b", CubeListBuilder.create().texOffs(94, 0).addBox(-0.5f, -0.5f, -3, 1, 1, 3), PartPose.offsetAndRotation(2, 0.4f, -4, -0.15f, -0.4f, 0));
        belly.addOrReplaceChild("stub_c", CubeListBuilder.create().texOffs(102, 0).addBox(-0.5f, -0.5f, -3, 1, 1, 3), PartPose.offsetAndRotation(-0.4f, 2.4f, -4, 0.5f, 0.1f, 0));
        return LayerDefinition.create(mesh, 128, 128);
    }

    static LayerDefinition blindArcher() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create(), PartPose.ZERO);
        head.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.ZERO);
        root.addOrReplaceChild("body", CubeListBuilder.create(), PartPose.ZERO);
        root.addOrReplaceChild("right_arm", CubeListBuilder.create(), PartPose.offset(-5, 2, 0));
        root.addOrReplaceChild("left_arm", CubeListBuilder.create(), PartPose.offset(5, 2, 0));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create(), PartPose.offset(-2, 12, 0));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create(), PartPose.offset(2, 12, 0));
        head.addOrReplaceChild("band", CubeListBuilder.create().texOffs(28, 0).addBox(-4, -6, -4, 8, 3, 8, new CubeDeformation(0.35f)), PartPose.ZERO);
        head.addOrReplaceChild("tail_a", CubeListBuilder.create().texOffs(60, 0).addBox(-1, 0, 0, 2, 9, 1), PartPose.offsetAndRotation(-1.2f, -4.8f, 4.2f, 0.34f, 0, 0.16f));
        head.addOrReplaceChild("tail_b", CubeListBuilder.create().texOffs(86, 0).addBox(-1, 0, 0, 2, 6, 1), PartPose.offsetAndRotation(1.2f, -4.8f, 4.2f, 0.52f, 0, -0.2f));
        head.addOrReplaceChild("right_trumpet", CubeListBuilder.create().texOffs(108, 0).addBox(-2, -0.5f, -0.5f, 2, 1, 1).texOffs(92, 0).addBox(-4, -1, -1, 2, 2, 2).texOffs(66, 0).addBox(-5, -2, -2, 1, 4, 4).texOffs(0, 0).addBox(-6, -3, -3, 1, 6, 6), PartPose.offsetAndRotation(-4, -3.4f, 0.5f, 0, 0.32f, 0.34f));
        head.addOrReplaceChild("left_trumpet", CubeListBuilder.create().texOffs(114, 0).addBox(0, -0.5f, -0.5f, 2, 1, 1).texOffs(100, 0).addBox(2, -1, -1, 2, 2, 2).texOffs(76, 0).addBox(4, -2, -2, 1, 4, 4).texOffs(14, 0).addBox(5, -3, -3, 1, 6, 6), PartPose.offsetAndRotation(4, -3.4f, 0.5f, 0, -0.32f, -0.34f));
        return LayerDefinition.create(mesh, 128, 128);
    }

    static LayerDefinition pitchBow() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create(), PartPose.ZERO);
        head.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.ZERO);
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create(), PartPose.ZERO);
        PartDefinition rightArm = root.addOrReplaceChild("right_arm", CubeListBuilder.create(), PartPose.offset(-5, 2, 0));
        PartDefinition leftArm = root.addOrReplaceChild("left_arm", CubeListBuilder.create(), PartPose.offset(5, 2, 0));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create(), PartPose.offset(-2, 12, 0));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create(), PartPose.offset(2, 12, 0));
        PartDefinition basket = body.addOrReplaceChild("basket", CubeListBuilder.create().texOffs(0, 0).addBox(-3, -1, 0, 6, 9, 5).texOffs(74, 0).addBox(-2.5f, -1.6f, 0.5f, 5, 1, 4), PartPose.offsetAndRotation(0, 1, 2.2f, 0.06f, 0, 0));
        basket.addOrReplaceChild("arrow_a", CubeListBuilder.create().texOffs(22, 0).addBox(-0.5f, -9, -0.5f, 1, 9, 1).texOffs(92, 0).addBox(-1, -12, -1, 2, 3, 2), PartPose.offsetAndRotation(-1.6f, -1, 1.6f, 0.1f, 0, -0.16f));
        basket.addOrReplaceChild("arrow_b", CubeListBuilder.create().texOffs(30, 0).addBox(-0.5f, -7, -0.5f, 1, 7, 1).texOffs(100, 0).addBox(-1, -10, -1, 2, 3, 2), PartPose.offsetAndRotation(1.4f, -1, 1.5f, 0.05f, 0, 0.2f));
        basket.addOrReplaceChild("arrow_c", CubeListBuilder.create().texOffs(26, 0).addBox(-0.5f, -8, -0.5f, 1, 8, 1).texOffs(24, 14).addBox(-1, -10, -1, 2, 2, 2), PartPose.offsetAndRotation(0.2f, -1, 3.4f, -0.18f, 0, 0.03f));
        body.addOrReplaceChild("strap", CubeListBuilder.create().texOffs(50, 0).addBox(-4, 0, -2, 8, 2, 4, new CubeDeformation(0.35f)).texOffs(0, 14).addBox(-4, 7, -2, 8, 1, 4, new CubeDeformation(0.35f)), PartPose.ZERO);
        rightArm.addOrReplaceChild("right_glove", CubeListBuilder.create().texOffs(34, 0).addBox(-1, 4, -1, 2, 6, 2, new CubeDeformation(0.45f)), PartPose.ZERO);
        leftArm.addOrReplaceChild("left_glove", CubeListBuilder.create().texOffs(42, 0).addBox(-1, 4, -1, 2, 6, 2, new CubeDeformation(0.45f)), PartPose.ZERO);
        return LayerDefinition.create(mesh, 128, 128);
    }

    static LayerDefinition darkWalker() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create(), PartPose.offset(0, -13, 0));
        head.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.ZERO);
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create(), PartPose.offset(0, -14, 0));
        root.addOrReplaceChild("right_arm", CubeListBuilder.create(), PartPose.offset(-5, -12, 0));
        root.addOrReplaceChild("left_arm", CubeListBuilder.create(), PartPose.offset(5, -12, 0));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create(), PartPose.offset(-2, -5, 0));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create(), PartPose.offset(2, -5, 0));
        PartDefinition rightBough = head.addOrReplaceChild("right_bough", CubeListBuilder.create().texOffs(0, 0).addBox(-0.5f, -11, -0.5f, 1, 11, 1), PartPose.offsetAndRotation(-2.4f, -7.4f, 0.6f, -0.28f, 0, -0.5f));
        PartDefinition leftBough = head.addOrReplaceChild("left_bough", CubeListBuilder.create().texOffs(4, 0).addBox(-0.5f, -11, -0.5f, 1, 11, 1), PartPose.offsetAndRotation(2.4f, -7.4f, 0.6f, -0.28f, 0, 0.5f));
        PartDefinition rightFork = rightBough.addOrReplaceChild("right_fork", CubeListBuilder.create().texOffs(8, 0).addBox(-0.5f, -8, -0.5f, 1, 8, 1), PartPose.offsetAndRotation(0, -6, 0, 0.5f, 0, 0.85f));
        PartDefinition leftFork = leftBough.addOrReplaceChild("left_fork", CubeListBuilder.create().texOffs(12, 0).addBox(-0.5f, -8, -0.5f, 1, 8, 1), PartPose.offsetAndRotation(0, -6, 0, 0.5f, 0, -0.85f));
        rightBough.addOrReplaceChild("right_twig", CubeListBuilder.create().texOffs(24, 0).addBox(-0.5f, -6, -0.5f, 1, 6, 1), PartPose.offsetAndRotation(0, -10, 0, -0.7f, 0, -0.7f));
        leftBough.addOrReplaceChild("left_twig", CubeListBuilder.create().texOffs(28, 0).addBox(-0.5f, -6, -0.5f, 1, 6, 1), PartPose.offsetAndRotation(0, -10, 0, -0.7f, 0, 0.7f));
        rightFork.addOrReplaceChild("right_tip", CubeListBuilder.create().texOffs(32, 0).addBox(-0.5f, -5, -0.5f, 1, 5, 1), PartPose.offsetAndRotation(0, -5, 0, 0.2f, 0, -0.8f));
        leftFork.addOrReplaceChild("left_tip", CubeListBuilder.create().texOffs(36, 0).addBox(-0.5f, -5, -0.5f, 1, 5, 1), PartPose.offsetAndRotation(0, -5, 0, 0.2f, 0, 0.8f));
        head.addOrReplaceChild("crest", CubeListBuilder.create().texOffs(16, 0).addBox(-0.5f, -8, -0.5f, 1, 8, 1), PartPose.offsetAndRotation(0.8f, -7.6f, 2, -0.5f, 0, 0.1f));
        PartDefinition shoulder = body.addOrReplaceChild("shoulder", CubeListBuilder.create().texOffs(20, 0).addBox(-0.5f, -8, -0.5f, 1, 8, 1), PartPose.offsetAndRotation(3.4f, 0.5f, 1.4f, -0.75f, 0, 0.7f));
        shoulder.addOrReplaceChild("spur", CubeListBuilder.create().texOffs(40, 0).addBox(-0.5f, -5, -0.5f, 1, 5, 1), PartPose.offsetAndRotation(0, -5, 0, 0.3f, 0, -0.9f));
        body.addOrReplaceChild("broken", CubeListBuilder.create().texOffs(44, 0).addBox(-0.5f, -5, -0.5f, 1, 5, 1), PartPose.offsetAndRotation(-3.2f, 3, 1.4f, -1, 0, -0.5f));
        return LayerDefinition.create(mesh, 128, 128);
    }

    static LayerDefinition nightHag() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create(), PartPose.offsetAndRotation(0, 0, 0, -0.1f, 0, 0));
        PartDefinition tailBase = body.addOrReplaceChild("tail_base", CubeListBuilder.create(), PartPose.offset(0, -2, 1));
        tailBase.addOrReplaceChild("tail_tip", CubeListBuilder.create(), PartPose.offset(0, 0.5f, 6));
        PartDefinition leftWingBase = body.addOrReplaceChild("left_wing_base", CubeListBuilder.create(), PartPose.offsetAndRotation(2, -2, -8, 0, 0, 0.1f));
        leftWingBase.addOrReplaceChild("left_wing_tip", CubeListBuilder.create(), PartPose.offsetAndRotation(6, 0, 0, 0, 0, 0.1f));
        PartDefinition rightWingBase = body.addOrReplaceChild("right_wing_base", CubeListBuilder.create(), PartPose.offsetAndRotation(-3, -2, -8, 0, 0, -0.1f));
        rightWingBase.addOrReplaceChild("right_wing_tip", CubeListBuilder.create(), PartPose.offsetAndRotation(-6, 0, 0, 0, 0, -0.1f));
        PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create(), PartPose.offsetAndRotation(0, 1, -7, 0.2f, 0, 0));
        head.addOrReplaceChild("mask", CubeListBuilder.create().texOffs(42, 15).addBox(-3, -3.5f, -1, 6, 7, 1), PartPose.offsetAndRotation(-0.5f, -0.4f, -5, 0.12f, 0, 0));
        head.addOrReplaceChild("hair", CubeListBuilder.create().texOffs(72, 15).addBox(-4, -1, 0, 8, 1, 5), PartPose.offset(-0.5f, -2, -4));
        head.addOrReplaceChild("lock_0", CubeListBuilder.create().texOffs(22, 15).addBox(-0.5f, 0, 0, 1, 1, 9), PartPose.offsetAndRotation(-4.2f, -2.2f, 0.5f, -0.12f, -0.35f, 0));
        head.addOrReplaceChild("lock_1", CubeListBuilder.create().texOffs(30, 0).addBox(-0.5f, 0, 0, 1, 1, 13), PartPose.offsetAndRotation(-2.8f, -2.2f, 0.9f, -0.21f, -0.18f, 0));
        head.addOrReplaceChild("lock_2", CubeListBuilder.create().texOffs(84, 0).addBox(-0.5f, 0, 0, 1, 1, 11), PartPose.offsetAndRotation(-1.2f, -2.2f, 0.5f, -0.3f, -0.04f, 0));
        head.addOrReplaceChild("lock_3", CubeListBuilder.create().texOffs(0, 0).addBox(-0.5f, 0, 0, 1, 1, 14), PartPose.offsetAndRotation(0.4f, -2.2f, 0.9f, -0.12f, 0.05f, 0));
        head.addOrReplaceChild("lock_4", CubeListBuilder.create().texOffs(0, 15).addBox(-0.5f, 0, 0, 1, 1, 10), PartPose.offsetAndRotation(1.9f, -2.2f, 0.5f, -0.21f, 0.2f, 0));
        head.addOrReplaceChild("lock_5", CubeListBuilder.create().texOffs(58, 0).addBox(-0.5f, 0, 0, 1, 1, 12), PartPose.offsetAndRotation(3.2f, -2.2f, 0.9f, -0.3f, 0.38f, 0));
        PartDefinition rightReach = body.addOrReplaceChild("right_reach", CubeListBuilder.create().texOffs(56, 15).addBox(-0.5f, 0, -0.5f, 1, 7, 1), PartPose.offsetAndRotation(-3, 0.6f, -6, -0.7f, 0, 0.35f));
        rightReach.addOrReplaceChild("right_hand", CubeListBuilder.create().texOffs(98, 15).addBox(-1.5f, 0, -0.5f, 1, 5, 1).texOffs(64, 15).addBox(-0.2f, 0, -0.5f, 1, 6, 1).texOffs(106, 15).addBox(1.1f, 0, -0.5f, 1, 4, 1), PartPose.offsetAndRotation(0, 7, 0, -0.6f, 0, 0));
        PartDefinition leftReach = body.addOrReplaceChild("left_reach", CubeListBuilder.create().texOffs(60, 15).addBox(-0.5f, 0, -0.5f, 1, 7, 1), PartPose.offsetAndRotation(2, 0.6f, -6, -0.7f, 0, -0.35f));
        leftReach.addOrReplaceChild("left_hand", CubeListBuilder.create().texOffs(110, 15).addBox(-2.1f, 0, -0.5f, 1, 4, 1).texOffs(68, 15).addBox(-0.8f, 0, -0.5f, 1, 6, 1).texOffs(102, 15).addBox(0.5f, 0, -0.5f, 1, 5, 1), PartPose.offsetAndRotation(0, 7, 0, -0.6f, 0, 0));
        return LayerDefinition.create(mesh, 128, 128);
    }

    static LayerDefinition blackwaterBogged() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create(), PartPose.ZERO);
        head.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.ZERO);
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create(), PartPose.ZERO);
        PartDefinition rightArm = root.addOrReplaceChild("right_arm", CubeListBuilder.create(), PartPose.offset(-5, 2, 0));
        PartDefinition leftArm = root.addOrReplaceChild("left_arm", CubeListBuilder.create(), PartPose.offset(5, 2, 0));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create(), PartPose.offset(-2, 12, 0));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create(), PartPose.offset(2, 12, 0));
        head.addOrReplaceChild("crown", CubeListBuilder.create().texOffs(26, 0).addBox(-4, -8, -4, 8, 2, 8, new CubeDeformation(0.45f)), PartPose.ZERO);
        head.addOrReplaceChild("frond_0", CubeListBuilder.create().texOffs(46, 12).addBox(-1, 0, -0.5f, 2, 4, 1), PartPose.offsetAndRotation(-3.4f, -7, -4.4f, 0.04f, 0, 0.05f));
        head.addOrReplaceChild("frond_1", CubeListBuilder.create().texOffs(102, 0).addBox(-1, 0, -0.5f, 2, 6, 1), PartPose.offsetAndRotation(3.2f, -7, -4.5f, 0.02f, 0, -0.06f));
        head.addOrReplaceChild("frond_2", CubeListBuilder.create().texOffs(72, 0).addBox(-1, 0, -0.5f, 2, 8, 1), PartPose.offsetAndRotation(-4.6f, -7, -1, 0, 0, 0.12f));
        head.addOrReplaceChild("frond_3", CubeListBuilder.create().texOffs(90, 0).addBox(-1, 0, -0.5f, 2, 7, 1), PartPose.offsetAndRotation(4.6f, -7, 0.6f, 0, 0, -0.1f));
        head.addOrReplaceChild("frond_4", CubeListBuilder.create().texOffs(58, 0).addBox(-1, 0, -0.5f, 2, 9, 1), PartPose.offsetAndRotation(-2.4f, -7, 4.4f, 0.16f, 0, 0.04f));
        head.addOrReplaceChild("frond_5", CubeListBuilder.create().texOffs(0, 0).addBox(-1, 0, -0.5f, 2, 11, 1), PartPose.offsetAndRotation(0.4f, -7, 4.6f, 0.22f, 0, 0));
        head.addOrReplaceChild("frond_6", CubeListBuilder.create().texOffs(78, 0).addBox(-1, 0, -0.5f, 2, 8, 1), PartPose.offsetAndRotation(2.8f, -7, 4.4f, 0.14f, 0, -0.05f));
        head.addOrReplaceChild("cap_a", CubeListBuilder.create().texOffs(52, 12).addBox(-0.5f, -4, -0.5f, 1, 4, 1).texOffs(24, 12).addBox(-2, -5.6f, -2, 4, 2, 4), PartPose.offsetAndRotation(-1.8f, -8.4f, 1, -0.16f, 0, -0.2f));
        head.addOrReplaceChild("cap_b", CubeListBuilder.create().texOffs(80, 12).addBox(-0.5f, -2, -0.5f, 1, 2, 1).texOffs(56, 12).addBox(-1.5f, -3.4f, -1.5f, 3, 2, 3), PartPose.offsetAndRotation(2.2f, -8.2f, -0.8f, 0.1f, 0, 0.26f));
        body.addOrReplaceChild("cap_c", CubeListBuilder.create().texOffs(84, 12).addBox(-0.5f, -2, -0.5f, 1, 2, 1).texOffs(68, 12).addBox(-1.5f, -3.4f, -1.5f, 3, 2, 3), PartPose.offsetAndRotation(-2.6f, 2.4f, 1.6f, -0.9f, 0, -0.3f));
        body.addOrReplaceChild("mantle", CubeListBuilder.create().texOffs(0, 12).addBox(-4, 0, -2, 8, 3, 4, new CubeDeformation(0.5f)), PartPose.ZERO);
        body.addOrReplaceChild("strand_0", CubeListBuilder.create().texOffs(84, 0).addBox(-1, 0, -0.5f, 2, 8, 1), PartPose.offsetAndRotation(-2.8f, 2.6f, -2.4f, -0.05f, 0, 0.03f));
        body.addOrReplaceChild("strand_1", CubeListBuilder.create().texOffs(40, 12).addBox(-1, 0, -0.5f, 2, 5, 1), PartPose.offsetAndRotation(0.2f, 2.6f, -2.5f, -0.04f, 0, 0));
        body.addOrReplaceChild("strand_2", CubeListBuilder.create().texOffs(20, 0).addBox(-1, 0, -0.5f, 2, 10, 1), PartPose.offsetAndRotation(2.9f, 2.6f, -2.4f, -0.06f, 0, -0.04f));
        body.addOrReplaceChild("strand_3", CubeListBuilder.create().texOffs(6, 0).addBox(-1, 0, -0.5f, 2, 11, 1), PartPose.offsetAndRotation(-1.6f, 2.6f, 2.4f, 0.08f, 0, 0.04f));
        body.addOrReplaceChild("strand_4", CubeListBuilder.create().texOffs(96, 0).addBox(-1, 0, -0.5f, 2, 7, 1), PartPose.offsetAndRotation(2, 2.6f, 2.4f, 0.07f, 0, -0.03f));
        rightArm.addOrReplaceChild("right_frond", CubeListBuilder.create().texOffs(64, 0).addBox(-1, 0, -1.4f, 1, 7, 3), PartPose.offsetAndRotation(-0.6f, 4, 0, 0, 0, 0.06f));
        leftArm.addOrReplaceChild("left_frond", CubeListBuilder.create().texOffs(12, 0).addBox(-1, 0, -1.4f, 1, 9, 3), PartPose.offsetAndRotation(1.6f, 2, 0, 0, 0, -0.06f));
        return LayerDefinition.create(mesh, 128, 128);
    }

    static LayerDefinition frozen() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create(), PartPose.ZERO);
        head.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.ZERO);
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create(), PartPose.ZERO);
        PartDefinition rightArm = root.addOrReplaceChild("right_arm", CubeListBuilder.create(), PartPose.offset(-5, 2, 0));
        PartDefinition leftArm = root.addOrReplaceChild("left_arm", CubeListBuilder.create(), PartPose.offset(5, 2, 0));
        PartDefinition rightLeg = root.addOrReplaceChild("right_leg", CubeListBuilder.create(), PartPose.offset(-1.9f, 12, 0));
        PartDefinition leftLeg = root.addOrReplaceChild("left_leg", CubeListBuilder.create(), PartPose.offset(1.9f, 12, 0));
        PartDefinition block = head.addOrReplaceChild("block", CubeListBuilder.create().texOffs(0, 0).addBox(-5.5f, -9.5f, -5.5f, 11, 10, 11), PartPose.offsetAndRotation(0, 0, 0, 0, 0.1f, 0));
        block.addOrReplaceChild("shard_a", CubeListBuilder.create().texOffs(98, 21).addBox(-1.5f, -5, -1.5f, 3, 5, 3), PartPose.offsetAndRotation(-3, -9, 2, -0.3f, 0.3f, -0.35f));
        block.addOrReplaceChild("shard_b", CubeListBuilder.create().texOffs(110, 21).addBox(-1, -3, -1, 2, 4, 2), PartPose.offsetAndRotation(3.4f, -9, -1.6f, 0.25f, 0.5f, 0.3f));
        PartDefinition slab = body.addOrReplaceChild("slab", CubeListBuilder.create().texOffs(44, 0).addBox(-6, -0.6f, -4, 12, 10, 8), PartPose.offsetAndRotation(0, 0, 0, 0, -0.06f, 0));
        slab.addOrReplaceChild("shard_c", CubeListBuilder.create().texOffs(24, 21).addBox(-1.5f, -6, -1.5f, 3, 7, 3), PartPose.offsetAndRotation(-5, 1, 2, -0.7f, 0, -0.9f));
        slab.addOrReplaceChild("shard_d", CubeListBuilder.create().texOffs(36, 21).addBox(-1, -7, -1, 2, 8, 2), PartPose.offsetAndRotation(4.4f, 0, 2.6f, -0.9f, 0, 0.7f));
        slab.addOrReplaceChild("shard_e", CubeListBuilder.create().texOffs(64, 21).addBox(-1.5f, -5, -1.5f, 3, 6, 3), PartPose.offsetAndRotation(0.4f, 4, 4, -1.25f, 0, 0.1f));
        slab.addOrReplaceChild("icicle_0", CubeListBuilder.create().texOffs(0, 32).addBox(-0.5f, 0, -0.5f, 1, 4, 1), PartPose.offset(-5, 9.2f, -3.2f));
        slab.addOrReplaceChild("icicle_1", CubeListBuilder.create().texOffs(28, 32).addBox(-0.5f, 0, -0.5f, 1, 2, 1), PartPose.offset(-3, 9.2f, -3.4f));
        slab.addOrReplaceChild("icicle_2", CubeListBuilder.create().texOffs(118, 21).addBox(-0.5f, 0, -0.5f, 1, 5, 1), PartPose.offset(-0.6f, 9.2f, -3.4f));
        slab.addOrReplaceChild("icicle_3", CubeListBuilder.create().texOffs(16, 32).addBox(-0.5f, 0, -0.5f, 1, 3, 1), PartPose.offset(2.2f, 9.2f, -3.3f));
        slab.addOrReplaceChild("icicle_4", CubeListBuilder.create().texOffs(4, 32).addBox(-0.5f, 0, -0.5f, 1, 4, 1), PartPose.offset(4.8f, 9.2f, -3));
        slab.addOrReplaceChild("icicle_5", CubeListBuilder.create().texOffs(20, 32).addBox(-0.5f, 0, -0.5f, 1, 3, 1), PartPose.offset(-4.8f, 9.2f, 3));
        slab.addOrReplaceChild("icicle_6", CubeListBuilder.create().texOffs(122, 21).addBox(-0.5f, 0, -0.5f, 1, 5, 1), PartPose.offset(-1.6f, 9.2f, 3.2f));
        slab.addOrReplaceChild("icicle_7", CubeListBuilder.create().texOffs(32, 32).addBox(-0.5f, 0, -0.5f, 1, 2, 1), PartPose.offset(1.8f, 9.2f, 3.2f));
        slab.addOrReplaceChild("icicle_8", CubeListBuilder.create().texOffs(8, 32).addBox(-0.5f, 0, -0.5f, 1, 4, 1), PartPose.offset(4.4f, 9.2f, 3.2f));
        rightArm.addOrReplaceChild("right_cast", CubeListBuilder.create().texOffs(84, 0).addBox(-4, 4.4f, -3, 6, 6, 6), PartPose.ZERO);
        rightArm.addOrReplaceChild("right_drip_0", CubeListBuilder.create().texOffs(24, 32).addBox(-0.5f, 0, -0.5f, 1, 3, 1), PartPose.offset(-3, 10, -2));
        rightArm.addOrReplaceChild("right_drip_1", CubeListBuilder.create().texOffs(12, 32).addBox(-0.5f, 0, -0.5f, 1, 4, 1), PartPose.offset(0.6f, 10, 1));
        rightArm.addOrReplaceChild("right_drip_2", CubeListBuilder.create().texOffs(36, 32).addBox(-0.5f, 0, -0.5f, 1, 2, 1), PartPose.offset(-1.4f, 10, 2));
        leftArm.addOrReplaceChild("left_cast", CubeListBuilder.create().texOffs(44, 21).addBox(-1.6f, -2.6f, -2.6f, 5, 5, 5, new CubeDeformation(0.2f)), PartPose.ZERO);
        leftLeg.addOrReplaceChild("left_boot", CubeListBuilder.create().texOffs(0, 21).addBox(-3, 6.8f, -3.4f, 6, 5, 6, new CubeDeformation(0.1f)), PartPose.ZERO);
        rightLeg.addOrReplaceChild("right_boot", CubeListBuilder.create().texOffs(76, 21).addBox(-2.4f, 9, -2.8f, 5, 3, 6, new CubeDeformation(0.1f)), PartPose.ZERO);
        return LayerDefinition.create(mesh, 128, 128);
    }

    static LayerDefinition dewBee() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition bone = root.addOrReplaceChild("bone", CubeListBuilder.create(), PartPose.offset(0, 19, 0));
        PartDefinition body = bone.addOrReplaceChild("body", CubeListBuilder.create(), PartPose.ZERO);
        body.addOrReplaceChild("stinger", CubeListBuilder.create(), PartPose.ZERO);
        body.addOrReplaceChild("left_antenna", CubeListBuilder.create(), PartPose.offset(0, -2, -5));
        body.addOrReplaceChild("right_antenna", CubeListBuilder.create(), PartPose.offset(0, -2, -5));
        bone.addOrReplaceChild("right_wing", CubeListBuilder.create(), PartPose.offsetAndRotation(-1.5f, -4, -3, 0, -0.2618f, 0));
        bone.addOrReplaceChild("left_wing", CubeListBuilder.create(), PartPose.offsetAndRotation(1.5f, -4, -3, 0, 0.2618f, 0));
        bone.addOrReplaceChild("front_legs", CubeListBuilder.create(), PartPose.offset(1.5f, 3, -2));
        bone.addOrReplaceChild("middle_legs", CubeListBuilder.create(), PartPose.offset(1.5f, 3, 0));
        bone.addOrReplaceChild("back_legs", CubeListBuilder.create(), PartPose.offset(1.5f, 3, 2));
        body.addOrReplaceChild("ruff", CubeListBuilder.create().texOffs(0, 0).addBox(-3.5f, -4, -5, 7, 7, 3, new CubeDeformation(0.5f)), PartPose.ZERO);
        body.addOrReplaceChild("dew_a", CubeListBuilder.create().texOffs(54, 0).addBox(-1.5f, -2, -1.5f, 3, 2, 3), PartPose.offset(-1.2f, -4.2f, 0.4f));
        body.addOrReplaceChild("dew_b", CubeListBuilder.create().texOffs(74, 0).addBox(-1, -1, -1, 2, 1, 2), PartPose.offset(1.6f, -4.2f, 2.6f));
        body.addOrReplaceChild("dew_c", CubeListBuilder.create().texOffs(82, 0).addBox(-0.5f, -1, -0.5f, 1, 1, 1), PartPose.offset(1.4f, -4.2f, -1.4f));
        body.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(20, 0).addBox(-2.5f, -2.5f, 0, 5, 5, 2).texOffs(66, 0).addBox(-1.5f, -1.5f, 2, 3, 3, 1), PartPose.offset(0, -0.6f, 5));
        body.addOrReplaceChild("right_basket", CubeListBuilder.create().texOffs(34, 0).addBox(-1.4f, -1, -1.5f, 2, 3, 3), PartPose.offsetAndRotation(-3.6f, 1.6f, 2, 0, 0, 0.12f));
        body.addOrReplaceChild("left_basket", CubeListBuilder.create().texOffs(44, 0).addBox(-0.6f, -1, -1.5f, 2, 3, 3), PartPose.offsetAndRotation(3.6f, 1.6f, 2, 0, 0, -0.12f));
        return LayerDefinition.create(mesh, 128, 128);
    }

    static LayerDefinition cityCat() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create(), PartPose.offset(0, 15, -9));
        root.addOrReplaceChild("body", CubeListBuilder.create(), PartPose.offsetAndRotation(0, 12, -10, 1.5708f, 0, 0));
        root.addOrReplaceChild("tail1", CubeListBuilder.create(), PartPose.offsetAndRotation(0, 15, 8, 0.9f, 0, 0));
        root.addOrReplaceChild("tail2", CubeListBuilder.create(), PartPose.offset(0, 20, 14));
        root.addOrReplaceChild("left_hind_leg", CubeListBuilder.create(), PartPose.offset(1.1f, 18, 5));
        root.addOrReplaceChild("right_hind_leg", CubeListBuilder.create(), PartPose.offset(-1.1f, 18, 5));
        root.addOrReplaceChild("left_front_leg", CubeListBuilder.create(), PartPose.offset(1.2f, 14.1f, -5));
        root.addOrReplaceChild("right_front_leg", CubeListBuilder.create(), PartPose.offset(-1.2f, 14.1f, -5));
        PartDefinition rightEar = head.addOrReplaceChild("right_ear", CubeListBuilder.create().texOffs(16, 0).addBox(-1, -3, -0.5f, 2, 3, 1).texOffs(42, 0).addBox(-0.5f, -4, -0.5f, 1, 1, 1), PartPose.offsetAndRotation(-1.6f, -2, 0.6f, -0.12f, 0.18f, -0.16f));
        head.addOrReplaceChild("left_ear", CubeListBuilder.create().texOffs(22, 0).addBox(-1, -3, -0.5f, 2, 3, 1).texOffs(46, 0).addBox(-0.5f, -4, -0.5f, 1, 1, 1), PartPose.offsetAndRotation(1.6f, -2, 0.6f, -0.12f, -0.18f, 0.16f));
        rightEar.addOrReplaceChild("ring", CubeListBuilder.create().texOffs(28, 0).addBox(-0.5f, 0, -1, 1, 2, 2), PartPose.offset(-1.3f, -1.6f, 0));
        PartDefinition collar = head.addOrReplaceChild("collar", CubeListBuilder.create().texOffs(0, 0).addBox(-2.5f, 1.4f, 0.4f, 5, 2, 3, new CubeDeformation(0.35f)), PartPose.offsetAndRotation(0, 0, 0, 0.12f, 0, 0));
        collar.addOrReplaceChild("bell", CubeListBuilder.create().texOffs(34, 0).addBox(-1, 0, -1, 2, 2, 2), PartPose.offset(0, 3.4f, 0.4f));
        return LayerDefinition.create(mesh, 128, 128);
    }

    static LayerDefinition paperSkeleton() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create(), PartPose.ZERO);
        head.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.ZERO);
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create(), PartPose.ZERO);
        PartDefinition rightArm = root.addOrReplaceChild("right_arm", CubeListBuilder.create(), PartPose.offset(-5, 2, 0));
        PartDefinition leftArm = root.addOrReplaceChild("left_arm", CubeListBuilder.create(), PartPose.offset(5, 2, 0));
        PartDefinition rightLeg = root.addOrReplaceChild("right_leg", CubeListBuilder.create(), PartPose.offset(-2, 12, 0));
        PartDefinition leftLeg = root.addOrReplaceChild("left_leg", CubeListBuilder.create(), PartPose.offset(2, 12, 0));
        head.addOrReplaceChild("cap", CubeListBuilder.create().texOffs(64, 0).addBox(-3.5f, -1, -3.5f, 7, 1, 7).texOffs(0, 10).addBox(-2.6f, -2, -3, 6, 1, 6), PartPose.offsetAndRotation(0, -8, 0, 0, 0.12f, 0));
        head.addOrReplaceChild("peel_a", CubeListBuilder.create().texOffs(16, 0).addBox(-0.5f, 0, -2, 1, 5, 4), PartPose.offsetAndRotation(4.1f, -7, -1, 0, 0, -0.42f));
        head.addOrReplaceChild("peel_b", CubeListBuilder.create().texOffs(24, 10).addBox(-0.5f, 0, -2, 1, 4, 3), PartPose.offsetAndRotation(-4.1f, -4, 1.4f, 0, 0, 0.3f));
        head.addOrReplaceChild("peel_c", CubeListBuilder.create().texOffs(92, 0).addBox(-3, 0, -0.5f, 6, 7, 1), PartPose.offsetAndRotation(0.6f, -7, 4.1f, 0.36f, 0, 0));
        PartDefinition sheetA = body.addOrReplaceChild("sheet_a", CubeListBuilder.create().texOffs(26, 0).addBox(-3, 0, -0.5f, 6, 8, 1), PartPose.offsetAndRotation(-1.4f, 0.6f, -2.3f, -0.12f, 0, 0.1f));
        body.addOrReplaceChild("sheet_b", CubeListBuilder.create().texOffs(106, 0).addBox(-2, 0, -0.5f, 4, 7, 1), PartPose.offsetAndRotation(2, 3, -2.4f, -0.24f, 0, -0.14f));
        sheetA.addOrReplaceChild("seal", CubeListBuilder.create().texOffs(52, 10).addBox(-1, -1, -0.5f, 2, 2, 1), PartPose.offset(1.4f, 5.6f, -0.7f));
        body.addOrReplaceChild("sheet_c", CubeListBuilder.create().texOffs(0, 0).addBox(-3.5f, 0, -0.5f, 7, 9, 1), PartPose.offsetAndRotation(0, 0.4f, 2.3f, 0.14f, 0, -0.06f));
        body.addOrReplaceChild("sheet_d", CubeListBuilder.create().texOffs(32, 10).addBox(-2.5f, 0, -0.5f, 5, 6, 1), PartPose.offsetAndRotation(-1, 7, 2.6f, 0.3f, 0, 0.12f));
        rightArm.addOrReplaceChild("right_cuff", CubeListBuilder.create().texOffs(40, 0).addBox(-0.5f, 0, -1.5f, 1, 6, 3), PartPose.offsetAndRotation(-1.2f, 1, 0, 0, 0, 0.18f));
        leftArm.addOrReplaceChild("left_cuff", CubeListBuilder.create().texOffs(48, 0).addBox(-0.5f, 0, -1.5f, 1, 6, 3), PartPose.offsetAndRotation(1.2f, 1, 0, 0, 0, -0.18f));
        rightLeg.addOrReplaceChild("right_peel", CubeListBuilder.create().texOffs(56, 0).addBox(-0.5f, 0, -1.5f, 1, 6, 3), PartPose.offsetAndRotation(-1.3f, 2, 0, 0, 0, 0.16f));
        leftLeg.addOrReplaceChild("left_peel", CubeListBuilder.create().texOffs(44, 10).addBox(-1.5f, 0, -0.5f, 3, 5, 1), PartPose.offsetAndRotation(0, 4, -1.4f, -0.2f, 0, 0));
        return LayerDefinition.create(mesh, 128, 128);
    }

    static LayerDefinition reader() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create(), PartPose.ZERO);
        head.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.ZERO);
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create(), PartPose.ZERO);
        root.addOrReplaceChild("right_arm", CubeListBuilder.create(), PartPose.offset(-5, 2, 0));
        root.addOrReplaceChild("left_arm", CubeListBuilder.create(), PartPose.offset(5, 2, 0));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create(), PartPose.offset(-1.9f, 12, 0));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create(), PartPose.offset(1.9f, 12, 0));
        PartDefinition book = body.addOrReplaceChild("book", CubeListBuilder.create().texOffs(0, 0).addBox(-0.5f, -4.5f, -1, 1, 9, 1), PartPose.offsetAndRotation(0, 5.4f, -8.6f, 0.62f, 0, 0));
        book.addOrReplaceChild("right_board", CubeListBuilder.create().texOffs(4, 0).addBox(-7, -4.5f, -1.2f, 7, 9, 1).texOffs(36, 0).addBox(-6.5f, -4, -0.2f, 6, 8, 1), PartPose.offsetAndRotation(-0.4f, 0, 0, 0, 0.16f, 0));
        book.addOrReplaceChild("left_board", CubeListBuilder.create().texOffs(20, 0).addBox(0, -4.5f, -1.2f, 7, 9, 1).texOffs(50, 0).addBox(0.5f, -4, -0.2f, 6, 8, 1), PartPose.offsetAndRotation(0.4f, 0, 0, 0, -0.16f, 0));
        book.addOrReplaceChild("leaf", CubeListBuilder.create().texOffs(64, 0).addBox(0, -4, 0, 6, 8, 0), PartPose.offset(0, 0, 0.9f));
        book.addOrReplaceChild("mark", CubeListBuilder.create().texOffs(76, 0).addBox(-0.5f, 0, 0, 1, 5, 0), PartPose.offsetAndRotation(1.4f, 4.2f, -0.3f, -0.5f, 0, 0));
        return LayerDefinition.create(mesh, 128, 128);
    }
}
