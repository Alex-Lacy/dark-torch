// Written by tools/sculpt.py from tools/creatures/garden_fledge_chick.py. Change that, not this.
package darktorch.client;

import java.util.List;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

/** A chick of the loft, with every mark a chick may have. Whoever draws it hides those it has not. */
public class FledgeChickModel extends EntityModel<LivingEntityRenderState> {
    /** Every tail it may have, on the part "tail". Show one. */
    public static final List<String> TAILS = List.of(
            "tail_stub", "tail_crescent", "tail_fish", "tail_wheat", "tail_bob", "tail_fan",
            "tail_plumes", "tail_streamer", "tail_feather", "tail_keter_plume", "tail_chokmah_star", "tail_binah_veil",
            "tail_daat_fork", "tail_chesed_lotus", "tail_gevurah_blade", "tail_tiferet_twin", "tail_netzach_stem", "tail_hod_zigzag",
            "tail_yesod_horns", "tail_malkuth_links", "tail_paradise_sprig");

    public FledgeChickModel(ModelPart root) {
        super(root);
        ModelPart tail = root.getChild("bird").getChild("body").getChild("tail");
        for (String t : TAILS) tail.getChild(t).visible = t.equals("tail_stub");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition bird = root.addOrReplaceChild("bird",
                CubeListBuilder.create(),
                PartPose.offset(0F, 24F, 0F));
        bird.addOrReplaceChild("foot_left",
                CubeListBuilder.create()
                        .texOffs(0, 97).addBox(-1.5F, 0F, -3.4F, 3F, 1F, 4F),
                PartPose.offset(2.2F, -1F, -1.85F));
        bird.addOrReplaceChild("foot_right",
                CubeListBuilder.create()
                        .texOffs(14, 97).addBox(-1.5F, 0F, -3.4F, 3F, 1F, 4F),
                PartPose.offset(-2.2F, -1F, -1.85F));
        PartDefinition body = bird.addOrReplaceChild("body",
                CubeListBuilder.create(),
                PartPose.offset(0F, -4.5F, 0F));
        body.addOrReplaceChild("torso",
                CubeListBuilder.create()
                        .texOffs(84, 15).addBox(-5.5F, -6F, -4F, 11F, 5F, 8F)
                        .texOffs(0, 0).addBox(-3.5F, -7F, -4F, 7F, 7F, 8F)
                        .texOffs(30, 0).addBox(-4.5F, -6F, -5F, 9F, 5F, 10F)
                        .texOffs(0, 91).addBox(-3.5F, -5F, -5.6F, 7F, 3F, 3F),
                PartPose.offset(0F, 3.5F, 0F));
        PartDefinition head = body.addOrReplaceChild("head",
                CubeListBuilder.create(),
                PartPose.offset(0F, -1.5F, -1.45F));
        PartDefinition skull = head.addOrReplaceChild("skull",
                CubeListBuilder.create()
                        .texOffs(26, 29).addBox(-4.5F, -6F, -3F, 9F, 6F, 6F, new CubeDeformation(0.06F))
                        .texOffs(0, 29).addBox(-3.5F, -7F, -3F, 7F, 7F, 6F, new CubeDeformation(0.06F))
                        .texOffs(68, 0).addBox(-3.5F, -6F, -4F, 7F, 6F, 8F, new CubeDeformation(0.02F))
                        .texOffs(78, 42).addBox(-5F, -2.1F, -3.35F, 10F, 3F, 6F)
                        .texOffs(84, 107).addBox(-1.5F, -2.85F, -6F, 3F, 2F, 2F),
                PartPose.offset(0F, 0F, 0F));
        skull.addOrReplaceChild("eye_left",
                CubeListBuilder.create()
                        .texOffs(28, 97).addBox(-1F, -1.5F, -1F, 2F, 3F, 2F)
                        .texOffs(36, 97).addBox(-1.34F, -1.38F, -0.6F, 2F, 3F, 2F, new CubeDeformation(0.33F)),
                PartPose.offset(3.1F, -2.7F, -3.36F));
        skull.addOrReplaceChild("eyelid_left",
                CubeListBuilder.create()
                        .texOffs(44, 97).addBox(-1F, -1.5F, -1F, 2F, 3F, 2F, new CubeDeformation(0.12F)),
                PartPose.offset(2F, -2.7F, -2.21F));
        skull.addOrReplaceChild("eye_right",
                CubeListBuilder.create()
                        .texOffs(52, 97).addBox(-1F, -1.5F, -1F, 2F, 3F, 2F)
                        .texOffs(60, 97).addBox(-0.66F, -1.38F, -0.6F, 2F, 3F, 2F, new CubeDeformation(0.33F)),
                PartPose.offset(-3.1F, -2.7F, -3.36F));
        skull.addOrReplaceChild("eyelid_right",
                CubeListBuilder.create()
                        .texOffs(68, 97).addBox(-1F, -1.5F, -1F, 2F, 3F, 2F, new CubeDeformation(0.12F)),
                PartPose.offset(-2F, -2.7F, -2.21F));
        PartDefinition wings1 = body.addOrReplaceChild("wings1",
                CubeListBuilder.create(),
                PartPose.offset(0F, 0F, 0F));
        wings1.addOrReplaceChild("wings1_left",
                CubeListBuilder.create()
                        .texOffs(114, 69).addBox(0F, -2.5F, -1F, 4F, 5F, 2F)
                        .texOffs(76, 97).addBox(3F, -1.5F, -1F, 5F, 3F, 2F, new CubeDeformation(-0.04F)),
                PartPose.offsetAndRotation(4.6F, -1.5F, -2F, 0F, -0.41888F, -0.069813F));
        wings1.addOrReplaceChild("wings1_right",
                CubeListBuilder.create()
                        .texOffs(0, 77).addBox(-4F, -2.5F, -1F, 4F, 5F, 2F)
                        .texOffs(90, 97).addBox(-8F, -1.5F, -1F, 5F, 3F, 2F, new CubeDeformation(-0.04F)),
                PartPose.offsetAndRotation(-4.6F, -1.5F, -2F, 0F, 0.41888F, 0.069813F));
        PartDefinition wings2 = body.addOrReplaceChild("wings2",
                CubeListBuilder.create(),
                PartPose.offset(0F, 0F, 0F));
        wings2.addOrReplaceChild("wings2_left",
                CubeListBuilder.create()
                        .texOffs(12, 77).addBox(0F, -2.5F, -1F, 4F, 5F, 2F)
                        .texOffs(104, 97).addBox(3F, -1.5F, -1F, 5F, 3F, 2F, new CubeDeformation(-0.04F)),
                PartPose.offsetAndRotation(4F, -3.3F, 0.4F, 0F, -0.24435F, -0.87266F));
        wings2.addOrReplaceChild("wings2_right",
                CubeListBuilder.create()
                        .texOffs(24, 77).addBox(-4F, -2.5F, -1F, 4F, 5F, 2F)
                        .texOffs(0, 102).addBox(-8F, -1.5F, -1F, 5F, 3F, 2F, new CubeDeformation(-0.04F)),
                PartPose.offsetAndRotation(-4F, -3.3F, 0.4F, 0F, 0.24435F, 0.87266F));
        PartDefinition wings3 = body.addOrReplaceChild("wings3",
                CubeListBuilder.create(),
                PartPose.offset(0F, 0F, 0F));
        wings3.addOrReplaceChild("wings3_left",
                CubeListBuilder.create()
                        .texOffs(20, 91).addBox(0F, -2F, -1F, 4F, 4F, 2F)
                        .texOffs(14, 102).addBox(3F, -1.5F, -1F, 4F, 3F, 2F, new CubeDeformation(-0.04F)),
                PartPose.offsetAndRotation(4.5F, -0.4F, 1.9F, 0F, -0.59341F, 0.59341F));
        wings3.addOrReplaceChild("wings3_right",
                CubeListBuilder.create()
                        .texOffs(32, 91).addBox(-4F, -2F, -1F, 4F, 4F, 2F)
                        .texOffs(26, 102).addBox(-7F, -1.5F, -1F, 4F, 3F, 2F, new CubeDeformation(-0.04F)),
                PartPose.offsetAndRotation(-4.5F, -0.4F, 1.9F, 0F, 0.59341F, -0.59341F));
        PartDefinition tail = body.addOrReplaceChild("tail",
                CubeListBuilder.create(),
                PartPose.offsetAndRotation(0F, -1.45F, 4.65F, 0.10472F, 0.13963F, 0F));
        PartDefinition halo = head.addOrReplaceChild("halo",
                CubeListBuilder.create(),
                PartPose.offsetAndRotation(0F, -11F, 0F, 0.2618F, 0F, 0F));
        PartDefinition haloOwn = halo.addOrReplaceChild("halo_own",
                CubeListBuilder.create(),
                PartPose.offset(0F, 0F, 0F));
        haloOwn.addOrReplaceChild("halo_own_0",
                CubeListBuilder.create()
                        .texOffs(94, 107).addBox(-3F, -1F, -7F, 6F, 2F, 2F),
                PartPose.offset(0F, 0F, 0F));
        haloOwn.addOrReplaceChild("halo_own_1",
                CubeListBuilder.create()
                        .texOffs(94, 107).addBox(-3F, -1F, -7F, 6F, 2F, 2F, new CubeDeformation(-0.06F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0.7854F, 0F));
        haloOwn.addOrReplaceChild("halo_own_2",
                CubeListBuilder.create()
                        .texOffs(94, 107).addBox(-3F, -1F, -7F, 6F, 2F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 1.5708F, 0F));
        haloOwn.addOrReplaceChild("halo_own_3",
                CubeListBuilder.create()
                        .texOffs(94, 107).addBox(-3F, -1F, -7F, 6F, 2F, 2F, new CubeDeformation(-0.06F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 2.3562F, 0F));
        haloOwn.addOrReplaceChild("halo_own_4",
                CubeListBuilder.create()
                        .texOffs(94, 107).addBox(-3F, -1F, -7F, 6F, 2F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 3.1416F, 0F));
        haloOwn.addOrReplaceChild("halo_own_5",
                CubeListBuilder.create()
                        .texOffs(94, 107).addBox(-3F, -1F, -7F, 6F, 2F, 2F, new CubeDeformation(-0.06F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 3.927F, 0F));
        haloOwn.addOrReplaceChild("halo_own_6",
                CubeListBuilder.create()
                        .texOffs(94, 107).addBox(-3F, -1F, -7F, 6F, 2F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 4.7124F, 0F));
        haloOwn.addOrReplaceChild("halo_own_7",
                CubeListBuilder.create()
                        .texOffs(94, 107).addBox(-3F, -1F, -7F, 6F, 2F, 2F, new CubeDeformation(-0.06F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 5.4978F, 0F));
        PartDefinition haloKept = halo.addOrReplaceChild("halo_kept",
                CubeListBuilder.create(),
                PartPose.offset(0F, 0F, 0F));
        haloKept.addOrReplaceChild("halo_kept_0",
                CubeListBuilder.create()
                        .texOffs(110, 107).addBox(-3F, -1F, -7F, 6F, 2F, 2F),
                PartPose.offset(0F, 0F, 0F));
        haloKept.addOrReplaceChild("halo_kept_1",
                CubeListBuilder.create()
                        .texOffs(0, 112).addBox(-3F, -1F, -7F, 6F, 2F, 2F, new CubeDeformation(-0.06F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0.7854F, 0F));
        haloKept.addOrReplaceChild("halo_kept_2",
                CubeListBuilder.create()
                        .texOffs(110, 107).addBox(-3F, -1F, -7F, 6F, 2F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 1.5708F, 0F));
        haloKept.addOrReplaceChild("halo_kept_3",
                CubeListBuilder.create()
                        .texOffs(0, 112).addBox(-3F, -1F, -7F, 6F, 2F, 2F, new CubeDeformation(-0.06F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 2.3562F, 0F));
        haloKept.addOrReplaceChild("halo_kept_4",
                CubeListBuilder.create()
                        .texOffs(110, 107).addBox(-3F, -1F, -7F, 6F, 2F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 3.1416F, 0F));
        haloKept.addOrReplaceChild("halo_kept_5",
                CubeListBuilder.create()
                        .texOffs(0, 112).addBox(-3F, -1F, -7F, 6F, 2F, 2F, new CubeDeformation(-0.06F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 3.927F, 0F));
        haloKept.addOrReplaceChild("halo_kept_6",
                CubeListBuilder.create()
                        .texOffs(110, 107).addBox(-3F, -1F, -7F, 6F, 2F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 4.7124F, 0F));
        haloKept.addOrReplaceChild("halo_kept_7",
                CubeListBuilder.create()
                        .texOffs(0, 112).addBox(-3F, -1F, -7F, 6F, 2F, 2F, new CubeDeformation(-0.06F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 5.4978F, 0F));
        PartDefinition crooked = head.addOrReplaceChild("crooked",
                CubeListBuilder.create(),
                PartPose.offsetAndRotation(4F, -11.4F, 0F, 0.10472F, 0F, -0.48869F));
        PartDefinition crookedOwn = crooked.addOrReplaceChild("crooked_own",
                CubeListBuilder.create(),
                PartPose.offset(0F, 0F, 0F));
        crookedOwn.addOrReplaceChild("crooked_own_0",
                CubeListBuilder.create()
                        .texOffs(94, 107).addBox(-3F, -1F, -7F, 6F, 2F, 2F),
                PartPose.offset(0F, 0F, 0F));
        crookedOwn.addOrReplaceChild("crooked_own_1",
                CubeListBuilder.create()
                        .texOffs(94, 107).addBox(-3F, -1F, -7F, 6F, 2F, 2F, new CubeDeformation(-0.06F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0.7854F, 0F));
        crookedOwn.addOrReplaceChild("crooked_own_2",
                CubeListBuilder.create()
                        .texOffs(94, 107).addBox(-3F, -1F, -7F, 6F, 2F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 1.5708F, 0F));
        crookedOwn.addOrReplaceChild("crooked_own_3",
                CubeListBuilder.create()
                        .texOffs(94, 107).addBox(-3F, -1F, -7F, 6F, 2F, 2F, new CubeDeformation(-0.06F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 2.3562F, 0F));
        crookedOwn.addOrReplaceChild("crooked_own_4",
                CubeListBuilder.create()
                        .texOffs(94, 107).addBox(-3F, -1F, -7F, 6F, 2F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 3.1416F, 0F));
        crookedOwn.addOrReplaceChild("crooked_own_5",
                CubeListBuilder.create()
                        .texOffs(94, 107).addBox(-3F, -1F, -7F, 6F, 2F, 2F, new CubeDeformation(-0.06F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 3.927F, 0F));
        crookedOwn.addOrReplaceChild("crooked_own_6",
                CubeListBuilder.create()
                        .texOffs(94, 107).addBox(-3F, -1F, -7F, 6F, 2F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 4.7124F, 0F));
        crookedOwn.addOrReplaceChild("crooked_own_7",
                CubeListBuilder.create()
                        .texOffs(94, 107).addBox(-3F, -1F, -7F, 6F, 2F, 2F, new CubeDeformation(-0.06F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 5.4978F, 0F));
        PartDefinition crookedKept = crooked.addOrReplaceChild("crooked_kept",
                CubeListBuilder.create(),
                PartPose.offset(0F, 0F, 0F));
        crookedKept.addOrReplaceChild("crooked_kept_0",
                CubeListBuilder.create()
                        .texOffs(110, 107).addBox(-3F, -1F, -7F, 6F, 2F, 2F),
                PartPose.offset(0F, 0F, 0F));
        crookedKept.addOrReplaceChild("crooked_kept_1",
                CubeListBuilder.create()
                        .texOffs(0, 112).addBox(-3F, -1F, -7F, 6F, 2F, 2F, new CubeDeformation(-0.06F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0.7854F, 0F));
        crookedKept.addOrReplaceChild("crooked_kept_2",
                CubeListBuilder.create()
                        .texOffs(110, 107).addBox(-3F, -1F, -7F, 6F, 2F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 1.5708F, 0F));
        crookedKept.addOrReplaceChild("crooked_kept_3",
                CubeListBuilder.create()
                        .texOffs(0, 112).addBox(-3F, -1F, -7F, 6F, 2F, 2F, new CubeDeformation(-0.06F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 2.3562F, 0F));
        crookedKept.addOrReplaceChild("crooked_kept_4",
                CubeListBuilder.create()
                        .texOffs(110, 107).addBox(-3F, -1F, -7F, 6F, 2F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 3.1416F, 0F));
        crookedKept.addOrReplaceChild("crooked_kept_5",
                CubeListBuilder.create()
                        .texOffs(0, 112).addBox(-3F, -1F, -7F, 6F, 2F, 2F, new CubeDeformation(-0.06F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 3.927F, 0F));
        crookedKept.addOrReplaceChild("crooked_kept_6",
                CubeListBuilder.create()
                        .texOffs(110, 107).addBox(-3F, -1F, -7F, 6F, 2F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 4.7124F, 0F));
        crookedKept.addOrReplaceChild("crooked_kept_7",
                CubeListBuilder.create()
                        .texOffs(0, 112).addBox(-3F, -1F, -7F, 6F, 2F, 2F, new CubeDeformation(-0.06F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 5.4978F, 0F));
        PartDefinition cap = head.addOrReplaceChild("cap",
                CubeListBuilder.create(),
                PartPose.offset(0F, -7.5F, 0.5F));
        cap.addOrReplaceChild("cap_own",
                CubeListBuilder.create()
                        .texOffs(0, 15).addBox(-5.5F, -1.6F, -5.5F, 11F, 4F, 10F)
                        .texOffs(90, 52).addBox(-3.5F, -3.6F, -3.5F, 7F, 2F, 6F)
                        .texOffs(122, 0).addBox(-5.48F, 2.4F, -5.52F, 2F, 2F, 1F)
                        .texOffs(122, 15).addBox(-1F, 2.4F, -5.52F, 2F, 2F, 1F)
                        .texOffs(74, 116).addBox(3.48F, 2.4F, -5.52F, 2F, 2F, 1F),
                PartPose.offset(0F, 0F, 0F));
        cap.addOrReplaceChild("cap_kept",
                CubeListBuilder.create()
                        .texOffs(42, 15).addBox(-5.5F, -1.6F, -5.5F, 11F, 4F, 10F)
                        .texOffs(0, 61).addBox(-3.5F, -3.6F, -3.5F, 7F, 2F, 6F)
                        .texOffs(80, 116).addBox(-5.48F, 2.4F, -5.52F, 2F, 2F, 1F)
                        .texOffs(86, 116).addBox(-1F, 2.4F, -5.52F, 2F, 2F, 1F)
                        .texOffs(92, 116).addBox(3.48F, 2.4F, -5.52F, 2F, 2F, 1F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition shard = head.addOrReplaceChild("shard",
                CubeListBuilder.create(),
                PartPose.offset(-3.3F, -3.7F, -4.85F));
        PartDefinition shardOwn = shard.addOrReplaceChild("shard_own",
                CubeListBuilder.create()
                        .texOffs(56, 29).addBox(-2.7F, -4.5F, -0.65F, 5F, 6F, 5F)
                        .texOffs(16, 112).addBox(-1.9F, -5.5F, 0.6F, 3F, 1F, 3F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0.12217F));
        PartDefinition shardOwnSide = shard.addOrReplaceChild("shard_own_side",
                CubeListBuilder.create(),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0.12217F));
        shardOwn.addOrReplaceChild("shard_own_point_0",
                CubeListBuilder.create()
                        .texOffs(118, 97).addBox(-1.5F, -1.5F, -0.97F, 3F, 3F, 2F),
                PartPose.offsetAndRotation(-1.15F, 1.35F, 0.35F, 0F, 0F, 0.7854F));
        shardOwn.addOrReplaceChild("shard_own_point_1",
                CubeListBuilder.create()
                        .texOffs(28, 112).addBox(-1F, -1F, -0.97F, 2F, 2F, 2F),
                PartPose.offsetAndRotation(1.15F, 1.05F, 0.35F, 0F, 0F, 0.7854F));
        shardOwnSide.addOrReplaceChild("shard_own_side_point_0",
                CubeListBuilder.create()
                        .texOffs(36, 112).addBox(-0.97F, -1F, -1F, 2F, 2F, 2F),
                PartPose.offsetAndRotation(-1.7F, 1.4F, 1.4F, 0.7854F, 0F, 0F));
        shardOwnSide.addOrReplaceChild("shard_own_side_point_1",
                CubeListBuilder.create()
                        .texOffs(44, 91).addBox(-0.95F, -1.5F, -1.5F, 2F, 3F, 3F),
                PartPose.offsetAndRotation(-1.7F, 1.1F, 3.3F, 0.7854F, 0F, 0F));
        PartDefinition shardKept = shard.addOrReplaceChild("shard_kept",
                CubeListBuilder.create()
                        .texOffs(76, 29).addBox(-2.7F, -4.5F, -0.65F, 5F, 6F, 5F)
                        .texOffs(44, 112).addBox(-1.9F, -5.5F, 0.6F, 3F, 1F, 3F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0.12217F));
        PartDefinition shardKeptSide = shard.addOrReplaceChild("shard_kept_side",
                CubeListBuilder.create(),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0.12217F));
        shardKept.addOrReplaceChild("shard_kept_point_0",
                CubeListBuilder.create()
                        .texOffs(38, 102).addBox(-1.5F, -1.5F, -0.97F, 3F, 3F, 2F),
                PartPose.offsetAndRotation(-1.15F, 1.35F, 0.35F, 0F, 0F, 0.7854F));
        shardKept.addOrReplaceChild("shard_kept_point_1",
                CubeListBuilder.create()
                        .texOffs(56, 112).addBox(-1F, -1F, -0.97F, 2F, 2F, 2F),
                PartPose.offsetAndRotation(1.15F, 1.05F, 0.35F, 0F, 0F, 0.7854F));
        shardKeptSide.addOrReplaceChild("shard_kept_side_point_0",
                CubeListBuilder.create()
                        .texOffs(64, 112).addBox(-0.97F, -1F, -1F, 2F, 2F, 2F),
                PartPose.offsetAndRotation(-1.7F, 1.4F, 1.4F, 0.7854F, 0F, 0F));
        shardKeptSide.addOrReplaceChild("shard_kept_side_point_1",
                CubeListBuilder.create()
                        .texOffs(54, 91).addBox(-0.95F, -1.5F, -1.5F, 2F, 3F, 3F),
                PartPose.offsetAndRotation(-1.7F, 1.1F, 3.3F, 0.7854F, 0F, 0F));
        shard.addOrReplaceChild("lid",
                CubeListBuilder.create()
                        .texOffs(0, 120).addBox(-1.5F, -0.6F, -0.6F, 3F, 1F, 1F),
                PartPose.offsetAndRotation(6.6F, 0.15F, 0.4F, 0F, 0F, -0.45379F));
        tail.addOrReplaceChild("tail_stub",
                CubeListBuilder.create()
                        .texOffs(110, 42).addBox(-1.5F, -1.5F, -1F, 3F, 3F, 6F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0.68068F, 0F, 0F));
        PartDefinition tailCrescent = tail.addOrReplaceChild("tail_crescent",
                CubeListBuilder.create()
                        .texOffs(72, 112).addBox(-2.16F, -1F, -1F, 4F, 2F, 2F)
                        .texOffs(36, 77).addBox(-1F, -1F, -4.32F, 2F, 3F, 4F),
                PartPose.offsetAndRotation(-0.7F, -1.08F, 3.6F, 0.13963F, -0.17453F, 0F));
        PartDefinition crescentLeft = tailCrescent.addOrReplaceChild("crescent_left",
                CubeListBuilder.create()
                        .texOffs(64, 91).addBox(-1F, -4F, -0.95F, 2F, 4F, 2F),
                PartPose.offsetAndRotation(1.8F, 0.6F, 0F, -0.50615F, 0F, 0.7854F));
        crescentLeft.addOrReplaceChild("crescent_horn_left",
                CubeListBuilder.create()
                        .texOffs(48, 102).addBox(-0.95F, -3F, -0.9F, 2F, 3F, 2F),
                PartPose.offsetAndRotation(0F, -3.3F, 0F, 0F, 0F, -1.0821F));
        PartDefinition crescentRight = tailCrescent.addOrReplaceChild("crescent_right",
                CubeListBuilder.create()
                        .texOffs(72, 91).addBox(-1F, -4F, -0.95F, 2F, 4F, 2F),
                PartPose.offsetAndRotation(-1.8F, 0.6F, 0F, -0.50615F, 0F, -0.7854F));
        crescentRight.addOrReplaceChild("crescent_horn_right",
                CubeListBuilder.create()
                        .texOffs(56, 102).addBox(-0.95F, -3F, -0.9F, 2F, 3F, 2F),
                PartPose.offsetAndRotation(0F, -3.3F, 0F, 0F, 0F, 1.0821F));
        PartDefinition tailFish = tail.addOrReplaceChild("tail_fish",
                CubeListBuilder.create()
                        .texOffs(26, 61).addBox(-1.5F, -1.5F, 0F, 3F, 3F, 5F),
                PartPose.offsetAndRotation(0F, 0F, -1F, 0.13963F, 0F, 0F));
        tailFish.addOrReplaceChild("fish_up",
                CubeListBuilder.create()
                        .texOffs(0, 52).addBox(-1F, -2F, 0F, 2F, 3F, 6F),
                PartPose.offsetAndRotation(0F, 0F, 3.6F, 0.66323F, 0F, 0F));
        tailFish.addOrReplaceChild("fish_down",
                CubeListBuilder.create()
                        .texOffs(16, 52).addBox(-1F, -2F, 0F, 2F, 3F, 6F, new CubeDeformation(-0.06F)),
                PartPose.offsetAndRotation(0F, 0F, 3.6F, -0.55851F, 0F, 0F));
        PartDefinition tailWheat = tail.addOrReplaceChild("tail_wheat",
                CubeListBuilder.create()
                        .texOffs(32, 52).addBox(-1F, -1F, 0F, 2F, 2F, 7F),
                PartPose.offsetAndRotation(0F, 0F, -1F, 0.66323F, 0F, 0F));
        tailWheat.addOrReplaceChild("wheat_ear",
                CubeListBuilder.create()
                        .texOffs(42, 61).addBox(-2F, -1.5F, 0F, 4F, 3F, 5F)
                        .texOffs(98, 116).addBox(-1F, -0.5F, 5F, 2F, 1F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 6.2F, -1.2566F, 0F, 0F));
        tail.addOrReplaceChild("tail_bob",
                CubeListBuilder.create()
                        .texOffs(64, 102).addBox(-2.5F, -1.5F, 0.5F, 5F, 3F, 2F)
                        .texOffs(48, 77).addBox(-1.5F, -2.5F, 0.53F, 3F, 5F, 2F)
                        .texOffs(60, 61).addBox(-1.47F, -1.47F, -0.5F, 3F, 3F, 5F),
                PartPose.offsetAndRotation(0F, -1.5F, -0.5F, 0.41888F, 0F, 0F));
        PartDefinition tailFan = tail.addOrReplaceChild("tail_fan",
                CubeListBuilder.create()
                        .texOffs(0, 42).addBox(-1.5F, -1F, -6F, 3F, 3F, 7F),
                PartPose.offsetAndRotation(0F, -1F, 4F, 0.20944F, -0.38397F, 0F));
        tailFan.addOrReplaceChild("fan_0",
                CubeListBuilder.create()
                        .texOffs(116, 29).addBox(-1F, -8F, -0.5F, 2F, 8F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0.24F, -0.45379F, 0F, -0.94248F));
        tailFan.addOrReplaceChild("fan_1",
                CubeListBuilder.create()
                        .texOffs(116, 29).addBox(-1F, -8F, -0.5F, 2F, 8F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0.12F, -0.66323F, 0F, -0.47124F));
        tailFan.addOrReplaceChild("fan_2",
                CubeListBuilder.create()
                        .texOffs(116, 29).addBox(-1F, -8F, -0.5F, 2F, 8F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0F, -0.80285F, 0F, 0F));
        tailFan.addOrReplaceChild("fan_3",
                CubeListBuilder.create()
                        .texOffs(116, 29).addBox(-1F, -8F, -0.5F, 2F, 8F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0.12F, -0.66323F, 0F, 0.47124F));
        tailFan.addOrReplaceChild("fan_4",
                CubeListBuilder.create()
                        .texOffs(116, 29).addBox(-1F, -8F, -0.5F, 2F, 8F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0.24F, -0.45379F, 0F, 0.94248F));
        PartDefinition tailPlumes = tail.addOrReplaceChild("tail_plumes",
                CubeListBuilder.create()
                        .texOffs(0, 42).addBox(-1.5F, -1F, -6F, 3F, 3F, 7F),
                PartPose.offsetAndRotation(0F, -1F, 4F, 0.20944F, -0.38397F, 0F));
        tailPlumes.addOrReplaceChild("plume_0",
                CubeListBuilder.create()
                        .texOffs(96, 29).addBox(-1.5F, -9F, -1F, 3F, 9F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0F, -0.47124F, 0F, -0.87266F));
        tailPlumes.addOrReplaceChild("plume_1",
                CubeListBuilder.create()
                        .texOffs(96, 29).addBox(-1.5F, -9F, -1F, 3F, 9F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0.15F, -0.7854F, 0F, 0.034907F));
        tailPlumes.addOrReplaceChild("plume_2",
                CubeListBuilder.create()
                        .texOffs(96, 29).addBox(-1.5F, -9F, -1F, 3F, 9F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0F, -1.0821F, 0F, 0.97738F));
        PartDefinition tailStreamer = tail.addOrReplaceChild("tail_streamer",
                CubeListBuilder.create()
                        .texOffs(78, 102).addBox(-1.5F, -0.5F, 0F, 3F, 1F, 4F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0.76794F, 0F, 0F));
        PartDefinition streamer1 = tailStreamer.addOrReplaceChild("streamer_1",
                CubeListBuilder.create()
                        .texOffs(92, 102).addBox(-1.5F, -0.5F, 0F, 3F, 1F, 4F, new CubeDeformation(-0.05F)),
                PartPose.offsetAndRotation(0F, 0F, 3.7F, -0.24435F, 0F, 0F));
        PartDefinition streamer2 = streamer1.addOrReplaceChild("streamer_2",
                CubeListBuilder.create()
                        .texOffs(106, 102).addBox(-1.5F, -0.5F, 0F, 3F, 1F, 4F),
                PartPose.offsetAndRotation(0F, 0F, 3.7F, -0.59341F, 0F, 0F));
        streamer2.addOrReplaceChild("streamer_3",
                CubeListBuilder.create()
                        .texOffs(0, 107).addBox(-1.5F, -0.5F, 0F, 3F, 1F, 4F, new CubeDeformation(-0.05F)),
                PartPose.offsetAndRotation(0F, 0F, 3.7F, -0.62832F, 0F, 0F));
        tail.addOrReplaceChild("tail_feather",
                CubeListBuilder.create()
                        .texOffs(20, 42).addBox(-2.5F, -0.5F, 0F, 5F, 1F, 9F),
                PartPose.offsetAndRotation(0F, 0F, -0.5F, 0.55851F, 0.43633F, 0F));
        PartDefinition tailKeterPlume = tail.addOrReplaceChild("tail_keter_plume",
                CubeListBuilder.create()
                        .texOffs(58, 77).addBox(-1.5F, -1.5F, -1F, 3F, 3F, 4F)
                        .texOffs(72, 77).addBox(-1F, -1F, 2F, 2F, 2F, 5F),
                PartPose.offsetAndRotation(0F, -1F, 0F, 0.80285F, 0F, 0F));
        PartDefinition keter1 = tailKeterPlume.addOrReplaceChild("keter_1",
                CubeListBuilder.create()
                        .texOffs(86, 77).addBox(-0.95F, -0.95F, 0F, 2F, 2F, 5F),
                PartPose.offsetAndRotation(0F, 0F, 6.6F, -0.83776F, 0F, 0F));
        keter1.addOrReplaceChild("keter_2",
                CubeListBuilder.create()
                        .texOffs(14, 107).addBox(-2.5F, -1F, 1F, 5F, 2F, 3F)
                        .texOffs(100, 77).addBox(-1.5F, -0.94F, 0F, 3F, 2F, 5F, new CubeDeformation(-0.05F)),
                PartPose.offsetAndRotation(0F, 0F, 4.6F, -0.41888F, 0F, 0.66323F));
        PartDefinition tailChokmahStar = tail.addOrReplaceChild("tail_chokmah_star",
                CubeListBuilder.create()
                        .texOffs(58, 77).addBox(-1.5F, -1.5F, -1F, 3F, 3F, 4F)
                        .texOffs(80, 91).addBox(-1F, -1F, 2F, 2F, 2F, 4F),
                PartPose.offsetAndRotation(0F, -1F, 0F, 0.69813F, 0F, 0F));
        PartDefinition chokmahStar = tailChokmahStar.addOrReplaceChild("chokmah_star",
                CubeListBuilder.create()
                        .texOffs(84, 112).addBox(-3.5F, -1F, -1F, 7F, 2F, 2F)
                        .texOffs(50, 52).addBox(-1F, -3.5F, -1F, 2F, 7F, 2F, new CubeDeformation(-0.05F))
                        .texOffs(0, 84).addBox(-1F, -1F, -2.5F, 2F, 2F, 5F, new CubeDeformation(-0.1F))
                        .texOffs(76, 61).addBox(-2F, -2F, -2F, 4F, 4F, 4F, new CubeDeformation(-0.6F)),
                PartPose.offsetAndRotation(0F, 0F, 6.6F, -0.34907F, 0.34907F, 0F));
        chokmahStar.addOrReplaceChild("chokmah_rays",
                CubeListBuilder.create()
                        .texOffs(102, 112).addBox(-2.5F, -1F, -1F, 5F, 2F, 2F, new CubeDeformation(-0.15F))
                        .texOffs(116, 77).addBox(-1F, -2.5F, -1F, 2F, 5F, 2F, new CubeDeformation(-0.2F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0.7854F));
        PartDefinition tailBinahVeil = tail.addOrReplaceChild("tail_binah_veil",
                CubeListBuilder.create()
                        .texOffs(58, 77).addBox(-1.5F, -1.5F, -1F, 3F, 3F, 4F),
                PartPose.offsetAndRotation(0F, -1F, 0F, 0.45379F, 0F, 0F));
        PartDefinition binahArmLeft = tailBinahVeil.addOrReplaceChild("binah_arm_left",
                CubeListBuilder.create()
                        .texOffs(92, 61).addBox(-1F, -1F, 0F, 2F, 2F, 6F),
                PartPose.offsetAndRotation(1F, -0.2F, 1.6F, 0.48869F, 0.73304F, 0F));
        binahArmLeft.addOrReplaceChild("binah_fall_left",
                CubeListBuilder.create()
                        .texOffs(58, 52).addBox(-2F, -1F, 0F, 4F, 2F, 7F),
                PartPose.offsetAndRotation(0F, 0F, 5F, -2.1293F, 0F, 0F));
        PartDefinition binahArmRight = tailBinahVeil.addOrReplaceChild("binah_arm_right",
                CubeListBuilder.create()
                        .texOffs(108, 61).addBox(-1F, -1F, 0F, 2F, 2F, 6F),
                PartPose.offsetAndRotation(-1F, -0.2F, 1.6F, 0.48869F, -0.73304F, 0F));
        binahArmRight.addOrReplaceChild("binah_fall_right",
                CubeListBuilder.create()
                        .texOffs(58, 52).addBox(-2F, -1F, 0F, 4F, 2F, 7F),
                PartPose.offsetAndRotation(0F, 0F, 5F, -2.1293F, 0F, 0F));
        PartDefinition tailDaatFork = tail.addOrReplaceChild("tail_daat_fork",
                CubeListBuilder.create()
                        .texOffs(0, 42).addBox(-1.5F, -1F, -6F, 3F, 3F, 7F),
                PartPose.offsetAndRotation(0F, -1F, 4F, 0.20944F, 0F, 0F));
        tailDaatFork.addOrReplaceChild("daat_solid",
                CubeListBuilder.create()
                        .texOffs(48, 42).addBox(-3F, -8F, -1F, 5F, 8F, 2F),
                PartPose.offsetAndRotation(-1.3F, 0F, 0F, -0.76794F, 0F, -0.59341F));
        tailDaatFork.addOrReplaceChild("daat_hollow",
                CubeListBuilder.create()
                        .texOffs(62, 42).addBox(-2F, -8F, -1F, 2F, 8F, 2F)
                        .texOffs(70, 42).addBox(2F, -8F, -1F, 2F, 8F, 2F)
                        .texOffs(116, 112).addBox(0F, -8F, -1F, 2F, 2F, 2F)
                        .texOffs(0, 116).addBox(0F, -2F, -1F, 2F, 2F, 2F),
                PartPose.offsetAndRotation(1.3F, 0F, 0.1F, -0.76794F, 0F, 0.59341F));
        PartDefinition tailChesedLotus = tail.addOrReplaceChild("tail_chesed_lotus",
                CubeListBuilder.create()
                        .texOffs(0, 42).addBox(-1.5F, -1F, -6F, 3F, 3F, 7F),
                PartPose.offsetAndRotation(0F, -1F, 4F, 0.20944F, 0F, 0F));
        tailChesedLotus.addOrReplaceChild("chesed_0",
                CubeListBuilder.create()
                        .texOffs(116, 52).addBox(-2F, -6F, -1F, 4F, 6F, 2F)
                        .texOffs(106, 116).addBox(-1F, -7F, -1F, 2F, 1F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0F, -0.66323F, 0F, -1.4661F));
        tailChesedLotus.addOrReplaceChild("chesed_1",
                CubeListBuilder.create()
                        .texOffs(116, 52).addBox(-2F, -6F, -1F, 4F, 6F, 2F)
                        .texOffs(106, 116).addBox(-1F, -7F, -1F, 2F, 1F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0.07F, -0.7854F, 0F, -0.73304F));
        tailChesedLotus.addOrReplaceChild("chesed_2",
                CubeListBuilder.create()
                        .texOffs(116, 52).addBox(-2F, -6F, -1F, 4F, 6F, 2F)
                        .texOffs(106, 116).addBox(-1F, -7F, -1F, 2F, 1F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0.14F, -0.90757F, 0F, 0F));
        tailChesedLotus.addOrReplaceChild("chesed_3",
                CubeListBuilder.create()
                        .texOffs(116, 52).addBox(-2F, -6F, -1F, 4F, 6F, 2F)
                        .texOffs(106, 116).addBox(-1F, -7F, -1F, 2F, 1F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0.21F, -0.7854F, 0F, 0.73304F));
        tailChesedLotus.addOrReplaceChild("chesed_4",
                CubeListBuilder.create()
                        .texOffs(116, 52).addBox(-2F, -6F, -1F, 4F, 6F, 2F)
                        .texOffs(106, 116).addBox(-1F, -7F, -1F, 2F, 1F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0.28F, -0.66323F, 0F, 1.4661F));
        tailChesedLotus.addOrReplaceChild("chesed_in_0",
                CubeListBuilder.create()
                        .texOffs(30, 107).addBox(-2F, -3F, -1F, 4F, 3F, 2F)
                        .texOffs(114, 116).addBox(-1F, -4F, -1F, 2F, 1F, 2F),
                PartPose.offsetAndRotation(0F, -0.4F, 1F, -1.1868F, 0F, -0.73304F));
        tailChesedLotus.addOrReplaceChild("chesed_in_1",
                CubeListBuilder.create()
                        .texOffs(30, 107).addBox(-2F, -3F, -1F, 4F, 3F, 2F)
                        .texOffs(114, 116).addBox(-1F, -4F, -1F, 2F, 1F, 2F),
                PartPose.offsetAndRotation(0F, -0.4F, 1.07F, -1.1868F, 0F, 0F));
        tailChesedLotus.addOrReplaceChild("chesed_in_2",
                CubeListBuilder.create()
                        .texOffs(30, 107).addBox(-2F, -3F, -1F, 4F, 3F, 2F)
                        .texOffs(114, 116).addBox(-1F, -4F, -1F, 2F, 1F, 2F),
                PartPose.offsetAndRotation(0F, -0.4F, 1.14F, -1.1868F, 0F, 0.73304F));
        PartDefinition tailGevurahBlade = tail.addOrReplaceChild("tail_gevurah_blade",
                CubeListBuilder.create()
                        .texOffs(58, 77).addBox(-1.5F, -1.5F, -1F, 3F, 3F, 4F)
                        .texOffs(42, 107).addBox(-1F, -1F, 2F, 2F, 2F, 3F),
                PartPose.offsetAndRotation(0F, -1F, 0F, 0.8203F, 0F, 0F));
        tailGevurahBlade.addOrReplaceChild("gevurah_blade",
                CubeListBuilder.create()
                        .texOffs(98, 0).addBox(-1F, -2F, 1F, 2F, 4F, 10F)
                        .texOffs(80, 52).addBox(-1.5F, -3.5F, 0F, 3F, 7F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 4.5F, 0F, 0F, 0.55851F));
        PartDefinition tailTiferetTwin = tail.addOrReplaceChild("tail_tiferet_twin",
                CubeListBuilder.create()
                        .texOffs(0, 42).addBox(-1.5F, -1F, -6F, 3F, 3F, 7F)
                        .texOffs(8, 116).addBox(-3.7F, -0.75F, -0.8F, 7F, 2F, 2F),
                PartPose.offsetAndRotation(0F, -1F, 4F, 0.20944F, 0F, 0F));
        tailTiferetTwin.addOrReplaceChild("tiferet_left",
                CubeListBuilder.create()
                        .texOffs(106, 29).addBox(-1.5F, -9F, -1F, 3F, 9F, 2F),
                PartPose.offsetAndRotation(2.7F, 0F, 0F, -0.5236F, 0F, 0F));
        tailTiferetTwin.addOrReplaceChild("tiferet_right",
                CubeListBuilder.create()
                        .texOffs(106, 29).addBox(-1.5F, -9F, -1F, 3F, 9F, 2F),
                PartPose.offsetAndRotation(-2.7F, 0F, 0F, -0.5236F, 0F, 0F));
        PartDefinition tailNetzachStem = tail.addOrReplaceChild("tail_netzach_stem",
                CubeListBuilder.create()
                        .texOffs(58, 77).addBox(-1.5F, -1.5F, -1F, 3F, 3F, 4F),
                PartPose.offsetAndRotation(0F, -1F, 0F, 0.66323F, 0F, 0F));
        PartDefinition netzach0 = tailNetzachStem.addOrReplaceChild("netzach_0",
                CubeListBuilder.create()
                        .texOffs(92, 91).addBox(-1F, -4F, -1F, 2F, 4F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 2F, -1.3614F, 0F, 0F));
        PartDefinition netzachLeft = netzach0.addOrReplaceChild("netzach_left",
                CubeListBuilder.create()
                        .texOffs(120, 102).addBox(-0.95F, -3F, -0.95F, 2F, 3F, 2F),
                PartPose.offsetAndRotation(0F, -3.3F, 0F, 0.20944F, 0F, 0.73304F));
        netzachLeft.addOrReplaceChild("netzach_left_up",
                CubeListBuilder.create()
                        .texOffs(52, 107).addBox(-0.9F, -3F, -0.9F, 2F, 3F, 2F)
                        .texOffs(100, 91).addBox(-1.5F, -5F, -1.5F, 3F, 3F, 3F),
                PartPose.offsetAndRotation(0F, -2.2F, 0F, 0.59341F, 0F, 0.38397F));
        netzachLeft.addOrReplaceChild("netzach_left_down",
                CubeListBuilder.create()
                        .texOffs(52, 107).addBox(-0.9F, -3F, -0.9F, 2F, 3F, 2F)
                        .texOffs(100, 91).addBox(-1.5F, -5F, -1.5F, 3F, 3F, 3F),
                PartPose.offsetAndRotation(0F, -2.2F, 0F, -0.59341F, 0F, -0.38397F));
        PartDefinition netzachRight = netzach0.addOrReplaceChild("netzach_right",
                CubeListBuilder.create()
                        .texOffs(60, 107).addBox(-0.95F, -3F, -0.95F, 2F, 3F, 2F),
                PartPose.offsetAndRotation(0F, -3.3F, 0F, 0.20944F, 0F, -0.73304F));
        netzachRight.addOrReplaceChild("netzach_right_up",
                CubeListBuilder.create()
                        .texOffs(52, 107).addBox(-0.9F, -3F, -0.9F, 2F, 3F, 2F)
                        .texOffs(100, 91).addBox(-1.5F, -5F, -1.5F, 3F, 3F, 3F),
                PartPose.offsetAndRotation(0F, -2.2F, 0F, 0.59341F, 0F, -0.38397F));
        netzachRight.addOrReplaceChild("netzach_right_down",
                CubeListBuilder.create()
                        .texOffs(52, 107).addBox(-0.9F, -3F, -0.9F, 2F, 3F, 2F)
                        .texOffs(100, 91).addBox(-1.5F, -5F, -1.5F, 3F, 3F, 3F),
                PartPose.offsetAndRotation(0F, -2.2F, 0F, -0.59341F, 0F, 0.38397F));
        PartDefinition tailHodZigzag = tail.addOrReplaceChild("tail_hod_zigzag",
                CubeListBuilder.create()
                        .texOffs(58, 77).addBox(-1.5F, -1.5F, -1F, 3F, 3F, 4F),
                PartPose.offsetAndRotation(0F, -1F, 0F, 0.5236F, 0F, 0F));
        PartDefinition hod0 = tailHodZigzag.addOrReplaceChild("hod_0",
                CubeListBuilder.create()
                        .texOffs(14, 84).addBox(-2F, -1F, 0F, 4F, 2F, 5F),
                PartPose.offsetAndRotation(0F, 0F, 2F, 0.73304F, 0F, 0F));
        PartDefinition hod1 = hod0.addOrReplaceChild("hod_1",
                CubeListBuilder.create()
                        .texOffs(32, 84).addBox(-2F, -1F, 0F, 4F, 2F, 5F, new CubeDeformation(-0.05F)),
                PartPose.offsetAndRotation(0F, 0F, 4.2F, -1.9548F, 0F, 0F));
        PartDefinition hod2 = hod1.addOrReplaceChild("hod_2",
                CubeListBuilder.create()
                        .texOffs(50, 84).addBox(-2F, -1F, 0F, 4F, 2F, 5F),
                PartPose.offsetAndRotation(0F, 0F, 4.2F, 1.9548F, 0F, 0F));
        hod2.addOrReplaceChild("hod_3",
                CubeListBuilder.create()
                        .texOffs(68, 84).addBox(-2F, -1F, 0F, 4F, 2F, 5F, new CubeDeformation(-0.05F)),
                PartPose.offsetAndRotation(0F, 0F, 4.2F, -1.9548F, 0F, 0F));
        PartDefinition tailYesodHorns = tail.addOrReplaceChild("tail_yesod_horns",
                CubeListBuilder.create()
                        .texOffs(58, 77).addBox(-1.5F, -1.5F, -1F, 3F, 3F, 4F),
                PartPose.offsetAndRotation(0F, -1F, 0F, 0.34907F, 0F, 0F));
        PartDefinition yesodLeft = tailYesodHorns.addOrReplaceChild("yesod_left",
                CubeListBuilder.create()
                        .texOffs(86, 84).addBox(-1.5F, -1.5F, 0F, 3F, 3F, 4F),
                PartPose.offsetAndRotation(1F, 0F, 1F, -0.24435F, 1.0123F, 0F));
        PartDefinition yesodLeft1 = yesodLeft.addOrReplaceChild("yesod_left_1",
                CubeListBuilder.create()
                        .texOffs(100, 84).addBox(-1.5F, -1.5F, 0F, 3F, 3F, 4F),
                PartPose.offsetAndRotation(0F, 0.2F, 2.8F, 0.97738F, -0.59341F, 0F));
        yesodLeft1.addOrReplaceChild("yesod_left_2",
                CubeListBuilder.create()
                        .texOffs(112, 91).addBox(-1F, -1F, 0F, 2F, 2F, 4F),
                PartPose.offsetAndRotation(0F, 0F, 3F, 0.62832F, 0F, 0F));
        PartDefinition yesodRight = tailYesodHorns.addOrReplaceChild("yesod_right",
                CubeListBuilder.create()
                        .texOffs(86, 84).addBox(-1.5F, -1.5F, 0F, 3F, 3F, 4F),
                PartPose.offsetAndRotation(-1F, 0F, 1F, -0.24435F, -1.0123F, 0F));
        PartDefinition yesodRight1 = yesodRight.addOrReplaceChild("yesod_right_1",
                CubeListBuilder.create()
                        .texOffs(100, 84).addBox(-1.5F, -1.5F, 0F, 3F, 3F, 4F),
                PartPose.offsetAndRotation(0F, 0.2F, 2.8F, 0.97738F, 0.59341F, 0F));
        yesodRight1.addOrReplaceChild("yesod_right_2",
                CubeListBuilder.create()
                        .texOffs(112, 91).addBox(-1F, -1F, 0F, 2F, 2F, 4F),
                PartPose.offsetAndRotation(0F, 0F, 3F, 0.62832F, 0F, 0F));
        PartDefinition tailMalkuthLinks = tail.addOrReplaceChild("tail_malkuth_links",
                CubeListBuilder.create()
                        .texOffs(58, 77).addBox(-1.5F, -1.5F, -1F, 3F, 3F, 4F),
                PartPose.offsetAndRotation(0F, -1F, 0F, 1.0123F, 0F, 0F));
        PartDefinition malkuth1 = tailMalkuthLinks.addOrReplaceChild("malkuth_1",
                CubeListBuilder.create(),
                PartPose.offsetAndRotation(0F, 0F, 2F, -1.0472F, 0F, 0F));
        PartDefinition malkuth2 = malkuth1.addOrReplaceChild("malkuth_2",
                CubeListBuilder.create(),
                PartPose.offsetAndRotation(0F, 0F, 3.4F, -0.62832F, 0F, 0F));
        PartDefinition malkuth3 = malkuth2.addOrReplaceChild("malkuth_3",
                CubeListBuilder.create(),
                PartPose.offsetAndRotation(0F, 0F, 3.4F, -0.5236F, 0F, 0F));
        malkuth1.addOrReplaceChild("malkuth_link_1",
                CubeListBuilder.create()
                        .texOffs(0, 69).addBox(-3F, -1F, 0F, 2F, 2F, 6F)
                        .texOffs(16, 69).addBox(1F, -1F, 0F, 2F, 2F, 6F)
                        .texOffs(26, 116).addBox(-1F, -1F, 0F, 2F, 2F, 2F)
                        .texOffs(34, 116).addBox(-1F, -1F, 4F, 2F, 2F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0.20944F));
        malkuth2.addOrReplaceChild("malkuth_link_2",
                CubeListBuilder.create()
                        .texOffs(32, 69).addBox(-3F, -1F, 0F, 2F, 2F, 6F)
                        .texOffs(48, 69).addBox(1F, -1F, 0F, 2F, 2F, 6F)
                        .texOffs(42, 116).addBox(-1F, -1F, 0F, 2F, 2F, 2F)
                        .texOffs(50, 116).addBox(-1F, -1F, 4F, 2F, 2F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 1.7802F));
        malkuth3.addOrReplaceChild("malkuth_link_3",
                CubeListBuilder.create()
                        .texOffs(64, 69).addBox(-3F, -1F, 0F, 2F, 2F, 6F)
                        .texOffs(80, 69).addBox(1F, -1F, 0F, 2F, 2F, 6F)
                        .texOffs(58, 116).addBox(-1F, -1F, 0F, 2F, 2F, 2F)
                        .texOffs(66, 116).addBox(-1F, -1F, 4F, 2F, 2F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0.20944F));
        PartDefinition tailParadiseSprig = tail.addOrReplaceChild("tail_paradise_sprig",
                CubeListBuilder.create()
                        .texOffs(58, 77).addBox(-1.5F, -1.5F, -1F, 3F, 3F, 4F)
                        .texOffs(114, 84).addBox(-1F, -1F, 2F, 2F, 2F, 5F),
                PartPose.offsetAndRotation(0F, -1F, 0F, 0.97738F, 0F, 0F));
        tailParadiseSprig.addOrReplaceChild("paradise_left",
                CubeListBuilder.create()
                        .texOffs(96, 69).addBox(-1.5F, -1F, 0F, 3F, 2F, 6F)
                        .texOffs(68, 107).addBox(-2.5F, -0.95F, 1.5F, 5F, 2F, 3F, new CubeDeformation(-0.02F)),
                PartPose.offsetAndRotation(0F, 0F, 6.2F, 0.34907F, 1.0472F, -0.27925F));
        tailParadiseSprig.addOrReplaceChild("paradise_right",
                CubeListBuilder.create()
                        .texOffs(96, 69).addBox(-1.5F, -1F, 0F, 3F, 2F, 6F)
                        .texOffs(68, 107).addBox(-2.5F, -0.95F, 1.5F, 5F, 2F, 3F, new CubeDeformation(-0.02F)),
                PartPose.offsetAndRotation(0F, 0F, 6.2F, 0.34907F, -1.0472F, 0.27925F));
        return LayerDefinition.create(mesh, 128, 128);
    }
}
