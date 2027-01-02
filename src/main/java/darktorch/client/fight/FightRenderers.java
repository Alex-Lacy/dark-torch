package darktorch.client.fight;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import darktorch.DarkTorchMod;
import darktorch.client.GreatBoarModel;
import darktorch.fight.BoarFlowers;
import darktorch.fight.Fight;
import darktorch.fight.FightMobs;
import darktorch.fight.Prop;
import java.util.HashMap;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Supplier;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import org.jspecify.annotations.Nullable;

/** How the later bosses look, and what belongs to their fights. */
@EventBusSubscriber(modid = DarkTorchMod.MODID, value = Dist.CLIENT)
public final class FightRenderers {
    private FightRenderers() {}

    static final ModelLayerLocation BOAR = new ModelLayerLocation(DarkTorchMod.id("great_boar"), "main");

    @SubscribeEvent
    public static void layers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(BOAR, GreatBoarModel::createBodyLayer);
        Looks.load();
        SeparatorBody.load();
        ProxyBody.load();
        Played.layers(event);
        Statues.layers(event);
        KineBody.layers(event);
        HermitBody.layers(event);
        FrogBody.layers(event);
        RiderBody.layers(event);
        KnightBody.layers(event);
        HunterBody.layers(event);
        EelBody.layers(event);
        MoonBody.layers(event);
        CalfBody.layers(event);
        AmanuensisBody.layers(event);
        ChashmalBody.layers(event);
        FlockBody.layers(event);
        WatcherBody.layers(event);
        ProcessionBody.layers(event);
    }

    @SubscribeEvent
    public static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(FightMobs.GREAT_BOAR.get(), BoarRenderer::new);
        event.registerEntityRenderer(FightMobs.SMITH.get(), c -> new Played<>(c, Looks.SMITH));
        PROPS.put(FightMobs.SMITH.get(), SmithBody::prop);
        event.registerEntityRenderer(FightMobs.WEEPING_MOTHER.get(), c -> new Boss<>(c, 40, (e, s) -> {}, (r, s) -> {}));
        PROPS.put(FightMobs.WEEPING_MOTHER.get(), Bowl::prop);
        event.registerEntityRenderer(FightMobs.HORN_GATE.get(), c -> new Played<>(c, KeeperBody.LOOK));
        PROPS.put(FightMobs.HORN_GATE.get(), KeeperBody::prop);
        event.registerEntityRenderer(FightMobs.OBELUS.get(), c -> new Played<>(c, Looks.OBELUS));
        event.registerEntityRenderer(FightMobs.HINDERER.get(), c -> new Played<>(c, Looks.HINDERER));
        event.registerEntityRenderer(FightMobs.GREAT_HERMIT.get(), HermitBody::new);
        event.registerEntityRenderer(FightMobs.MILL_GIANT.get(), c -> new Played<>(c, MillBody.LOOK));
        PROPS.put(FightMobs.MILL_GIANT.get(), MillBody::prop);
        event.registerEntityRenderer(FightMobs.CHAINED_DRAGON.get(), c -> new Played<>(c, DragonBody.LOOK));
        PROPS.put(FightMobs.CHAINED_DRAGON.get(), DragonBody::prop);
        event.registerEntityRenderer(FightMobs.VINTNER.get(), c -> new Played<>(c, VintnerBody.LOOK));
        event.registerEntityRenderer(FightMobs.REVELLER.get(), c -> new Played<>(c, VintnerBody.GUEST));
        PROPS.put(FightMobs.VINTNER.get(), VintnerBody::prop);
        event.registerEntityRenderer(FightMobs.ZIZ.get(), c -> new Played<>(c, ZizBody.LOOK));
        PROPS.put(FightMobs.ZIZ.get(), ZizBody::prop);
        event.registerEntityRenderer(FightMobs.SWALLOWER.get(), c -> new Played<>(c, SwallowerBody.LOOK));
        PROPS.put(FightMobs.SWALLOWER.get(), SwallowerBody::prop);
        event.registerEntityRenderer(FightMobs.ASTROLOGER.get(), c -> new Played<>(c, AstrologerBody.LOOK));
        PROPS.put(FightMobs.ASTROLOGER.get(), AstrologerBody::prop);
        event.registerEntityRenderer(FightMobs.DISTANT_PROXY.get(), c -> new Played<>(c, ProxyBody.LOOK));
        PROPS.put(FightMobs.DISTANT_PROXY.get(), ProxyBody::prop);
        event.registerEntityRenderer(FightMobs.GREAT_BEETLE.get(), c -> new Played<>(c, BeetleBody.LOOK));
        PROPS.put(FightMobs.GREAT_BEETLE.get(), BeetleBody::prop);
        event.registerEntityRenderer(FightMobs.FELT_DARK.get(), FeltBody.Both::new);
        event.registerEntityRenderer(FightMobs.COVERER.get(), c -> new Played<>(c, CovererBody.LOOK));
        PROPS.put(FightMobs.COVERER.get(), CovererBody::prop);
        event.registerEntityRenderer(FightMobs.FROG_KING.get(), c -> new Played<>(c, FrogBody.LOOK));
        event.registerEntityRenderer(FightMobs.GLUTTON.get(), c -> new Played<>(c, GluttonBody.LOOK));
        event.registerEntityRenderer(FightMobs.LADON.get(), c -> new Played<>(c, LadonBody.LOOK));
        event.registerEntityRenderer(FightMobs.ATALANTA.get(), c -> new Played<>(c, RunnerBody.LOOK));
        PROPS.put(FightMobs.ATALANTA.get(), RunnerBody::prop);
        event.registerEntityRenderer(FightMobs.GENERAL.get(), c -> new Played<>(c, GeneralBody.LOOK));
        event.registerEntityRenderer(FightMobs.ARGUS.get(), c -> new Played<>(c, ArgusBody.LOOK));
        PROPS.put(FightMobs.ARGUS.get(), ArgusBody::prop);
        event.registerEntityRenderer(FightMobs.RED_RIDER.get(), c -> new Played<>(c, RiderBody.LOOK));
        event.registerEntityRenderer(FightMobs.TIDE_HUNTER.get(), HunterBody::new);
        PROPS.put(FightMobs.TIDE_HUNTER.get(), HunterBody::prop);
        event.registerEntityRenderer(FightMobs.WHITE_KNIGHT.get(), c -> new Played<>(c, KnightBody.LOOK));
        PROPS.put(FightMobs.WHITE_KNIGHT.get(), KnightBody::prop);
        event.registerEntityRenderer(FightMobs.EEL_MOTHER.get(), EelBody::new);
        PROPS.put(FightMobs.EEL_MOTHER.get(), EelBody::prop);
        event.registerEntityRenderer(FightMobs.MOON_MAN.get(), c -> new Played<>(c, MoonBody.LOOK));
        PROPS.put(FightMobs.MOON_MAN.get(), MoonBody::prop);
        event.registerEntityRenderer(FightMobs.MOLTEN_CALF.get(), c -> new Played<>(c, CalfBody.LOOK));
        PROPS.put(FightMobs.MOLTEN_CALF.get(), CalfBody::prop);
        event.registerEntityRenderer(FightMobs.CHASHMALIM.get(), c -> new Boss<>(c, 20, (e, s) -> {}, (r, s) -> {}));
        PROPS.put(FightMobs.CHASHMALIM.get(), ChashmalBody::prop);
        event.registerEntityRenderer(FightMobs.UNKINDNESS.get(), c -> new Boss<>(c, 20, (e, s) -> {}, (r, s) -> {}));
        event.registerEntityRenderer(FightMobs.CONCORDANCER.get(), c -> new Played<>(c, ConcordancerBody.LOOK));
        PROPS.put(FightMobs.CONCORDANCER.get(), ConcordancerBody::prop);
        event.registerEntityRenderer(FightMobs.WRESTLER.get(), c -> new Played<>(c, WrestlerBody.LOOK));
        PROPS.put(FightMobs.WRESTLER.get(), WrestlerBody::prop);
        event.registerEntityRenderer(FightMobs.AMANUENSIS.get(), c -> new Played<>(c, AmanuensisBody.LOOK));
        PROPS.put(FightMobs.AMANUENSIS.get(), AmanuensisBody::prop);
        event.registerEntityRenderer(FightMobs.LAMP_EATER.get(), c -> new Played<>(c, MothBody.LOOK));
        PROPS.put(FightMobs.LAMP_EATER.get(), MothBody::prop);
        event.registerEntityRenderer(FightMobs.SEPARATOR.get(), SeparatorBody::new);
        PROPS.put(FightMobs.SEPARATOR.get(), SeparatorBody::prop);
        event.registerEntityRenderer(FightMobs.LILITH.get(), LilithBody.Three::new);
        PROPS.put(FightMobs.LILITH.get(), LilithBody::prop);
        event.registerEntityRenderer(FightMobs.FACE_OF_THE_DEEP.get(), net.minecraft.client.renderer.entity.NoopRenderer::new);
        PROPS.put(FightMobs.FACE_OF_THE_DEEP.get(), FaceBody::prop);
        event.registerEntityRenderer(FightMobs.WATCHER.get(), c -> new Played<>(c, WatcherBody.LOOK));
        PROPS.put(FightMobs.WATCHER.get(), WatcherBody::prop);
        event.registerEntityRenderer(FightMobs.PROCESSION.get(), ProcessionBody::new);
        PROPS.put(FightMobs.PROCESSION.get(), ProcessionBody::prop);
        event.registerEntityRenderer(FightMobs.NAG.get(), c -> new Thing<>(c, PropState::new, PropState::read, PropState::draw));
        event.registerEntityRenderer(FightMobs.SEAT.get(), net.minecraft.client.renderer.entity.NoopRenderer::new);
        RingingShardRenderer.register(event);
        event.registerEntityRenderer(FightMobs.SEATED_CAST.get(), SeatedCastRenderer::new);
        event.registerEntityRenderer(FightMobs.LEAN_KINE.get(), c -> new Boss<>(c, 10, (e, s) -> {}, (r, s) -> {}));
        event.registerEntityRenderer(FightMobs.KINE.get(), c -> new Played<>(c, KineBody.LEAN));
        event.registerEntityRenderer(FightMobs.FAT_KINE.get(), KineBody.Fat::new);
        event.registerEntityRenderer(FightMobs.PROP.get(), c -> new Thing<>(c, PropState::new, PropState::read, PropState::draw));
        event.registerEntityRenderer(FightMobs.BOAR.get(), BoarRenderer.Small::new);
        event.registerEntityRenderer(FightMobs.BOAR_FLOWERS.get(), c -> new Thing<>(c, Growing::new, Growing::read, Growing::draw));
    }

    // ---- Bodies made of blocks ----

    /** Draws one boss. {@code dies} is how many ticks that takes. */
    static final class Boss<T extends Fight<?>> extends EntityRenderer<T, FightState> {
        private final BiConsumer<Rig, FightState> body;
        private final BiConsumer<T, FightState> reads;
        private final int dies;

        Boss(EntityRendererProvider.Context context, int dies, BiConsumer<T, FightState> reads, BiConsumer<Rig, FightState> body) {
            super(context);
            this.body = body;
            this.reads = reads;
            this.dies = dies;
        }

        @Override
        public FightState createRenderState() {
            return new FightState();
        }

        @Override
        protected AABB getBoundingBoxForCulling(T e, float partial) {
            return e.getBoundingBox().inflate(16);
        }

        @Override
        public void extractRenderState(T e, FightState s, float partial) {
            super.extractRenderState(e, s, partial);
            s.bodyRot = Mth.rotLerp(partial, e.yBodyRotO, e.yBodyRot);
            s.walkAnimationPos = e.walkAnimation.position(partial);
            s.walkAnimationSpeed = e.walkAnimation.speed(partial);
            s.hasRedOverlay = e.hurtTime > 0;
            s.read(e, partial, dies);
            reads.accept(e, s);
        }

        @Override
        public void submit(FightState s, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
            super.submit(s, pose, collector, camera);
            if (s.isInvisible) return;
            Rig rig = new Rig();
            body.accept(rig, s);
            pose.pushPose();
            pose.rotate(Axis.YP.rotationDegrees(-s.bodyRot));
            rig.submit(pose, collector, s.lightCoords, s.hasRedOverlay);
            pose.popPose();
        }
    }

    interface Reads<T, S> {
        void read(T e, S state, float partial);
    }

    /** Draws something that belongs to a fight and isn't alive. */
    static final class Thing<T extends Entity, S extends EntityRenderState> extends EntityRenderer<T, S> {
        private final Supplier<S> make;
        private final KeeperBody.@Nullable Ghost ghost;
        private final KineBody.@Nullable Door door;
        private final CovererBody.@Nullable Mounds mounds;
        private final FrogBody.@Nullable Small small;
        private final GeneralBody.@Nullable Pieces pieces;
        private final ArgusBody.@Nullable Herd herd;
        private final RiderBody.@Nullable Crows crows;
        private final KnightBody.@Nullable Mount mount;
        private final HunterBody.@Nullable Tail tail;
        private final EelBody.@Nullable Tail eel;
        private final MoonBody.@Nullable Dog dog;
        private final CalfBody.@Nullable Dancers dancers;
        private final AmanuensisBody.@Nullable Things written;
        private final ChashmalBody.@Nullable Knots knots;
        private final FlockBody.@Nullable Birds flock;
        private final LilithBody.@Nullable Owls owls;
        private final WatcherBody.@Nullable Water water;
        private final @Nullable Statues statues;
        private final HermitBody.@Nullable Bits bits;
        private final Reads<T, S> reads;
        private final BiConsumer<Rig, S> body;

        Thing(EntityRendererProvider.Context context, Supplier<S> make, Reads<T, S> reads, BiConsumer<Rig, S> body) {
            super(context);
            statues = make.get() instanceof PropState ? new Statues(context) : null;
            bits = statues == null ? null : new HermitBody.Bits(context);
            ghost = statues == null ? null : new KeeperBody.Ghost(context);
            door = statues == null ? null : new KineBody.Door(context);
            mounds = statues == null ? null : new CovererBody.Mounds(context);
            small = statues == null ? null : new FrogBody.Small(context);
            pieces = statues == null ? null : new GeneralBody.Pieces(context);
            herd = statues == null ? null : new ArgusBody.Herd(context);
            crows = statues == null ? null : new RiderBody.Crows(context);
            mount = statues == null ? null : new KnightBody.Mount(context);
            tail = statues == null ? null : new HunterBody.Tail(context);
            eel = statues == null ? null : new EelBody.Tail(context);
            dog = statues == null ? null : new MoonBody.Dog(context);
            dancers = statues == null ? null : new CalfBody.Dancers(context);
            written = statues == null ? null : new AmanuensisBody.Things(context);
            knots = statues == null ? null : new ChashmalBody.Knots(context);
            flock = statues == null ? null : new FlockBody.Birds(context);
            owls = statues == null ? null : new LilithBody.Owls(context);
            water = statues == null ? null : new WatcherBody.Water(context);
            this.make = make;
            this.reads = reads;
            this.body = body;
        }

        @Override
        public S createRenderState() {
            return make.get();
        }

        @Override
        protected AABB getBoundingBoxForCulling(T e, float partial) {
            // A thread goes up out of sight.
            if (e instanceof Prop p && p.kind().equals("skin")) return e.getBoundingBox().inflate(40, 6, 50);
            if (e instanceof Prop p && p.kind().equals("rises")) return e.getBoundingBox().inflate(80, 16, 80);
            if (e instanceof Prop p && BROAD.contains(p.kind())) return e.getBoundingBox().inflate(16, 4, 16);
            return e instanceof Prop p && FAR.contains(p.kind()) ? e.getBoundingBox().inflate(40).expandTowards(0, 40, 0) : e.getBoundingBox().inflate(8);
        }

        @Override
        public void extractRenderState(T e, S s, float partial) {
            super.extractRenderState(e, s, partial);
            reads.read(e, s, partial);
        }

        @Override
        public void submit(S s, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
            super.submit(s, pose, collector, camera);
            if (statues != null && s instanceof PropState p && (statues.draws(p, pose, collector) || owls.draws(p, pose, collector) || water.draws(p, pose, collector) || bits.draws(p, pose, collector) || door.draws(p, pose, collector) || mounds.draws(p, pose, collector) || small.draws(p, pose, collector) || pieces.draws(p, pose, collector) || herd.draws(p, pose, collector) || crows.draws(p, pose, collector) || mount.draws(p, pose, collector) || tail.draws(p, pose, collector) || eel.draws(p, pose, collector) || dog.draws(p, pose, collector) || dancers.draws(p, pose, collector) || written.draws(p, pose, collector) || flock.draws(p, pose, collector) || knots.draws(p, pose, collector, camera))) return;
            if (s instanceof PropState p && p.kind.equals("skin")) {
                FaceSkin.draw(p, pose, collector);
                return;
            }
            if (s instanceof PropState p && p.kind.equals("rises")) {
                FaceRise.draw(p, pose, collector);
                return;
            }
            if (ghost != null && s instanceof PropState p && p.owner == FightMobs.HORN_GATE.get()) ghost.draws(p, pose, collector);
            if (s instanceof PropState p) FeltBody.lights(p, pose, collector, camera);
            Rig rig = new Rig();
            body.accept(rig, s);
            rig.submit(pose, collector, s.lightCoords, false);
            if (s instanceof PropState p && p.kind.equals("camp")) ProcessionBody.glows(pose, collector, camera, p.age);
        }
    }

    /** Something in a boss's fight that can be used or struck. Each boss draws its own. */
    static final class PropState extends EntityRenderState {
        String kind = "";
        int state;
        float since, age, yaw, pitch, wide;
        boolean flying;
        @Nullable EntityType<?> owner;
        /** What's written on it, or null. */
        net.minecraft.network.chat.@Nullable Component name;
        /** Where its owner is from it, and what it's tied to, or null. */
        @Nullable Vec3 boss, tied, at;
        float bossYaw;
        /** Which of two it is, and whether its owner lies where it fell. */
        int count;
        boolean held;
        /** Its own, so that two of a kind needn't move together. */
        int seed;

        static void read(Prop e, PropState s, float partial) {
            s.kind = e.kind();
            s.seed = e.getId() * 7;
            s.state = e.state();
            s.name = e.getCustomName();
            s.since = e.tickCount - e.since + partial;
            s.age = e.tickCount + partial;
            s.wide = e.getBbWidth();
            s.yaw = e.getYRot(partial);
            s.pitch = e.getXRot(partial);
            s.flying = e.position().distanceToSqr(e.xo, e.yo, e.zo) > 0.01;
            var of = e.owner();
            s.owner = of == null ? null : of.getType();
            Vec3 at = s.at = e.getPosition(partial);
            s.boss = of == null ? null : of.getPosition(partial).subtract(at);
            s.bossYaw = of == null ? 0 : Mth.rotLerp(partial, of.yBodyRotO, of.yBodyRot);
            s.count = of == null || s.boss == null ? 1 : e.side();
            s.held = of != null && of.act().name().equals("HELD");
            Entity to = e.tied();
            s.tied = to == null ? null : to.getPosition(partial).subtract(at).add(0, to instanceof net.minecraft.world.entity.player.Player ? 1.1 : 0.2, 0);
        }

        static void draw(Rig r, PropState s) {
            r.turn(-s.yaw);
            BiConsumer<Rig, PropState> of = PROPS.get(s.owner);
            if (of != null) of.accept(r, s);
        }
    }

    /** What lies over more of the Face of the Deep than the rest do. */
    private static final java.util.Set<String> BROAD = java.util.Set.of("lips");
    private static final java.util.Set<String> FAR = java.util.Set.of("image", "column", "breath", "thread", "shaft", "beam", "ghost", "worm", "eye", "star", "house", "wall", "bar", "rift", "seam", "wedge", "mill", "figure", "page", "case", "words", "tome", "fallen");
    private static final Map<EntityType<?>, BiConsumer<Rig, PropState>> PROPS = new HashMap<>();

    /** The Boar's flowers and its bramble. */
    static final class Growing extends EntityRenderState {
        boolean bramble;
        float charred, yaw, up;
        int seed;

        static void read(BoarFlowers e, Growing s, float partial) {
            s.bramble = e.bramble();
            s.charred = e.charred();
            s.yaw = e.getYRot();
            s.seed = e.getId();
            s.up = Math.min(1, (e.tickCount + partial) / 12);
        }

        static void draw(Rig r, Growing s) {
            int shade = (int) (255 * (1 - 0.75f * Mth.clamp(s.charred, 0, 1)));
            r.tint(0xFF000000 | shade << 16 | shade << 8 | shade).turn(-s.yaw).size(1, s.up, 1);
            if (s.bramble) {
                java.util.Random at = new java.util.Random(s.seed * 7919L);
                for (int k = 0; k < 9; k++) r.push().move(at.nextDouble() * 4.4 - 2.2, -0.1, at.nextDouble() * 4.6 - 2.3).turn(at.nextInt(180)).lean(at.nextInt(50) - 25).sheet("dead_bush", 1.3, 1.1).pop();
                return;
            }
            flowers(r, s.seed);
        }

        static void flowers(Rig r, int seed) {
            java.util.Random at = new java.util.Random(seed * 7919L);
            for (int k = 0; k < 15; k++) {
                r.push().move(k % 4 * 0.85 - 1.3 + at.nextDouble() * 0.4, 0, k / 4 * 0.85 - 1.3 + at.nextDouble() * 0.4).turn(at.nextInt(180));
                String of = k % 5 == 0 ? "oxeye_daisy" : "white_tulip";
                r.sheet(of, 1, 1).turn(90).sheet(of, 1, 1).pop();
            }
        }
    }
}
