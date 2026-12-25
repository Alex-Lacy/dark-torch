package darktorch.client.fight;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import darktorch.DarkTorchMod;
import darktorch.client.HermitBareAnimations;
import darktorch.client.HermitBareModel;
import darktorch.client.HermitBathhouseAnimations;
import darktorch.client.HermitBathhouseModel;
import darktorch.client.HermitBoatAnimations;
import darktorch.client.HermitBoatModel;
import darktorch.client.HermitCrabModel;
import darktorch.client.HermitOvenAnimations;
import darktorch.client.HermitOvenModel;
import darktorch.client.HermitTowerAnimations;
import darktorch.client.HermitTowerModel;
import darktorch.client.HermitTubAnimations;
import darktorch.client.HermitTubModel;
import darktorch.fight.FightMobs;
import darktorch.fight.Hermit;
import darktorch.fight.Hermit.Act;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** The Great Hermit in whichever house it has on, and what's in the houses. */
final class HermitBody extends EntityRenderer<Hermit, FightState> {
    private static Played.Look<Hermit> look(String skin, java.util.function.Supplier<net.minecraft.client.model.geom.builders.LayerDefinition> made) {
        return new Played.Look<Hermit>("yesod/" + skin, made).sized(2, 2.5).reads((e, s) -> {
            s.more[0] = e.down() ? 1 : 0;
            s.more[1] = e.act() == Act.KEPT ? 1 : 0;
        });
    }

    /** On the ground its house is real blocks, so only what sticks out of it is drawn. */
    static final Played.Look<Hermit> BATH = look("hermit_bathhouse", HermitBathhouseModel::createBodyLayer).stands(HermitBathhouseAnimations.IDLE, HermitBathhouseAnimations.MOVE, 1)
            .on(Act.SITS, HermitBathhouseAnimations.SAT).on(Act.OPEN, HermitBathhouseAnimations.SAT).on(Act.HOLDS, HermitBathhouseAnimations.SAT).on(Act.SQUEEZES, HermitBathhouseAnimations.SAT).on(Act.SHUTS, HermitBathhouseAnimations.SAT)
            .on(Act.RISES, HermitBathhouseAnimations.RISE).on(Act.SLAMS, HermitBathhouseAnimations.SLAM, Hermit.SLAM, 1.1).on(Act.SHOVES, HermitBathhouseAnimations.SLAM_OUT, Hermit.SHOVE, 0.9)
            .on(Act.SIDLES, HermitBathhouseAnimations.SIDLE, Hermit.SIDLE, 1.3).on(Act.SETTLES, HermitBathhouseAnimations.SETTLE, Hermit.SETTLE, 2.1).on(Act.STEAMS, HermitBathhouseAnimations.STEAM, Hermit.STEAM, 1.3)
            .on(Act.SWEEPS, HermitBathhouseAnimations.SWEEP_ROOF, Hermit.SWEEP, 1.1).shape((p, s) -> {
                p.apply("house").visible = s.more[0] == 0;
                p.apply("coil_0").visible = s.more[0] == 0;
                // The rest of its legs would come through the walls.
                for (int k = 1; k < 4; k++) p.apply("leg_" + k + "_left").visible = p.apply("leg_" + k + "_right").visible = s.more[0] == 0;
            });
    private static final Played.Look<Hermit> TOWER = look("hermit_tower", HermitTowerModel::createBodyLayer).stands(HermitTowerAnimations.IDLE, HermitTowerAnimations.MOVE, 1)
            .on(Act.RISES, HermitTowerAnimations.RISE).on(Act.SLAMS, HermitTowerAnimations.SLAM, Hermit.SLAM, 1.1).on(Act.FLINGS, HermitTowerAnimations.SLAM, Hermit.FLING, 1.1)
            .on(Act.TOPPLES, HermitTowerAnimations.TOPPLE, Hermit.TOPPLE, 2.35, Hermit.TOPPLE + 80, 6.35).shape((p, s) -> p.apply("body").visible = s.more[0] == 0);
    private static final Played.Look<Hermit> BARE = look("hermit_bare", HermitBareModel::createBodyLayer).stands(HermitBareAnimations.IDLE, HermitBareAnimations.MOVE, 0.6)
            .on(Act.FLINGS, HermitBareAnimations.FLING, Hermit.FLING, 1.08).on(Act.RAPS, HermitBareAnimations.RAP, Hermit.KNOCK, 1.1, Hermit.KNOCK + 90, 5.6).on(Act.HOUSES, HermitBareAnimations.SQUEEZE_IN, Hermit.IN, 2.4)
            .on(Act.KEPT, HermitBareAnimations.SAT).held((r, s) -> {
                // As much of it as would go in.
                if (s.more[1] > 0) r.stand("darktorch:hermit_crab_shell", 0.8, 0.8, 0.8);
            }, "body", "coil_0", "coil_1", "coil_2", "coil_3", "coil_4", "coil_5", "coil_6");
    private static final Played.Look<Hermit> TUB = look("hermit_tub", HermitTubModel::createBodyLayer).stands(HermitTubAnimations.IDLE, HermitTubAnimations.MOVE, 1)
            .on(Act.SLAMS, HermitTubAnimations.SLAM, Hermit.SLAM, 1.1).on(Act.FLINGS, HermitTubAnimations.FLING, Hermit.FLING, 1.08);
    private static final Played.Look<Hermit> BOAT = look("hermit_boat", HermitBoatModel::createBodyLayer).stands(HermitBoatAnimations.IDLE, HermitBoatAnimations.MOVE, 1)
            .on(Act.CIRCLES, HermitBoatAnimations.CIRCLE, Hermit.CIRCLE, 1.2).on(Act.FLINGS, HermitBoatAnimations.FLING, Hermit.FLING, 1.08);
    private static final Played.Look<Hermit> OVEN = look("hermit_oven", HermitOvenModel::createBodyLayer).stands(HermitOvenAnimations.IDLE, HermitOvenAnimations.MOVE, 1)
            .on(Act.COUGHS, HermitOvenAnimations.COUGH, Hermit.COUGH, 1.08).on(Act.FLINGS, HermitOvenAnimations.FLING, Hermit.FLING, 1.08);

    private final List<Played<Hermit>> houses = new ArrayList<>();

    HermitBody(EntityRendererProvider.Context context) {
        super(context);
        for (var l : List.of(BATH, TOWER, BARE, TUB, BOAT, OVEN)) houses.add(new Played<>(context, l));
    }

    @Override
    public FightState createRenderState() {
        return new FightState();
    }

    @Override
    protected AABB getBoundingBoxForCulling(Hermit e, float partial) {
        return e.getBoundingBox().inflate(24);
    }

    @Override
    public void extractRenderState(Hermit e, FightState s, float partial) {
        houses.get(e.house().ordinal()).extractRenderState(e, s, partial);
        s.more[2] = e.house().ordinal();
    }

    @Override
    public void submit(FightState s, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        houses.get((int) s.more[2]).submit(s, pose, collector, camera);
    }

    // ---- What's in the houses ----

    private static final ModelLayerLocation TAIL = new ModelLayerLocation(DarkTorchMod.id("fight/hermit_tail"), "main"), BELL = new ModelLayerLocation(DarkTorchMod.id("fight/hermit_bell"), "main"), SMALL = new ModelLayerLocation(DarkTorchMod.id("fight/hermit_small"), "main");

    static void layers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(TAIL, HermitBareModel::createBodyLayer);
        event.registerLayerDefinition(BELL, HermitTowerModel::createBodyLayer);
        event.registerLayerDefinition(SMALL, HermitCrabModel::createBodyLayer);
    }

    /** One part of a body on its own, with whatever hangs from it. */
    private static final class Bit extends EntityModel<FightRenderers.PropState> {
        final Function<String, ModelPart> parts;
        private final java.util.function.BiConsumer<Bit, FightRenderers.PropState> poses;

        Bit(ModelPart root, java.util.function.BiConsumer<Bit, FightRenderers.PropState> poses) {
            super(root);
            parts = root.createPartLookup();
            this.poses = poses;
        }

        @Override
        public void setupAnim(FightRenderers.PropState s) {
            super.setupAnim(s);
            poses.accept(this, s);
        }
    }

    /** Its tail on the wall of a room or round a post, the claw it shuts a door with, the bell, and the crabs that live in the row. */
    static final class Bits {
        private static final Identifier BARE_SKIN = DarkTorchMod.id("textures/entity/yesod/hermit_bare.png"), TOWER_SKIN = DarkTorchMod.id("textures/entity/yesod/hermit_tower.png"), SMALL_SKIN = DarkTorchMod.id("textures/entity/yesod/hermit_crab.png");
        private final Bit tail, claw, bell, small;

        private static ModelPart at(ModelPart root, String... way) {
            for (String w : way) root = root.getChild(w);
            root.setPos(0, 0, 0);
            root.setRotation(0, 0, 0);
            root.setInitialPose(root.storePose());
            return root;
        }

        Bits(EntityRendererProvider.Context context) {
            tail = new Bit(at(context.bakeLayer(TAIL), "body", "coil_0"), Bits::curls);
            claw = new Bit(at(context.bakeLayer(TAIL), "body", "crab", "arm", "great_claw"), (b, s) -> {});
            bell = new Bit(at(context.bakeLayer(BELL), "body", "house", "shaft", "belfry", "bell"), (b, s) -> {});
            small = new Bit(context.bakeLayer(SMALL), (b, s) -> {});
        }

        private static void curls(Bit b, FightRenderers.PropState s) {
            boolean post = (s.state & 2) != 0;
            for (int i = 1; i <= 6; i++) {
                ModelPart p = b.parts.apply("coil_" + i);
                float moves = Mth.sin(s.ageInTicks * 0.06f + i) * 0.05f;
                p.setRotation(post ? 0.2f + moves : 0.72f + i * 0.08f + moves, post ? 1.0f : 0, 0);
            }
        }

        private static void draw(Bit of, Identifier skin, FightRenderers.PropState s, PoseStack pose, SubmitNodeCollector collector, Consumer<PoseStack> place) {
            pose.pushPose();
            pose.rotate(Axis.YP.rotationDegrees(180 - s.yaw));
            pose.scale(-1, -1, 1);
            place.accept(pose);
            collector.submitModel(of, s, pose, of.renderType(skin), s.lightCoords, OverlayTexture.NO_OVERLAY, -1, null, s.outlineColor);
            pose.popPose();
        }

        /** Whether this was one of them. Down is up in here, and it faces away. */
        boolean draws(FightRenderers.PropState s, PoseStack pose, SubmitNodeCollector collector) {
            if (s.owner != FightMobs.GREAT_HERMIT.get()) return false;
            switch (s.kind) {
                case "coil" -> {
                    boolean post = (s.state & 2) != 0, swells = (s.state & 1) != 0;
                    float grown = swells ? Math.min(1, s.since / Hermit.SQUEEZE) : 1 - Math.min(1, s.since / 10), beats = swells ? Mth.sin(s.since * 0.8f) * 0.04f : 0;
                    float big = post ? 0.85f : 1.15f + (s.ageInTicks < 12 ? 0 : grown * grown * 1.5f + beats);
                    draw(tail, BARE_SKIN, s, pose, collector, p -> {
                        if (post) {
                            p.translate(-0.57f, -0.6f, 0.35f);
                            p.rotate(Axis.YP.rotationDegrees(60));
                        } else {
                            p.translate(1.3f, -0.8f * big, 0.1f);
                            p.rotate(Axis.YP.rotationDegrees(-90));
                        }
                        p.scale(big, big, big);
                    });
                }
                case "claw" -> {
                    float in = 1 - Math.min(1, s.since / 5);
                    draw(claw, BARE_SKIN, s, pose, collector, p -> {
                        p.translate(-1.9f - in * 3, -1.5f, 0);
                        p.rotate(Axis.YP.rotationDegrees(-90));
                        p.scale(1.6f, 1.6f, 1.6f);
                    });
                }
                case "bell" -> {
                    float t = s.state == 0 ? 0 : s.since, out = Math.min(1, t / (Hermit.SWING - 4)) * 1.5f, round = Math.max(0, t - Hermit.SWING + 4) * 30, back = Mth.clamp(t - Hermit.SWING - 10, 0, 10) / 10;
                    draw(bell, TOWER_SKIN, s, pose, collector, p -> {
                        p.rotate(Axis.YP.rotationDegrees(Math.min(360, round)));
                        p.translate(out * (1 - back), -1.2f, 0);
                        p.rotate(Axis.ZP.rotationDegrees(-out * (1 - back) * 24));
                        p.scale(1.3f, 1.3f, 1.3f);
                    });
                }
                case "crab" -> draw(small, SMALL_SKIN, s, pose, collector, p -> p.translate(0, -1.501f, 0));
                default -> {}
            }
            return true;
        }
    }
}
