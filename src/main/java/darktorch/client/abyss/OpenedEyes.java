package darktorch.client.abyss;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import darktorch.DarkTorchMod;
import darktorch.abyss.AbyssBlocks;
import darktorch.abyss.Eden;
import darktorch.abyss.PetardBlock;
import darktorch.abyss.mob.NetzachMobs;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BasePressurePlateBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.InfestedBlock;
import net.minecraft.world.level.block.TrappedChestBlock;
import net.minecraft.world.level.block.TripWireBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.event.SubmitCustomGeometryEvent;
import net.neoforged.neoforge.client.model.DelegateBlockStateModel;
import net.neoforged.neoforge.client.renderstate.RegisterRenderStateModifiersEvent;

/**
 * What whoever ate of the Tree of Knowledge sees: Doubts worn thin, whatever is after them through any wall, how much life is left in things, a line
 * round every trap and everything false, the eyes of whatever is passing for a hedge, and the shape of whatever is invisible.
 */
@EventBusSubscriber(modid = DarkTorchMod.MODID, value = Dist.CLIENT)
public final class OpenedEyes {
    private OpenedEyes() {}

    /** Which tree the player had eaten of when the chunks were last drawn: 0, 1 Knowledge, 2 Life. */
    private static volatile int drawn;
    private static final double SEES = 24;
    /** How far off a trap or a false thing is marked, and how often the client looks round for them, in ticks. */
    private static final int MARKS = 20, LOOKS = 10;
    /** What's marked near the player just now. */
    private static List<BlockPos> marked = List.of();

    /** A block that isn't what it seems, or does more than it shows. */
    public static boolean marks(BlockState s) {
        Block b = s.getBlock();
        return b == AbyssBlocks.MAIDEN.get() || b == AbyssBlocks.CRUCIBLE_PLATE.get() || b == AbyssBlocks.FOOLS_GOLD_ORE.get() || b == AbyssBlocks.PETARD.get() && s.getValue(PetardBlock.LIVE)
                || b instanceof TrappedChestBlock || b instanceof BasePressurePlateBlock || b instanceof TripWireBlock || b instanceof InfestedBlock;
    }

    /** Every block of one sort within so far of a place. */
    static List<BlockPos> look(Level level, BlockPos from, int far, java.util.function.Predicate<BlockState> what) {
        List<BlockPos> found = new ArrayList<>();
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        BlockPos a = from.offset(-far, -far, -far), b = from.offset(far, far, far);
        for (int cx = a.getX() >> 4; cx <= b.getX() >> 4; cx++) for (int cz = a.getZ() >> 4; cz <= b.getZ() >> 4; cz++) {
            LevelChunk chunk = level.getChunkSource().getChunkNow(cx, cz);
            if (chunk == null) continue;
            for (int sy = Math.max(a.getY() >> 4, level.getMinSectionY()); sy <= Math.min(b.getY() >> 4, level.getMaxSectionY()); sy++) {
                LevelChunkSection section = chunk.getSection(level.getSectionIndexFromSectionY(sy));
                if (section.hasOnlyAir() || !section.maybeHas(what)) continue;
                for (int k = 0; k < 4096; k++) {
                    if (!what.test(section.getBlockState(k & 15, k >> 8, k >> 4 & 15))) continue;
                    p.set((cx << 4) + (k & 15), (sy << 4) + (k >> 8), (cz << 4) + (k >> 4 & 15));
                    if (p.closerThan(from, far)) found.add(p.immutable());
                }
            }
        }
        return found;
    }

    @SubscribeEvent
    public static void tick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        int now = Eden.ate(mc.player, Eden.Tree.KNOWLEDGE) ? 1 : Eden.ate(mc.player, Eden.Tree.LIFE) ? 2 : 0;
        if (now == 1 && mc.level != null && mc.player.tickCount % LOOKS == 0) marked = look(mc.level, mc.player.blockPosition(), MARKS, OpenedEyes::marks);
        if (now == drawn) return;
        marked = List.of();
        drawn = now;
        if (now != 1) Eden.hunters = java.util.Set.of();
        if (mc.level != null) mc.levelExtractor.allChanged();
    }

    /** One block in five of a Doubt is drawn, so that it's a cloud of itself. */
    @SubscribeEvent
    public static void models(ModelEvent.ModifyBakingResult event) {
        event.getBakingResult().blockStateModels().replaceAll((state, model) -> {
            Block b = state.getBlock();
            String id = BuiltInRegistries.BLOCK.getKey(b).getNamespace().equals(DarkTorchMod.MODID) ? BuiltInRegistries.BLOCK.getKey(b).getPath() : "";
            // The other tree is a Doubt to whoever ate of this one, and looks it to those who know.
            boolean life = b == AbyssBlocks.LIFE_WOOD.get() || b == AbyssBlocks.LIFE_LEAVES.get() || b == AbyssBlocks.LIFE_FRUIT.get();
            BlockStateModel seen = id.startsWith("doubt_") || life ? new Thin(model) : model;
            return HangingFruit.hangs(state) ? new HangingFruit.Hung(seen) : seen;
        });
    }

    private static final class Thin extends DelegateBlockStateModel {
        Thin(BlockStateModel of) {
            super(of);
        }

        @Override
        public void collectParts(BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random, List<BlockStateModelPart> parts) {
            if (drawn == 1 && (pos.getX() * 73428767 ^ pos.getY() * 912931 ^ pos.getZ() * 42317861) * 0x9E3779B9 >>> 28 > 2) return;
            super.collectParts(level, pos, state, random, parts);
        }
    }

    @SubscribeEvent
    public static void outlines(RegisterRenderStateModifiersEvent event) {
        event.registerEntityModifier(new com.google.common.reflect.TypeToken<net.minecraft.client.renderer.entity.LivingEntityRenderer<? extends LivingEntity, LivingEntityRenderState, ?>>() {}, OpenedEyes::outline);
    }

    private static void outline(LivingEntity e, LivingEntityRenderState state) {
        if (drawn == 1 && Eden.hunters.contains(e.getId())) state.outlineColor = 0xFFE8ECFF;
        // Drawn half there, as your own side sees its own.
        if (drawn == 1) state.isInvisibleToPlayer = false;
    }

    /** A line over everything alive: how much of it is left. */
    @SubscribeEvent
    public static void draw(SubmitCustomGeometryEvent event) {
        Minecraft mc = Minecraft.getInstance();
        if (drawn != 1 || mc.player == null || mc.gui.hud.isHidden()) return;
        Vec3 cam = event.getLevelRenderState().cameraRenderState.pos;
        float part = mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        List<LivingEntity> near = mc.level.getEntitiesOfClass(LivingEntity.class, new AABB(cam, cam).inflate(SEES), e -> e != mc.player && e.isAlive() && !(e instanceof ArmorStand) && mc.player.hasLineOfSight(e));
        marks(event, mc.level, cam, part);
        near.removeIf(e -> e instanceof NetzachMobs.Mimic m && !m.awake());
        if (near.isEmpty()) return;
        event.getSubmitNodeCollector().submitCustomGeometry(event.getPoseStack(), AbyssSky.CLOUD, (pose, out) -> {
            for (LivingEntity e : near) {
                Vec3 at = e.getPosition(part).add(0, e.getBbHeight() + 0.35, 0).subtract(cam);
                float left = Math.clamp(e.getHealth() / e.getMaxHealth(), 0, 1);
                double wide = Math.clamp(e.getBbWidth() * 0.6, 0.35, 1.6);
                bar(pose, out, at, -wide, wide, 0.045, 0.01, 0x10, 0x10, 0x16, 0.7f);
                bar(pose, out, at, -wide, -wide + 2 * wide * left, 0.028, 0, 0xE4, 0xE8, 0xF6, 0.95f);
            }
        });
    }

    /** Which corners of a box its twelve edges join. The bits of a corner are which side of the box it's on. */
    private static final int[][] EDGES = {{0, 1}, {2, 3}, {4, 5}, {6, 7}, {0, 2}, {1, 3}, {4, 6}, {5, 7}, {0, 4}, {1, 5}, {2, 6}, {3, 7}};

    /** A pale line round every trap and false thing, and eyes in every hedge that has them. */
    private static void marks(SubmitCustomGeometryEvent event, Level level, Vec3 cam, float part) {
        List<NetzachMobs.Mimic> hiding = level.getEntitiesOfClass(NetzachMobs.Mimic.class, new AABB(cam, cam).inflate(SEES), m -> m.isAlive() && !m.awake());
        List<BlockPos> blocks = marked;
        if (blocks.isEmpty() && hiding.isEmpty()) return;
        double beat = (level.getGameTime() + part) / 20.0;
        event.getSubmitNodeCollector().submitCustomGeometry(event.getPoseStack(), AbyssSky.CLOUD, (pose, out) -> {
            for (BlockPos p : blocks) {
                VoxelShape shape = level.getBlockState(p).getShape(level, p);
                if (shape.isEmpty()) continue;
                float a = (float) Math.clamp((MARKS - Math.sqrt(p.distToCenterSqr(cam.x, cam.y, cam.z))) / 4, 0, 1) * (0.75f + 0.2f * (float) Math.sin(beat * 2));
                box(pose, out, shape.bounds().inflate(0.012).move(p).move(cam.scale(-1)), a);
            }
            for (NetzachMobs.Mimic m : hiding) {
                // On whichever face is nearest you, and shut now and then.
                Vec3 mid = m.getPosition(part).add(0, m.getBbHeight() * 0.62, 0), to = cam.subtract(mid);
                boolean x = Math.abs(to.x) > Math.abs(to.z);
                double off = m.getBbWidth() / 2 + 0.08, sx = x ? Math.signum(to.x) : 0, sz = x ? 0 : Math.signum(to.z);
                double open = Math.clamp(Math.abs((beat + m.getId() * 0.7) % 5 - 0.15) / 0.15, 0.08, 1);
                double[] u = {-sz, 0, sx}, w = {0, 1, 0};
                for (int e = -1; e <= 1; e += 2) {
                    double cx = mid.x + sx * off + u[0] * e * 0.42 - cam.x, cy = mid.y - cam.y, cz = mid.z + sz * off + u[2] * e * 0.42 - cam.z;
                    eye(pose, out, cx, cy, cz, u, w, 0.24, 0.13 * open, 0xE8, 0xEC, 0xFF);
                    eye(pose, out, cx + sx * 0.01, cy, cz + sz * 0.01, u, w, 0.05, 0.12 * open, 0x10, 0x10, 0x16);
                }
            }
        });
    }

    /** A pointed oval, from both sides. */
    private static void eye(PoseStack.Pose pose, VertexConsumer out, double x, double y, double z, double[] u, double[] w, double wide, double high, int r, int g, int b) {
        double[][] c = {{-wide, 0}, {0, -high}, {wide, 0}, {0, high}};
        for (int k = 0; k < 8; k++) {
            double[] at = c[k < 4 ? k : 7 - k];
            AbyssSky.point(pose, out, x, y, z, u, w, at[0], at[1], r, g, b, 0.95f);
        }
    }

    private static void box(PoseStack.Pose pose, VertexConsumer out, AABB in, float a) {
        double[][] corner = new double[8][];
        for (int k = 0; k < 8; k++) corner[k] = new double[] {(k & 1) == 0 ? in.minX : in.maxX, (k & 2) == 0 ? in.minY : in.maxY, (k & 4) == 0 ? in.minZ : in.maxZ};
        for (int[] edge : EDGES) {
            double[] f = corner[edge[0]], t = corner[edge[1]], along = {t[0] - f[0], t[1] - f[1], t[2] - f[2]};
            // Turned to face you, and no thinner than a line however far off.
            double[] side = AbyssSky.cross(along, new double[] {f[0] + along[0] / 2, f[1] + along[1] / 2, f[2] + along[2] / 2});
            double length = Math.sqrt(side[0] * side[0] + side[1] * side[1] + side[2] * side[2]) + 1e-9;
            double thick = 0.008 + 0.0011 * Math.sqrt(f[0] * f[0] + f[1] * f[1] + f[2] * f[2]);
            for (int k = 0; k < 3; k++) side[k] *= thick / length;
            for (int k = 0; k < 4; k++) {
                double[] at = k == 0 || k == 3 ? f : t;
                double s = k < 2 ? -1 : 1;
                AbyssSky.vertex(pose, out, at[0] + side[0] * s, at[1] + side[1] * s, at[2] + side[2] * s, 0xE8, 0xEC, 0xFF, a);
            }
        }
    }

    private static void bar(PoseStack.Pose pose, VertexConsumer out, Vec3 at, double from, double to, double high, double back, int r, int g, int b, float a) {
        double d = at.length() + 1e-6;
        double[] n = {at.x / d, at.y / d, at.z / d}, u = AbyssSky.side(n), w = AbyssSky.cross(n, u);
        for (double[] c : new double[][] {{from, -high}, {to, -high}, {to, high}, {from, high}})
            AbyssSky.point(pose, out, at.x + n[0] * back, at.y + n[1] * back, at.z + n[2] * back, u, w, c[0], c[1], r, g, b, a);
    }
}
