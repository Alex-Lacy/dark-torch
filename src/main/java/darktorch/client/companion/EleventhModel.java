package darktorch.client.companion;

import darktorch.companion.Eleventh.Act;
import darktorch.companion.Mood;
import darktorch.companion.Nature;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.util.Mth;

/**
 * A soft bright body sitting in the bowl of a broken clay vessel, with a piece of the lid for a hat and ten beads
 * round it. The body and the lit beads are drawn at full brightness and the clay is not, so the same model is used
 * twice over: once for each. The texture layout matches tools/draw_eleventh.py.
 */
final class EleventhModel extends EntityModel<EleventhRenderer.State> {
    private static final int BEADS = 10;
    /** The ring leaves room for one more. */
    private static final float APART = 30 * Mth.DEG_TO_RAD, FIRST = 45 * Mth.DEG_TO_RAD;
    private static final float FLOOR = 24;

    private final boolean bright;
    private final ModelPart all, bowl, body, upper, ring;
    private final ModelPart[] shards = new ModelPart[Nature.values().length], tops = new ModelPart[Nature.values().length];
    private final ModelPart[] eyes = new ModelPart[Mood.values().length];
    private final ModelPart[] clay = new ModelPart[BEADS], lit = new ModelPart[BEADS];
    private final ModelPart uncounted;

    EleventhModel(ModelPart root, boolean bright) {
        super(root, RenderTypes::entityCutout);
        this.bright = bright;
        all = root.getChild("all");
        bowl = all.getChild("bowl");
        body = all.getChild("body");
        upper = body.getChild("upper");
        ring = all.getChild("ring");
        for (Nature n : Nature.values()) {
            shards[n.ordinal()] = all.getChild("shard_" + n.ordinal());
            tops[n.ordinal()] = body.getChild("top_" + n.ordinal());
        }
        for (Mood m : Mood.values()) eyes[m.ordinal()] = body.getChild("eyes_" + m.ordinal());
        for (int i = 0; i < BEADS; i++) {
            clay[i] = ring.getChild("clay_" + i);
            lit[i] = ring.getChild("lit_" + i);
        }
        uncounted = ring.getChild("uncounted");
    }

    static LayerDefinition create() {
        MeshDefinition mesh = new MeshDefinition();
        // Everything hangs from the middle of the body, so it tips and squashes about its own centre.
        PartDefinition all = mesh.getRoot().addOrReplaceChild("all", CubeListBuilder.create(), PartPose.offset(0, FLOOR - 5, 0));
        CubeListBuilder bowl = CubeListBuilder.create()
                .texOffs(0, 24).addBox(-4, 4, -4, 8, 1, 8);
        for (int i = 0; i < 2; i++) {
            float edge = -5.15f + i * 9.3f;
            bowl.texOffs(86, 24).addBox(-3.08f, 3.9f, -4.6f + i * 8.2f, 6, 1, 1)
                    .texOffs(102, 24).addBox(-4.6f + i * 8.2f, 3.9f, -3.08f, 1, 1, 6)
                    .texOffs(32, 24).addBox(-3, 2, edge, 6, 2, 1)
                    .texOffs(48, 24).addBox(edge, 2, -3, 1, 2, 6)
                    .texOffs(64, 24).addBox(-4, 2.25f, edge, 1, 2, 1)
                    .texOffs(64, 24).addBox(3, 2.25f, edge, 1, 2, 1)
                    .texOffs(70, 24).addBox(-3 + i * 4, 1.35f, edge + 0.1f - i * 0.2f, 2, 1, 1)
                    .texOffs(78, 24).addBox(edge, 0, -3, 1, 2, 2);
        }
        all.addOrReplaceChild("bowl", bowl, PartPose.ZERO);

        PartDefinition body = all.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4, -3, -4, 8, 5, 5)
                .texOffs(26, 0).addBox(-3, -3, 1, 6, 5, 2)
                .texOffs(42, 0).addBox(-2, -2, 3, 4, 4, 1)
                .texOffs(52, 0).addBox(-3, 1.65f, -3, 6, 1, 5, new CubeDeformation(-0.1f)), PartPose.ZERO);
        body.addOrReplaceChild("upper", CubeListBuilder.create()
                .texOffs(74, 0).addBox(-3, -4.72f, -3.1f, 6, 2, 5, new CubeDeformation(-0.05f)), PartPose.ZERO);

        // The back of the lid is missing. A curl, fork, low swell, plume or trailing wisp escapes there.
        body.addOrReplaceChild("top_0", CubeListBuilder.create()
                .texOffs(104, 0).addBox(-1.5f, -4.9f, 2.35f, 3, 3, 2)
                .texOffs(10, 12).addBox(-0.95f, -5.8f, 2.75f, 2, 1, 2)
                .texOffs(18, 12).addBox(1.05f, -5.8f, 3, 1, 1, 1), PartPose.ZERO);
        body.addOrReplaceChild("top_1", CubeListBuilder.create()
                .texOffs(104, 12).addBox(-2.5f, -6.4f, 2.3f, 5, 4, 2)
                .texOffs(118, 12).addBox(-1.5f, -7.4f, 2.55f, 3, 1, 2)
                .texOffs(18, 12).addBox(-0.35f, -8.4f, 3, 1, 1, 1), PartPose.ZERO);
        body.addOrReplaceChild("top_2", CubeListBuilder.create()
                .texOffs(34, 12).addBox(-3.5f, -4, 2.15f, 7, 3, 1)
                .texOffs(50, 12).addBox(-5, -2.75f, 0.1f, 1, 3, 2)
                .texOffs(50, 12).addBox(4, -2.75f, 0.1f, 1, 3, 2), PartPose.ZERO);
        body.addOrReplaceChild("top_3", CubeListBuilder.create()
                .texOffs(56, 12).addBox(-1.5f, -8.8f, 2.15f, 3, 7, 2)
                .texOffs(96, 0).addBox(-1, -9.8f, 3, 2, 1, 2)
                .texOffs(18, 12).addBox(-0.5f, -10.8f, 4, 1, 1, 1), PartPose.ZERO);
        body.addOrReplaceChild("top_4", CubeListBuilder.create()
                .texOffs(0, 12).addBox(-3.5f, -5, 2.15f, 3, 4, 2)
                .texOffs(66, 12).addBox(-5, -3.5f, 0.5f, 2, 3, 2)
                .texOffs(30, 12).addBox(-5.25f, -1.3f, -0.5f, 1, 2, 1), PartPose.ZERO);

        for (int m = 0; m < 8; m++)
            body.addOrReplaceChild("eyes_" + m, CubeListBuilder.create().texOffs(m * 16, 60)
                    .addBox(-4, -2, 0, 8, 4, 0), PartPose.offset(0, -0.68f, -4.05f));

        shard(all, 0, CubeListBuilder.create()
                .texOffs(0, 44).addBox(-3, -6.9f, -3, 6, 1, 4)
                .texOffs(48, 54).addBox(-2.5f, -7.9f, -2.75f, 5, 1, 3)
                .texOffs(20, 44).addBox(-1, -8.9f, -2, 2, 1, 2)
                .texOffs(28, 44).addBox(-1.5f, -9.9f, -2.5f, 3, 1, 3), 0);
        shard(all, 1, CubeListBuilder.create()
                .texOffs(40, 44).addBox(-5.25f, -7.9f, -3.75f, 3, 2, 3)
                .texOffs(40, 44).addBox(2.25f, -7.9f, -3.75f, 3, 2, 3)
                .texOffs(52, 44).addBox(-6, -8.9f, -3.4f, 2, 1, 2)
                .texOffs(52, 44).addBox(4, -8.9f, -3.4f, 2, 1, 2), 0);
        // Stubborn wears the whole heavy rim, low over the eyes.
        all.addOrReplaceChild("shard_2", CubeListBuilder.create()
                .texOffs(60, 44).addBox(-6, -7.9f, -5.15f, 12, 3, 7)
                .texOffs(28, 34).addBox(-5, -4.9f, -5.15f, 10, 2, 1)
                .texOffs(64, 34).addBox(-5.15f, -4.9f, -4.15f, 1, 3, 4)
                .texOffs(64, 34).addBox(4.15f, -4.9f, -4.15f, 1, 3, 4), PartPose.ZERO);
        shard(all, 3, CubeListBuilder.create()
                .texOffs(32, 50).addBox(-1, -9.9f, -4, 2, 4, 5)
                .texOffs(14, 52).addBox(-1.5f, -10.9f, -2, 3, 1, 4), 0);
        shard(all, 4, CubeListBuilder.create()
                .texOffs(0, 44).addBox(-2, -6.9f, -3, 6, 1, 4)
                .texOffs(28, 44).addBox(1, -7.9f, -2.5f, 3, 1, 3), 12);

        PartDefinition ring = all.addOrReplaceChild("ring", CubeListBuilder.create(), PartPose.offset(0, 1, 0));
        CubeDeformation smaller = new CubeDeformation(-0.25f);
        for (int i = 0; i < BEADS; i++) {
            ring.addOrReplaceChild("clay_" + i, CubeListBuilder.create().texOffs(80, 12).addBox(-1, -1, -1, 2, 2, 2, smaller), PartPose.ZERO);
            ring.addOrReplaceChild("lit_" + i, CubeListBuilder.create().texOffs(88, 12).addBox(-1, -1, -1, 2, 2, 2, new CubeDeformation(-0.12f)), PartPose.ZERO);
        }
        ring.addOrReplaceChild("uncounted", CubeListBuilder.create().texOffs(96, 12).addBox(-1, -1, -1, 2, 2, 2), PartPose.ZERO);
        return LayerDefinition.create(mesh, 128, 64);
    }

    private static void shard(PartDefinition all, int nature, CubeListBuilder b, float side) {
        b.texOffs(76, 34).addBox(-4.5f, -5.9f, -4, 9, 1, 6)
                .texOffs(28, 34).addBox(-5, -5.8f, -5.15f, 10, 2, 1)
                .texOffs(50, 34).addBox(-5, -3.8f, -5.15f, 2, 1, 1)
                .texOffs(56, 34).addBox(2, -3.8f, -5.15f, 3, 1, 1)
                .texOffs(64, 34).addBox(-5.15f - side * 0.02f, -5.85f - side * 0.04f, -4.15f, 1, 3, 4)
                .texOffs(64, 34).addBox(4.15f, -5.85f, -4.15f, 1, 3, 4);
        all.addOrReplaceChild("shard_" + nature, b, PartPose.offsetAndRotation(0, -side * 0.06f, 0, 0, 0, side * Mth.DEG_TO_RAD));
    }

    @Override
    public void setupAnim(EleventhRenderer.State s) {
        super.setupAnim(s);
        float t = s.ageInTicks, act = s.actAge;
        Mood face = s.mood;
        // It blinks, like anything alive.
        boolean blink = (face == Mood.CALM || face == Mood.HUNTED) && (int) (t + s.offset) % 83 < 4;
        for (Mood m : Mood.values()) eyes[m.ordinal()].visible = bright && m == (blink ? Mood.ASLEEP : face);

        bowl.visible = !bright;
        body.visible = bright;
        upper.visible = s.shard > -1;
        for (int i = 0; i < shards.length; i++) {
            shards[i].visible = !bright && i == s.nature.ordinal();
            tops[i].visible = i == s.nature.ordinal();
        }
        ModelPart shard = shards[s.nature.ordinal()];
        shard.y -= s.shard;

        all.xRot += s.xRot * Mth.DEG_TO_RAD + s.lean;
        all.zRot += s.tip;
        body.y += s.droop;
        float breathe = 1 + 0.02f * Mth.sin(t * 0.09f + s.offset);
        body.yScale *= breathe;
        body.xScale *= 2 - breathe;
        body.zScale *= 2 - breathe;

        float radius = s.radius, scale = 1;
        switch (s.act) {
            case SPIN -> {
                float k = Mth.clamp(act / 16f, 0, 1);
                all.yRot += Mth.TWO_PI * (k * k * (3 - 2 * k));
                shard.y -= 1.5f * Mth.sin(k * Mth.PI);
            }
            case DANCE -> {
                all.zRot += 0.35f * Mth.sin(act * 0.3f);
                shard.y -= 1.6f * Math.abs(Mth.sin(act * 0.3f));
            }
            case YES -> all.xRot += 0.35f * Mth.sin(act * 0.7f) * Math.max(0, 1 - act / 18f);
            case NO -> all.yRot += 0.6f * Mth.sin(act * 0.9f) * Math.max(0, 1 - act / 22f);
            case WORK -> all.xRot += 0.25f * Math.abs(Mth.sin(act * 0.45f));
            case HATCH -> {
                // A light first, then the pieces close round it, then the beads.
                scale = Mth.clamp(act / 14f, 0.05f, 1);
                float pieces = 1 - Mth.clamp((act - 8) / 16f, 0, 1);
                shard.y -= 9 * pieces;
                bowl.y += 7 * pieces;
                radius = Math.max(0.01f, radius * Mth.clamp((act - 44) / 14f, 0, 1));
            }
            case SWIRL -> {
                // Nothing yet but a spinning spark, growing as it comes.
                bowl.visible = shard.visible = false;
                all.yRot += act * 0.9f;
                all.zRot += 0.5f * Mth.sin(act * 0.5f);
                scale = Math.min(0.62f, 0.25f + act * 0.012f);
                radius = 0.01f;
            }
            case POP -> {
                // Too big, a little too small, and then just right.
                float k = Mth.clamp(act / 16f, 0, 1);
                scale = 1 - (float) Math.exp(-5 * k) * Mth.cos(k * 11) * 0.6f * (1 - k);
                shard.y -= 5 * Mth.sin(Mth.clamp(act / 12f, 0, 1) * Mth.PI);
                all.yRot += Mth.TWO_PI * (1 - k) * (1 - k) * 0.8f;
                radius *= Mth.clamp((act - 2) / 10f, 0.01f, 1);
            }
            case LEAVE -> {
                float k = Mth.clamp(act / 15f, 0, 1);
                scale = 1 - 0.9f * k * k;
                radius *= 1 - k;
                all.yRot += k * k * 4 * Mth.TWO_PI;
            }
            case BURST -> {
                float k = Mth.clamp(act / 8f, 0, 1);
                scale = 1 + 0.7f * Mth.sin(k * Mth.PI);
                shard.y -= 7 * Mth.sin(Mth.clamp(act / 20f, 0, 1) * Mth.PI);
                radius *= 1 + 1.4f * Mth.sin(Mth.clamp(act / 20f, 0, 1) * Mth.PI);
            }
            case HIDE -> {
                // Small, with its beads held in.
                scale = 0.8f;
                radius *= 0.75f;
            }
            case FADE -> {
                float k = Mth.clamp((act - 60) / 30f, 0, 1);
                scale = 1 - 0.85f * k;
                radius *= 1 - 0.7f * k;
            }
            default -> {}
        }
        all.xScale *= scale;
        all.yScale *= scale;
        all.zScale *= scale;
        if (s.mood == Mood.HUNTED) all.x += 0.25f * Mth.sin(t * 2.1f);

        ring.xRot += 20 * Mth.DEG_TO_RAD;
        // Fading, it loses them one at a time.
        int gone = s.act == Act.FADE ? (int) Mth.clamp(act / 6f, 0, 10) : 0;
        int counting = s.act == Act.COUNT ? (int) (act / 8f) : -1;
        for (int i = 0; i < BEADS; i++) {
            boolean on = i < s.beads - gone;
            lit[i].visible = bright && on;
            clay[i].visible = !bright && !on;
            place(lit[i], i, s.ring, radius, s.mood == Mood.SAD);
            place(clay[i], i, s.ring, radius, s.mood == Mood.SAD);
            if (i == counting) {
                lit[i].y -= 1.5f;
                clay[i].y -= 1.5f;
                lit[i].xScale = lit[i].yScale = lit[i].zScale = clay[i].xScale = clay[i].yScale = clay[i].zScale = 1.5f;
            }
        }
        uncounted.visible = bright && s.beads > BEADS;
        // Halfway across the gap.
        float a = s.ring + FIRST + 10.5f * APART;
        uncounted.setPos(radius * Mth.sin(a), 0.4f * Mth.sin(t * 0.05f), -radius * Mth.cos(a));
    }

    private void place(ModelPart bead, int i, float turn, float radius, boolean sag) {
        float a = turn + FIRST + i * APART;
        bead.setPos(radius * Mth.sin(a), sag ? 2 : 0, -radius * Mth.cos(a));
        bead.yRot = -a;
    }
}
