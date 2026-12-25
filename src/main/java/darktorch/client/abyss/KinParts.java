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
}
