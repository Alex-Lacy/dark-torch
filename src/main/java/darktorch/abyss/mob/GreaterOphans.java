package darktorch.abyss.mob;

import com.mojang.serialization.Codec;
import darktorch.DarkTorchMod;
import darktorch.abyss.AbyssBlocks;
import darktorch.abyss.OphanNest;
import darktorch.abyss.WheelEyeBlock;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.ProjectileImpactEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.level.block.BreakBlockEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * The Greater Ophan's part of the world: hurting its Warding Eyes by blow or arrow, keeping its wheel whole while it is
 * awake, and nesting it again 3 real days after it dies, with the wheel's eyes opening with it.
 */
public final class GreaterOphans {
    private GreaterOphans() {}

    /** It nests again after 3 real days. */
    public static final long NEST_AGAIN_MS = 3L * 24 * 60 * 60 * 1000;

    static void register(IEventBus bus) {
        bus.addListener(GreaterOphans::struck);
        bus.addListener(GreaterOphans::shot);
        bus.addListener(GreaterOphans::broken);
        bus.addListener(GreaterOphans::placed);
        bus.addListener(GreaterOphans::tick);
    }

    /** The Greater Ophanim whose nests reach a place. */
    public static List<GreaterOphan> near(Level level, BlockPos pos) {
        return level.getEntitiesOfClass(GreaterOphan.class, new AABB(pos).inflate(64), o -> o.isAlive() && o.guards(pos));
    }

    private static GreaterOphan warding(Level level, BlockPos pos) {
        for (GreaterOphan o : level.getEntitiesOfClass(GreaterOphan.class, new AABB(pos).inflate(48), GreaterOphan::isAlive))
            if (o.wardAt(pos) != null) return o;
        return null;
    }

    /** A blow on a Warding Eye: a sword's worth, as it would land on a mob. */
    private static void struck(PlayerInteractEvent.LeftClickBlock event) {
        if (!(event.getLevel() instanceof ServerLevel level) || event.getAction() != PlayerInteractEvent.LeftClickBlock.Action.START) return;
        GreaterOphan o = warding(level, event.getPos());
        if (o == null) return;
        Player p = event.getEntity();
        float charge = p.getAttackStrengthScale(0.5f);
        float amount = (float) p.getAttributeValue(Attributes.ATTACK_DAMAGE) * (0.2f + charge * charge * 0.8f);
        p.resetAttackStrengthTicker();
        o.hurtWard(level, event.getPos(), p.getEyePosition(), amount);
        event.setCanceled(true);
    }

    /** An arrow on a Warding Eye, by how hard it was going. Eyes can't be hurt from more than 32 blocks. */
    private static void shot(ProjectileImpactEvent event) {
        Projectile ball = event.getProjectile();
        if (!(ball.level() instanceof ServerLevel level) || !(event.getRayTraceResult() instanceof BlockHitResult hit)) return;
        GreaterOphan o = warding(level, hit.getBlockPos());
        if (o == null) return;
        Vec3 from = ball.getOwner() != null ? ball.getOwner().getEyePosition() : ball.position();
        float amount = ball instanceof AbstractArrow ? (float) Math.ceil(ball.getDeltaMovement().length() * 2) : 4;
        o.hurtWard(level, hit.getBlockPos(), from, amount);
    }

    /** The band's own blocks can't be broken while it is awake, and its lid and chest not while it lives. */
    private static void broken(BreakBlockEvent event) {
        if (!(event.getLevel() instanceof ServerLevel level)) return;
        BlockState s = event.getState();
        for (GreaterOphan o : near(level, event.getPos())) {
            boolean wheel = s.is(AbyssBlocks.WHEELWORK.get()) || s.is(AbyssBlocks.WHEEL_EYE.get());
            boolean shut = event.getPos().equals(o.lid()) || event.getPos().equals(o.home());
            if (shut || wheel && !o.asleep()) {
                event.setCanceled(true);
                return;
            }
        }
    }

    /** Blocks a player puts on the wheel while it is awake burn away after 4 s. */
    private static void placed(BlockEvent.EntityPlaceEvent event) {
        if (!(event.getLevel() instanceof ServerLevel level) || !(event.getEntity() instanceof Player)) return;
        for (GreaterOphan o : near(level, event.getPos())) o.placedOnWheel(event.getPos(), level.getGameTime());
    }

    // ---- Dying, and nesting again ----

    /** Its death: the lid opens, the wheel's eyes shut, and the nest is remembered so it can come back. */
    static void died(ServerLevel level, GreaterOphan o) {
        List<BlockPos> shut = o.shutTheWheel(level);
        CompoundTag t = new CompoundTag();
        t.putString("Level", level.dimension().identifier().toString());
        t.putLong("Home", o.home().asLong());
        t.putDouble("MiddleX", o.wheelMiddle().x);
        t.putDouble("MiddleY", o.wheelMiddle().y);
        t.putDouble("MiddleZ", o.wheelMiddle().z);
        t.putDouble("NormalX", o.normal().x);
        t.putDouble("NormalY", o.normal().y);
        t.putDouble("NormalZ", o.normal().z);
        t.putDouble("Radius", o.radius());
        t.putLongArray("Spots", o.spots().stream().mapToLong(BlockPos::asLong).toArray());
        t.putLongArray("Eyes", shut.stream().mapToLong(BlockPos::asLong).toArray());
        t.putInt("Pair", o.pair());
        t.putLong("Back", System.currentTimeMillis() + NEST_AGAIN_MS);
        Nests.of(level.getServer()).add(t);
    }

    private static void tick(ServerTickEvent.Post event) {
        MinecraftServer server = event.getServer();
        if (server.getTickCount() % 200 != 0) return;
        Nests nests = Nests.of(server);
        if (nests.list.isEmpty()) return;
        long now = System.currentTimeMillis();
        nests.list.removeIf(t -> t.getLongOr("Back", 0) <= now && nestAgain(server, t));
        nests.setDirty();
    }

    /** Nests it again, if its hub is loaded. */
    static boolean nestAgain(MinecraftServer server, CompoundTag t) {
        ServerLevel level = server.getLevel(ResourceKey.create(Registries.DIMENSION, Identifier.parse(t.getStringOr("Level", "minecraft:overworld"))));
        if (level == null) return true;
        BlockPos home = BlockPos.of(t.getLongOr("Home", 0));
        if (!level.isLoaded(home)) return false;
        GreaterOphan o = ChokmahMobs.GREATER_OPHAN.get().create(level, EntitySpawnReason.EVENT);
        if (o == null) return false;
        List<BlockPos> spots = new ArrayList<>();
        for (long l : t.getLongArray("Spots").orElse(new long[0])) spots.add(BlockPos.of(l));
        o.nest(home, new Vec3(t.getDoubleOr("MiddleX", 0), t.getDoubleOr("MiddleY", 0), t.getDoubleOr("MiddleZ", 0)),
                new Vec3(t.getDoubleOr("NormalX", 0), t.getDoubleOr("NormalY", 1), t.getDoubleOr("NormalZ", 0)), t.getDoubleOr("Radius", 30), spots, t.getIntOr("Pair", 0));
        o.setPos(Vec3.atBottomCenterOf(home).add(0, GreaterOphan.HOVER, 0));
        level.addFreshEntity(o);
        // The wheel's eyes open with it, and the lid closes over the chest again.
        for (long l : t.getLongArray("Eyes").orElse(new long[0])) {
            BlockPos p = BlockPos.of(l);
            BlockState s = level.getBlockState(p);
            if (s.is(AbyssBlocks.WHEEL_EYE.get()) && !spots.contains(p)) level.setBlock(p, s.setValue(WheelEyeBlock.OPEN, true), 2);
        }
        if (level.getBlockState(home.above()).isAir()) level.setBlock(home.above(), OphanNest.lid(), 3);
        return true;
    }

    /** Dead nests, waiting to be nested again. */
    static final class Nests extends SavedData {
        private static final Codec<Nests> CODEC = CompoundTag.CODEC.listOf().xmap(Nests::new, n -> n.list);
        static final SavedDataType<Nests> TYPE = new SavedDataType<>(DarkTorchMod.id("ophan_nests"), () -> new Nests(List.of()), CODEC);

        final List<CompoundTag> list;

        private Nests(List<CompoundTag> list) {
            this.list = new ArrayList<>(list);
        }

        static Nests of(MinecraftServer server) {
            return server.getDataStorage().computeIfAbsent(TYPE);
        }

        void add(CompoundTag t) {
            list.add(t);
            setDirty();
        }
    }

    /** For tests: nests every waiting Ophan whose time has come, or all of them. */
    public static int nestNow(MinecraftServer server, boolean all) {
        Nests nests = Nests.of(server);
        int before = nests.list.size();
        long now = System.currentTimeMillis();
        nests.list.removeIf(t -> (all || t.getLongOr("Back", 0) <= now) && nestAgain(server, t));
        nests.setDirty();
        return before - nests.list.size();
    }

    /** For tests: forgets every dead nest. */
    public static void forget(MinecraftServer server) {
        Nests.of(server).list.clear();
    }

}
