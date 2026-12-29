package darktorch.relic;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.TntBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * The Unspent Charge (relics/build-entries/16-first-builds-2026-12-27.md; a first build, for AL's review): TNT bound in iron. It's lit
 * and goes off as TNT does, and 60 seconds later it's back: in its owner's pack if they're online and within 64 blocks, otherwise
 * dropped where it went off. It breaks nothing where its owner may not break blocks, and harms no player its owner may not. Other
 * explosions neither break it nor light it.
 */
public final class UnspentCharge extends TntBlock implements EntityBlock {
    public static final int BACK = 20 * 60;
    public static final double COMES = 64;

    public UnspentCharge(Properties properties) {
        super(properties);
    }

    // ---- Whose it is ----

    public static final class Owned extends BlockEntity {
        @Nullable UUID owner;

        public Owned(BlockPos pos, BlockState state) {
            super(Relics.UNSPENT_CHARGE_OWNED.get(), pos, state);
        }

        @Override
        protected void saveAdditional(ValueOutput out) {
            super.saveAdditional(out);
            if (owner != null) out.store("owner", UUIDUtil.CODEC, owner);
        }

        @Override
        protected void loadAdditional(ValueInput in) {
            super.loadAdditional(in);
            owner = in.read("owner", UUIDUtil.CODEC).orElse(null);
        }
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new Owned(pos, state);
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity by, ItemStack stack) {
        super.setPlacedBy(level, pos, state, by, stack);
        if (by instanceof Player p && level.getBlockEntity(pos) instanceof Owned o) {
            o.owner = p.getUUID();
            o.setChanged();
        }
    }

    public static @Nullable UUID owner(BlockGetter level, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof Owned o ? o.owner : null;
    }

    // ---- Lit, gone off, and back ----

    private record Lit(@Nullable UUID owner) {}
    /** On the primed TNT itself, so that it is still a charge, and still its owner's, after the world is saved and opened again. */
    static final String CHARGE = "darktorch_unspent_charge";

    @Override
    public boolean onCaughtFire(BlockState state, Level world, BlockPos pos, net.minecraft.core.@Nullable Direction face, @Nullable LivingEntity igniter, ItemStack ignitionItem) {
        return light(world, pos, state, igniter) != null;
    }

    /** It's lit: TNT that remembers whose it was. */
    public static @Nullable PrimedTnt light(Level world, BlockPos pos, BlockState state, @Nullable LivingEntity igniter) {
        if (!(world instanceof ServerLevel level) || !level.getGameRules().get(GameRules.TNT_EXPLODES)) return null;
        PrimedTnt tnt = new PrimedTnt(level, pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, igniter);
        tnt.setBlockState(state);
        UUID owner = owner(level, pos);
        tnt.getPersistentData().putString(CHARGE, owner == null ? "" : owner.toString());
        level.addFreshEntity(tnt);
        level.playSound(null, tnt.getX(), tnt.getY(), tnt.getZ(), SoundEvents.TNT_PRIMED, SoundSource.BLOCKS, 1, 0.8f);
        return tnt;
    }

    /** Other blasts don't light it. */
    @Override
    public void wasExploded(ServerLevel level, BlockPos pos, net.minecraft.world.level.Explosion explosion) {}

    /** Whether something is a lit charge, from what it carries: so still one after the world is opened again. */
    public static boolean isCharge(net.minecraft.world.entity.@Nullable Entity e) {
        return lit(e) != null;
    }

    static @Nullable Lit lit(net.minecraft.world.entity.@Nullable Entity e) {
        if (!(e instanceof PrimedTnt t) || !t.getPersistentData().contains(CHARGE)) return null;
        String owner = t.getPersistentData().getStringOr(CHARGE, "");
        try {
            return new Lit(owner.isEmpty() ? null : UUID.fromString(owner));
        } catch (IllegalArgumentException bad) {
            return new Lit(null);
        }
    }

    /** A lit charge that's gone without going off (into the void, say) is owed back as if it had. One whose fuse has run out is about to go off, and is owed then. */
    public static void left(net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent event) {
        if (!(event.getLevel() instanceof ServerLevel level) || !(event.getEntity() instanceof PrimedTnt t) || t.getFuse() <= 0) return;
        var why = t.getRemovalReason();
        if (why == null || !why.shouldDestroy()) return;
        Lit lit = lit(t);
        if (lit != null) gone(level, t.getUUID(), lit.owner, t.position());
    }

    static void detonate(net.neoforged.neoforge.event.level.ExplosionEvent.Detonate event) {
        if (!(event.getLevel() instanceof ServerLevel level)) return;
        var source = event.getExplosion().getDirectSourceEntity();
        Lit lit = lit(source);
        if (lit == null) return;
        ServerPlayer owner = lit.owner == null ? null : level.getServer().getPlayerList().getPlayer(lit.owner);
        // It breaks no block its owner may not break, each asked for itself: one set off by a claim's edge leaves the claim whole.
        if (owner == null || owner.level() != level) event.getAffectedBlocks().clear();
        else event.getAffectedBlocks().removeIf(at -> !mayBreak(level, owner, at));
        event.getAffectedEntities().removeIf(e -> e instanceof Player other && other != owner && (owner == null || !owner.canHarmPlayer(other)));
        gone(level, source.getUUID(), lit.owner, event.getExplosion().center());
    }

    static boolean mayBreak(ServerLevel level, ServerPlayer owner, BlockPos at) {
        if (!level.mayInteract(owner, at)) return false;
        var asked = new net.neoforged.neoforge.event.level.block.BreakBlockEvent(level, at, level.getBlockState(at), owner);
        return !net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(asked).isCanceled();
    }

    /** Its blast hurts no player its owner may not hurt. */
    static void hurt(net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent event) {
        if (!(event.getEntity() instanceof Player other) || !(other.level() instanceof ServerLevel level)) return;
        Lit lit = lit(event.getSource().getDirectEntity());
        if (lit == null || other.getUUID().equals(lit.owner)) return;
        ServerPlayer owner = lit.owner == null ? null : level.getServer().getPlayerList().getPlayer(lit.owner);
        if (owner == null || !owner.canHarmPlayer(other)) event.setCanceled(true);
    }

    /** It went off: in 60 seconds it's back. Kept with the world, so that a server killed before then still owes it. */
    public static void gone(ServerLevel level, UUID tnt, @Nullable UUID owner, Vec3 at) {
        RelicMemory.of(level.getServer()).owe(new RelicMemory.Charge(java.util.Optional.ofNullable(owner), level.dimension(), at, level.getGameTime() + BACK));
    }

    static void tick(net.neoforged.neoforge.event.tick.ServerTickEvent.Post event) {
        if (event.getServer().getTickCount() % 10 != 0 || RelicMemory.of(event.getServer()).charges.isEmpty()) return;
        back(event.getServer(), false);
    }

    /** Hands back what's due; {@code all}: everything, due or not, as the server stops. */
    public static void back(MinecraftServer server, boolean all) {
        RelicMemory memory = RelicMemory.of(server);
        for (Iterator<RelicMemory.Charge> it = memory.charges.iterator(); it.hasNext(); ) {
            RelicMemory.Charge o = it.next();
            ServerLevel level = server.getLevel(o.where());
            if (level == null) {
                it.remove();
                memory.setDirty();
                continue;
            }
            if (!all && level.getGameTime() < o.due()) continue;
            ServerPlayer owner = o.owner().map(u -> server.getPlayerList().getPlayer(u)).orElse(null);
            // Not into a dead body's pack: it waits for them to be up again, unless it can be dropped where it went off.
            if (owner != null && !owner.isAlive()) owner = null;
            ItemStack charge = new ItemStack(Relics.UNSPENT_CHARGE.get());
            Vec3 at = o.at();
            if (owner != null && owner.level() == level && owner.position().distanceTo(at) <= COMES) {
                handBack(owner, charge);
            } else if (level.isLoaded(BlockPos.containing(at))) {
                level.addFreshEntity(new ItemEntity(level, at.x, at.y, at.z, charge));
                heard(level, at);
            } else if (owner != null) {
                // Where it went off isn't there to drop into: it goes to its owner, wherever they are.
                handBack(owner, charge);
            } else if (all) {
                // The server is stopping with nobody to give it to: the place is loaded to drop it there, and saved with it.
                BlockPos pos = BlockPos.containing(at);
                level.getChunk(pos.getX() >> 4, pos.getZ() >> 4);
                level.addFreshEntity(new ItemEntity(level, at.x, at.y, at.z, charge));
            } else continue;
            it.remove();
            memory.setDirty();
        }
    }

    /** Back in its owner's pack, and they're told: a clank, a hiss and a line over the hotbar (Relics, from the cold play: it was easy to miss). */
    private static void handBack(ServerPlayer owner, ItemStack charge) {
        if (!owner.getInventory().add(charge)) owner.spawnAtLocation(owner.level(), charge);
        heard(owner.level(), owner.position());
        owner.level().playSound(null, owner.blockPosition(), SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.6f, 0.6f);
        owner.sendOverlayMessage(net.minecraft.network.chat.Component.translatable("item.darktorch.unspent_charge.back"));
    }

    /** An iron clank and a short fuse hiss, where it comes back. */
    private static void heard(ServerLevel level, Vec3 at) {
        level.playSound(null, at.x, at.y, at.z, SoundEvents.CHAIN_PLACE, SoundSource.BLOCKS, 1, 0.7f);
        level.playSound(null, at.x, at.y, at.z, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.3f, 1.6f);
    }

    static void stopping(net.neoforged.neoforge.event.server.ServerStoppingEvent event) {
        back(event.getServer(), true);
    }

    /** For tests. */
    public static int owed(MinecraftServer server) {
        return RelicMemory.of(server).owed();
    }
}
