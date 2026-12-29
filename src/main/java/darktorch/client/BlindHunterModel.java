package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

/** Seventy blocks of eel with no eyes, that listens for what falls in. */
public class BlindHunterModel extends EntityModel<LivingEntityRenderState> {
    public BlindHunterModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();

        PartDefinition root = mesh.getRoot();

        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create(),
                PartPose.offset(0.0F, 7.0F, 0.0F));

        // Each 40-unit section overlaps its neighbours. The fractional offsets
        // separate otherwise coplanar faces when the spine is straight.
        // The texture painter reads the material comments (hide: section x half x layer).
        PartDefinition middle = body.addOrReplaceChild("middle", CubeListBuilder.create()
                .texOffs(472, 357) /* hide4x0x0 */.addBox(-17.067F, -7.567F, -23.0F, 34.0F, 15.0F, 26.0F)
                .texOffs(380, 204) /* hide4x0x1 */.addBox(-14.067F, -12.567F, -24.0F, 28.0F, 25.0F, 28.0F)
                .texOffs(458, 84) /* hide4x0x2 */.addBox(-8.567F, -15.067F, -25.0F, 17.0F, 30.0F, 30.0F)
                .texOffs(832, 309) /* hide4x1x0 */.addBox(-17.032F, -8.032F, -3.0F, 34.0F, 16.0F, 26.0F)
                .texOffs(516, 146) /* hide4x1x1 */.addBox(-14.032F, -13.532F, -4.0F, 28.0F, 27.0F, 28.0F)
                .texOffs(914, 0) /* hide4x1x2 */.addBox(-8.532F, -16.032F, -5.0F, 17.0F, 32.0F, 30.0F)
                .texOffs(504, 570) /* sail4 */.addBox(-0.5F, -43.0F, -31.0F, 1.0F, 41.0F, 62.0F),
                PartPose.offset(0.0F, 0.0F, 0.0F));

        PartDefinition front_1 = middle.addOrReplaceChild("front_1", CubeListBuilder.create()
                .texOffs(116, 399) /* hide3x0x0 */.addBox(-15.933F, -6.933F, -43.0F, 32.0F, 14.0F, 26.0F)
                .texOffs(110, 258) /* hide3x0x1 */.addBox(-13.433F, -11.433F, -44.0F, 27.0F, 23.0F, 28.0F)
                .texOffs(824, 84) /* hide3x0x2 */.addBox(-7.933F, -13.933F, -45.0F, 16.0F, 28.0F, 30.0F)
                .texOffs(352, 357) /* hide3x1x0 */.addBox(-16.898F, -7.398F, -23.0F, 34.0F, 15.0F, 26.0F)
                .texOffs(268, 204) /* hide3x1x1 */.addBox(-13.898F, -12.398F, -24.0F, 28.0F, 25.0F, 28.0F)
                .texOffs(364, 84) /* hide3x1x2 */.addBox(-8.398F, -14.898F, -25.0F, 17.0F, 30.0F, 30.0F)
                .texOffs(378, 570) /* sail3 */.addBox(-0.56F, -44.0F, -51.0F, 1.0F, 42.0F, 62.0F),
                PartPose.offset(0.0F, 0.0F, -20.0F));

        PartDefinition front_2 = front_1.addOrReplaceChild("front_2", CubeListBuilder.create()
                .texOffs(0, 439) /* hide2x0x0 */.addBox(-15.067F, -6.567F, -43.0F, 30.0F, 13.0F, 26.0F)
                .texOffs(526, 258) /* hide2x0x1 */.addBox(-12.567F, -11.067F, -44.0F, 25.0F, 22.0F, 28.0F)
                .texOffs(262, 146) /* hide2x0x2 */.addBox(-7.567F, -13.067F, -45.0F, 15.0F, 26.0F, 30.0F)
                .texOffs(0, 399) /* hide2x1x0 */.addBox(-16.032F, -7.032F, -23.0F, 32.0F, 14.0F, 26.0F)
                .texOffs(0, 258) /* hide2x1x1 */.addBox(-13.532F, -11.532F, -24.0F, 27.0F, 23.0F, 28.0F)
                .texOffs(732, 84) /* hide2x1x2 */.addBox(-8.032F, -14.032F, -25.0F, 16.0F, 28.0F, 30.0F)
                .texOffs(252, 570) /* sail2 */.addBox(-0.5F, -42.0F, -51.0F, 1.0F, 40.0F, 62.0F),
                PartPose.offset(0.0F, 0.0F, -40.0F));

        PartDefinition front_3 = front_2.addOrReplaceChild("front_3", CubeListBuilder.create()
                .texOffs(524, 439) /* hide1x0x0 */.addBox(-14.933F, -5.933F, -43.0F, 30.0F, 12.0F, 26.0F)
                .texOffs(106, 309) /* hide1x0x1 */.addBox(-12.433F, -9.933F, -44.0F, 25.0F, 20.0F, 28.0F)
                .texOffs(178, 204) /* hide1x0x2 */.addBox(-7.433F, -11.933F, -45.0F, 15.0F, 24.0F, 30.0F)
                .texOffs(832, 399) /* hide1x1x0 */.addBox(-14.898F, -6.398F, -23.0F, 30.0F, 13.0F, 26.0F)
                .texOffs(420, 258) /* hide1x1x1 */.addBox(-12.398F, -10.898F, -24.0F, 25.0F, 22.0F, 28.0F)
                .texOffs(172, 146) /* hide1x1x2 */.addBox(-7.398F, -12.898F, -25.0F, 15.0F, 26.0F, 30.0F)
                .texOffs(126, 570) /* sail1 */.addBox(-0.56F, -38.0F, -51.0F, 1.0F, 36.0F, 62.0F),
                PartPose.offset(0.0F, 0.0F, -40.0F));

        PartDefinition front_4 = front_3.addOrReplaceChild("front_4", CubeListBuilder.create()
                .texOffs(304, 439) /* hide0x0x0 */.addBox(-14.067F, -6.067F, -43.0F, 28.0F, 12.0F, 26.0F)
                .texOffs(902, 258) /* hide0x0x1 */.addBox(-11.567F, -10.067F, -44.0F, 23.0F, 20.0F, 28.0F)
                .texOffs(0, 204) /* hide0x0x2 */.addBox(-7.067F, -12.067F, -45.0F, 14.0F, 24.0F, 30.0F)
                .texOffs(412, 439) /* hide0x1x0 */.addBox(-15.032F, -6.032F, -23.0F, 30.0F, 12.0F, 26.0F)
                .texOffs(0, 309) /* hide0x1x1 */.addBox(-12.532F, -10.032F, -24.0F, 25.0F, 20.0F, 28.0F)
                .texOffs(88, 204) /* hide0x1x2 */.addBox(-7.532F, -12.032F, -25.0F, 15.0F, 24.0F, 30.0F)
                .texOffs(0, 570) /* sail0 */.addBox(-0.5F, -34.0F, -51.0F, 1.0F, 32.0F, 62.0F),
                PartPose.offset(0.0F, 0.0F, -40.0F));

        PartDefinition head = front_4.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(816, 357) /* skull */.addBox(-15.0F, -13.0F, -21.0F, 30.0F, 15.0F, 25.0F)
                .texOffs(140, 478) /* crest */.addBox(-9.0F, -15.0F, -26.0F, 18.0F, 7.0F, 28.0F)
                .texOffs(332, 514) /* bridge */.addBox(-11.5F, -11.0F, -35.0F, 23.0F, 10.0F, 17.0F)
                .texOffs(898, 514) /* snout */.addBox(-9.0F, -8.0F, -41.0F, 18.0F, 7.0F, 10.0F)
                .texOffs(0, 547) /* lip */.addBox(-11.0F, -3.8F, -42.2F, 22.0F, 5.0F, 9.0F)
                .texOffs(576, 514) /* gum */.addBox(-13.0F, -1.7F, -37.0F, 26.0F, 3.0F, 18.0F)
                .texOffs(664, 514) /* throat */.addBox(-12.0F, 0.0F, -12.0F, 24.0F, 6.0F, 15.0F)
                .texOffs(776, 478) /* cheek */.addBox(-17.0F, -6.2F, -24.0F, 6.0F, 10.0F, 23.0F)
                .texOffs(488, 514) /* ridge */.addBox(-14.0F, -10.2F, -32.0F, 5.0F, 6.0F, 17.0F)
                .texOffs(834, 478) /* cheek */.addBox(11.0F, -6.2F, -24.0F, 6.0F, 10.0F, 23.0F)
                .texOffs(532, 514) /* ridge */.addBox(9.0F, -10.2F, -32.0F, 5.0F, 6.0F, 17.0F),
                PartPose.offset(0.0F, 0.0F, -40.0F));

        head.addOrReplaceChild("socket_left", CubeListBuilder.create()
                .texOffs(450, 514) /* seal */.addBox(-3.4F, -5.0F, -8.0F, 5.0F, 10.0F, 14.0F)
                .texOffs(788, 514) /* brow */.addBox(-3.0F, -7.15F, -9.0F, 7.0F, 4.0F, 16.0F)
                .texOffs(988, 514) /* fold */.addBox(-1.3F, 3.0F, -6.0F, 5.0F, 3.0F, 12.0F),
                PartPose.offset(16.0F, -5.0F, -14.0F));

        PartDefinition frill_left = head.addOrReplaceChild("frill_left", CubeListBuilder.create()
                .texOffs(776, 399) /* webleft */.addBox(0.0F, -19.0F, 0.0F, 27.0F, 38.0F, 1.0F)
                .texOffs(240, 547) /* filament */.addBox(0.0F, -1.0F, -0.55F, 28.0F, 2.0F, 2.0F),
                PartPose.offsetAndRotation(15.0F, -2.0F, 0.0F, 0.0F, -1.0821F, 0.0F));

        frill_left.addOrReplaceChild("ray_a_left", CubeListBuilder.create()
                .texOffs(424, 547) /* ray */.addBox(0.0F, -0.5F, -0.8F, 29.0F, 1.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.5236F));

        frill_left.addOrReplaceChild("ray_b_left", CubeListBuilder.create()
                .texOffs(486, 547) /* ray */.addBox(0.0F, -0.5F, -0.8F, 29.0F, 1.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.5236F));

        head.addOrReplaceChild("socket_right", CubeListBuilder.create()
                .texOffs(412, 514) /* seal */.addBox(-1.6F, -5.0F, -8.0F, 5.0F, 10.0F, 14.0F)
                .texOffs(742, 514) /* brow */.addBox(-4.0F, -7.15F, -9.0F, 7.0F, 4.0F, 16.0F)
                .texOffs(954, 514) /* fold */.addBox(-3.7F, 3.0F, -6.0F, 5.0F, 3.0F, 12.0F),
                PartPose.offset(-16.0F, -5.0F, -14.0F));

        PartDefinition frill_right = head.addOrReplaceChild("frill_right", CubeListBuilder.create()
                .texOffs(720, 399) /* webright */.addBox(-27.0F, -19.0F, 0.0F, 27.0F, 38.0F, 1.0F)
                .texOffs(180, 547) /* filament */.addBox(-28.0F, -1.0F, -0.55F, 28.0F, 2.0F, 2.0F),
                PartPose.offsetAndRotation(-15.0F, -2.0F, 0.0F, 0.0F, 1.0821F, 0.0F));

        frill_right.addOrReplaceChild("ray_a_right", CubeListBuilder.create()
                .texOffs(300, 547) /* ray */.addBox(-29.0F, -0.5F, -0.8F, 29.0F, 1.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.5236F));

        frill_right.addOrReplaceChild("ray_b_right", CubeListBuilder.create()
                .texOffs(362, 547) /* ray */.addBox(-29.0F, -0.5F, -0.8F, 29.0F, 1.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.5236F));

        PartDefinition jaw = head.addOrReplaceChild("jaw", CubeListBuilder.create()
                .texOffs(878, 439) /* chin */.addBox(-12.5F, 2.0F, -28.0F, 25.0F, 6.0F, 30.0F)
                .texOffs(834, 514) /* tip */.addBox(-10.0F, 1.2F, -37.0F, 20.0F, 6.0F, 12.0F)
                .texOffs(674, 478) /* tongue */.addBox(-11.0F, -0.1F, -35.0F, 22.0F, 4.0F, 29.0F)
                .texOffs(458, 478) /* keel */.addBox(-7.0F, 5.0F, -32.0F, 14.0F, 4.0F, 30.0F)
                .texOffs(546, 478) /* mandible */.addBox(-14.0F, 0.5F, -30.0F, 4.0F, 6.0F, 28.0F)
                .texOffs(610, 478) /* mandible */.addBox(10.0F, 0.5F, -30.0F, 4.0F, 6.0F, 28.0F),
                PartPose.offset(0.0F, 5.0F, -2.0F));

        jaw.addOrReplaceChild("fang_0", CubeListBuilder.create()
                .texOffs(140, 547) /* lower */.addBox(-1.0F, -3.0F, -1.0F, 2.0F, 4.0F, 2.0F),
                PartPose.offsetAndRotation(-11.0F, 0.0F, -29.0F, -0.13963F, 0.0F, 0.0F));

        jaw.addOrReplaceChild("fang_1", CubeListBuilder.create()
                .texOffs(108, 547) /* lower */.addBox(0.4F, -4.0F, -3.0F, 2.0F, 5.0F, 2.0F),
                PartPose.offsetAndRotation(-7.4F, 0.0F, -33.0F, -0.13963F, 0.0F, 0.0F));

        jaw.addOrReplaceChild("fang_2", CubeListBuilder.create()
                .texOffs(148, 547) /* lower */.addBox(0.8F, -3.0F, -3.0F, 2.0F, 4.0F, 2.0F),
                PartPose.offsetAndRotation(-3.8F, 0.0F, -33.0F, -0.13963F, 0.0F, 0.0F));

        jaw.addOrReplaceChild("fang_3", CubeListBuilder.create()
                .texOffs(124, 547) /* lower */.addBox(1.2F, -4.0F, -3.0F, 2.0F, 5.0F, 2.0F),
                PartPose.offsetAndRotation(-0.2F, 0.0F, -33.0F, -0.13963F, 0.0F, 0.0F));

        jaw.addOrReplaceChild("fang_4", CubeListBuilder.create()
                .texOffs(164, 547) /* lower */.addBox(1.6F, -3.0F, -3.0F, 2.0F, 4.0F, 2.0F),
                PartPose.offsetAndRotation(3.4F, 0.0F, -33.0F, -0.13963F, 0.0F, 0.0F));

        jaw.addOrReplaceChild("fang_5", CubeListBuilder.create()
                .texOffs(172, 547) /* lower */.addBox(3.0F, -3.0F, 2.0F, 2.0F, 4.0F, 2.0F),
                PartPose.offsetAndRotation(7.0F, 0.0F, -33.0F, -0.13963F, 0.0F, 0.0F));

        jaw.addOrReplaceChild("fang_6", CubeListBuilder.create()
                .texOffs(132, 547) /* lower */.addBox(0.4F, -4.0F, 4.0F, 2.0F, 5.0F, 2.0F),
                PartPose.offsetAndRotation(10.6F, 0.0F, -29.0F, -0.13963F, 0.0F, 0.0F));

        head.addOrReplaceChild("tooth_0", CubeListBuilder.create()
                .texOffs(92, 547) /* ivory */.addBox(-1.0F, -4.0F, -5.0F, 2.0F, 6.0F, 2.0F),
                PartPose.offsetAndRotation(-11.0F, 4.0F, -31.0F, 0.13963F, 0.0F, 0.0F));

        head.addOrReplaceChild("tooth_1", CubeListBuilder.create()
                .texOffs(62, 547) /* ivory */.addBox(-2.1F, -4.0F, -7.0F, 3.0F, 9.0F, 2.0F),
                PartPose.offsetAndRotation(-7.4F, 4.0F, -35.0F, 0.13963F, 0.0F, 0.0F));

        head.addOrReplaceChild("tooth_2", CubeListBuilder.create()
                .texOffs(116, 547) /* ivory */.addBox(-1.2F, -4.0F, -7.0F, 2.0F, 5.0F, 2.0F),
                PartPose.offsetAndRotation(-3.8F, 4.0F, -35.0F, 0.13963F, 0.0F, 0.0F));

        head.addOrReplaceChild("tooth_3", CubeListBuilder.create()
                .texOffs(82, 547) /* ivory */.addBox(-1.3F, -4.0F, -7.0F, 3.0F, 7.0F, 2.0F),
                PartPose.offsetAndRotation(-0.2F, 4.0F, -35.0F, 0.13963F, 0.0F, 0.0F));

        head.addOrReplaceChild("tooth_4", CubeListBuilder.create()
                .texOffs(156, 547) /* ivory */.addBox(-0.4F, -4.0F, -7.0F, 2.0F, 4.0F, 2.0F),
                PartPose.offsetAndRotation(3.4F, 4.0F, -35.0F, 0.13963F, 0.0F, 0.0F));

        head.addOrReplaceChild("tooth_5", CubeListBuilder.create()
                .texOffs(72, 547) /* ivory */.addBox(-0.5F, -4.0F, -7.0F, 3.0F, 8.0F, 2.0F),
                PartPose.offsetAndRotation(7.0F, 4.0F, -35.0F, 0.13963F, 0.0F, 0.0F));

        head.addOrReplaceChild("tooth_6", CubeListBuilder.create()
                .texOffs(100, 547) /* ivory */.addBox(-0.6F, -4.0F, -5.0F, 2.0F, 6.0F, 2.0F),
                PartPose.offsetAndRotation(10.6F, 4.0F, -31.0F, 0.13963F, 0.0F, 0.0F));

        PartDefinition back_1 = middle.addOrReplaceChild("back_1", CubeListBuilder.create()
                .texOffs(0, 357) /* hide5x0x0 */.addBox(-16.933F, -7.933F, -3.0F, 34.0F, 16.0F, 26.0F)
                .texOffs(628, 146) /* hide5x0x1 */.addBox(-13.933F, -13.433F, -4.0F, 28.0F, 27.0F, 28.0F)
                .texOffs(0, 84) /* hide5x0x2 */.addBox(-8.433F, -15.933F, -5.0F, 17.0F, 32.0F, 30.0F)
                .texOffs(120, 357) /* hide5x1x0 */.addBox(-15.898F, -7.898F, 17.0F, 32.0F, 16.0F, 26.0F)
                .texOffs(740, 146) /* hide5x1x1 */.addBox(-13.398F, -13.398F, 16.0F, 27.0F, 27.0F, 28.0F)
                .texOffs(94, 84) /* hide5x1x2 */.addBox(-7.898F, -15.898F, 15.0F, 16.0F, 32.0F, 30.0F)
                .texOffs(630, 570) /* sail5 */.addBox(-0.56F, -40.0F, -11.0F, 1.0F, 38.0F, 62.0F),
                PartPose.offset(0.0F, 0.0F, 20.0F));

        PartDefinition back_2 = back_1.addOrReplaceChild("back_2", CubeListBuilder.create()
                .texOffs(236, 357) /* hide6x0x0 */.addBox(-16.067F, -8.067F, -3.0F, 32.0F, 16.0F, 26.0F)
                .texOffs(850, 146) /* hide6x0x1 */.addBox(-13.567F, -13.567F, -4.0F, 27.0F, 27.0F, 28.0F)
                .texOffs(186, 84) /* hide6x0x2 */.addBox(-8.067F, -16.067F, -5.0F, 16.0F, 32.0F, 30.0F)
                .texOffs(592, 357) /* hide6x1x0 */.addBox(-15.032F, -7.532F, 17.0F, 30.0F, 15.0F, 26.0F)
                .texOffs(492, 204) /* hide6x1x1 */.addBox(-12.532F, -12.532F, 16.0F, 25.0F, 25.0F, 28.0F)
                .texOffs(552, 84) /* hide6x1x2 */.addBox(-7.532F, -15.032F, 15.0F, 15.0F, 30.0F, 30.0F)
                .texOffs(756, 570) /* sail6 */.addBox(-0.5F, -37.0F, -11.0F, 1.0F, 35.0F, 62.0F),
                PartPose.offset(0.0F, 0.0F, 40.0F));

        PartDefinition back_3 = back_2.addOrReplaceChild("back_3", CubeListBuilder.create()
                .texOffs(704, 357) /* hide7x0x0 */.addBox(-14.933F, -7.433F, -3.0F, 30.0F, 15.0F, 26.0F)
                .texOffs(598, 204) /* hide7x0x1 */.addBox(-12.433F, -12.433F, -4.0F, 25.0F, 25.0F, 28.0F)
                .texOffs(642, 84) /* hide7x0x2 */.addBox(-7.433F, -14.933F, -5.0F, 15.0F, 30.0F, 30.0F)
                .texOffs(232, 399) /* hide7x1x0 */.addBox(-12.898F, -6.898F, 17.0F, 26.0F, 14.0F, 26.0F)
                .texOffs(220, 258) /* hide7x1x1 */.addBox(-10.898F, -11.398F, 16.0F, 22.0F, 23.0F, 28.0F)
                .texOffs(916, 84) /* hide7x1x2 */.addBox(-6.398F, -13.898F, 15.0F, 13.0F, 28.0F, 30.0F)
                .texOffs(882, 570) /* sail7 */.addBox(-0.56F, -33.0F, -11.0F, 1.0F, 31.0F, 62.0F),
                PartPose.offset(0.0F, 0.0F, 40.0F));

        PartDefinition back_4 = back_3.addOrReplaceChild("back_4", CubeListBuilder.create()
                .texOffs(336, 399) /* hide8x0x0 */.addBox(-13.067F, -7.067F, -3.0F, 26.0F, 14.0F, 26.0F)
                .texOffs(320, 258) /* hide8x0x1 */.addBox(-11.067F, -11.567F, -4.0F, 22.0F, 23.0F, 28.0F)
                .texOffs(0, 146) /* hide8x0x2 */.addBox(-6.567F, -14.067F, -5.0F, 13.0F, 28.0F, 30.0F)
                .texOffs(112, 439) /* hide8x1x0 */.addBox(-11.032F, -6.532F, 17.0F, 22.0F, 13.0F, 26.0F)
                .texOffs(632, 258) /* hide8x1x1 */.addBox(-9.032F, -11.032F, 16.0F, 18.0F, 22.0F, 28.0F)
                .texOffs(352, 146) /* hide8x1x2 */.addBox(-5.532F, -13.032F, 15.0F, 11.0F, 26.0F, 30.0F)
                .texOffs(0, 676) /* sail8 */.addBox(-0.5F, -29.0F, -11.0F, 1.0F, 27.0F, 62.0F),
                PartPose.offset(0.0F, 0.0F, 40.0F));

        PartDefinition back_5 = back_4.addOrReplaceChild("back_5", CubeListBuilder.create()
                .texOffs(208, 439) /* hide9x0x0 */.addBox(-10.933F, -6.433F, -3.0F, 22.0F, 13.0F, 26.0F)
                .texOffs(724, 258) /* hide9x0x1 */.addBox(-8.933F, -10.933F, -4.0F, 18.0F, 22.0F, 28.0F)
                .texOffs(434, 146) /* hide9x0x2 */.addBox(-5.433F, -12.933F, -5.0F, 11.0F, 26.0F, 30.0F)
                .texOffs(702, 439) /* hide9x1x0 */.addBox(-8.898F, -5.398F, 17.0F, 18.0F, 11.0F, 26.0F)
                .texOffs(360, 309) /* hide9x1x1 */.addBox(-7.398F, -8.898F, 16.0F, 15.0F, 18.0F, 28.0F)
                .texOffs(790, 204) /* hide9x1x2 */.addBox(-4.398F, -10.898F, 15.0F, 9.0F, 22.0F, 30.0F)
                .texOffs(126, 676) /* sail9 */.addBox(-0.56F, -25.0F, -11.0F, 1.0F, 23.0F, 62.0F),
                PartPose.offset(0.0F, 0.0F, 40.0F));

        PartDefinition back_6 = back_5.addOrReplaceChild("back_6", CubeListBuilder.create()
                .texOffs(790, 439) /* hide10x0x0 */.addBox(-9.067F, -5.567F, -3.0F, 18.0F, 11.0F, 26.0F)
                .texOffs(446, 309) /* hide10x0x1 */.addBox(-7.567F, -9.067F, -4.0F, 15.0F, 18.0F, 28.0F)
                .texOffs(868, 204) /* hide10x0x2 */.addBox(-4.567F, -11.067F, -5.0F, 9.0F, 22.0F, 30.0F)
                .texOffs(232, 478) /* hide10x1x0 */.addBox(-7.032F, -4.532F, 17.0F, 14.0F, 9.0F, 26.0F)
                .texOffs(672, 309) /* hide10x1x1 */.addBox(-6.032F, -7.532F, 16.0F, 12.0F, 15.0F, 28.0F)
                .texOffs(212, 309) /* hide10x1x2 */.addBox(-3.532F, -9.032F, 15.0F, 7.0F, 18.0F, 30.0F)
                .texOffs(252, 676) /* sail10 */.addBox(-0.5F, -21.0F, -11.0F, 1.0F, 19.0F, 62.0F),
                PartPose.offset(0.0F, 0.0F, 40.0F));

        PartDefinition back_7 = back_6.addOrReplaceChild("back_7", CubeListBuilder.create()
                .texOffs(312, 478) /* hide11x0x0 */.addBox(-6.933F, -4.433F, -3.0F, 14.0F, 9.0F, 26.0F)
                .texOffs(752, 309) /* hide11x0x1 */.addBox(-5.933F, -7.433F, -4.0F, 12.0F, 15.0F, 28.0F)
                .texOffs(286, 309) /* hide11x0x2 */.addBox(-3.433F, -8.933F, -5.0F, 7.0F, 18.0F, 30.0F)
                .texOffs(892, 478) /* hide11x1x0 */.addBox(-4.898F, -3.398F, 17.0F, 10.0F, 7.0F, 26.0F)
                .texOffs(440, 399) /* hide11x1x1 */.addBox(-3.898F, -5.898F, 16.0F, 8.0F, 12.0F, 28.0F)
                .texOffs(532, 309) /* hide11x1x2 */.addBox(-2.398F, -6.898F, 15.0F, 5.0F, 14.0F, 30.0F)
                .texOffs(378, 676) /* sail11 */.addBox(-0.56F, -17.0F, -11.0F, 1.0F, 15.0F, 62.0F),
                PartPose.offset(0.0F, 0.0F, 40.0F));

        PartDefinition back_8 = back_7.addOrReplaceChild("back_8", CubeListBuilder.create()
                .texOffs(0, 514) /* hide12x0x0 */.addBox(-5.067F, -3.567F, -3.0F, 10.0F, 7.0F, 26.0F)
                .texOffs(512, 399) /* hide12x0x1 */.addBox(-4.067F, -6.067F, -4.0F, 8.0F, 12.0F, 28.0F)
                .texOffs(602, 309) /* hide12x0x2 */.addBox(-2.567F, -7.067F, -5.0F, 5.0F, 14.0F, 30.0F)
                .texOffs(132, 514) /* hide12x1x0 */.addBox(-4.032F, -2.532F, 17.0F, 8.0F, 5.0F, 26.0F)
                .texOffs(0, 478) /* hide12x1x1 */.addBox(-3.532F, -4.032F, 16.0F, 7.0F, 8.0F, 28.0F)
                .texOffs(584, 399) /* hide12x1x2 */.addBox(-2.032F, -5.032F, 15.0F, 4.0F, 10.0F, 30.0F)
                .texOffs(504, 676) /* sail12 */.addBox(-0.5F, -13.0F, -11.0F, 1.0F, 11.0F, 62.0F),
                PartPose.offset(0.0F, 0.0F, 40.0F));

        PartDefinition back_9 = back_8.addOrReplaceChild("back_9", CubeListBuilder.create()
                .texOffs(200, 514) /* hide13x0x0 */.addBox(-3.933F, -2.433F, -3.0F, 8.0F, 5.0F, 26.0F)
                .texOffs(70, 478) /* hide13x0x1 */.addBox(-3.433F, -3.933F, -4.0F, 7.0F, 8.0F, 28.0F)
                .texOffs(652, 399) /* hide13x0x2 */.addBox(-1.933F, -4.933F, -5.0F, 4.0F, 10.0F, 30.0F)
                .texOffs(268, 514) /* hide13x1x0 */.addBox(-2.898F, -1.898F, 17.0F, 6.0F, 4.0F, 26.0F)
                .texOffs(392, 478) /* hide13x1x1 */.addBox(-2.398F, -3.398F, 16.0F, 5.0F, 7.0F, 28.0F)
                .texOffs(636, 439) /* hide13x1x2 */.addBox(-1.398F, -3.898F, 15.0F, 3.0F, 8.0F, 30.0F)
                .texOffs(630, 676) /* sail13 */.addBox(-0.56F, -10.0F, -11.0F, 1.0F, 8.0F, 62.0F),
                PartPose.offset(0.0F, 0.0F, 40.0F));

        back_9.addOrReplaceChild("fan", CubeListBuilder.create()
                .texOffs(430, 0) /* fluke */.addBox(-0.5F, -26.0F, 0.0F, 1.0F, 52.0F, 26.0F)
                .texOffs(72, 514) /* spine */.addBox(-1.0F, -2.0F, -4.0F, 2.0F, 4.0F, 28.0F),
                PartPose.offset(0.0F, 0.0F, 40.0F));

        return LayerDefinition.create(mesh, 1024, 1024);
    }
}
