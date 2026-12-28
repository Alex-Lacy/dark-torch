package darktorch.relic;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import org.jspecify.annotations.Nullable;

/**
 * The Kept Heart (abyss-relics.md 27.6): Briah, placed. Set it down and it takes one of your hearts. It drinks a tenth
 * of the health of everything that dies within 16 blocks, up to 20 hearts. While you are near it (the same floor in the
 * Abyss; within 256 blocks elsewhere) a blow that would kill you is paid from it, leaving you on one heart, if it holds
 * enough. Anyone can break the cage; broken while bound, all it holds lands on you as harm. Break it yourself to take
 * your heart back.
 *
 * <p>PROVISIONAL numbers, not yet confirmed by AL or Balance: 16 blocks, a tenth, 20 hearts, 256 blocks, 24-block beat.
 */
public final class KeptHeartBlock extends BaseEntityBlock {
    public static final int DRINK = 16, MOST = 40, FAR = 256;
    static final Identifier GIVEN = darktorch.DarkTorchMod.id("kept_heart");
    private static final VoxelShape SHAPE = Block.box(3, 0, 3, 13, 11, 13);

    /** Where each owner's heart is, while it's loaded. */
    private static final Map<UUID, GlobalPos> KEPT = new ConcurrentHashMap<>();

    /** How full it is, in fifths, for its look: 0 empty to 4 nearly full or full. */
    public static final net.minecraft.world.level.block.state.properties.IntegerProperty FULL = net.minecraft.world.level.block.state.properties.IntegerProperty.create("full", 0, 4);

    KeptHeartBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FULL, 0));
    }

    @Override
    protected void createBlockStateDefinition(net.minecraft.world.level.block.state.StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FULL);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new Cage(pos, state);
    }

    @Override
    public <T extends BlockEntity> @Nullable BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide() ? null : createTickerHelper(type, Relics.KEPT_HEART_CAGE.get(), (l, pos, s, cage) -> cage.beat((ServerLevel) l, pos));
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity by, ItemStack stack) {
        super.setPlacedBy(level, pos, state, by, stack);
        if (by instanceof ServerPlayer p && level.getBlockEntity(pos) instanceof Cage cage) cage.bind(p);
    }

    @Override
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        if (level.getBlockEntity(pos) instanceof Cage cage && level instanceof ServerLevel server) cage.broken(server, player);
        return super.playerWillDestroy(level, pos, state, player);
    }

    /** Whether this player has a heart kept somewhere, for tests. */
    public static boolean keeps(Player p) {
        return KEPT.containsKey(p.getUUID());
    }

    static void forget(MinecraftServer server, UUID owner) {
        KEPT.remove(owner);
        ServerPlayer p = server.getPlayerList().getPlayer(owner);
        if (p != null) {
            var max = p.getAttribute(Attributes.MAX_HEALTH);
            if (max != null) max.removeModifier(GIVEN);
        }
    }

    /** The cage: whose heart it keeps, and how much it holds. */
    public static final class Cage extends BlockEntity {
        @Nullable UUID owner;
        float held;

        public Cage(BlockPos pos, BlockState state) {
            super(Relics.KEPT_HEART_CAGE.get(), pos, state);
        }

        public float held() {
            return held;
        }

        public void fill(float amount) {
            held = Math.min(MOST, held + amount);
            show();
        }

        /** Saves, and sets how full it looks. */
        void show() {
            setChanged();
            if (level == null || level.isClientSide()) return;
            int full = Math.min(4, (int) (held / MOST * 5));
            BlockState s = getBlockState();
            if (s.hasProperty(FULL) && s.getValue(FULL) != full) level.setBlock(worldPosition, s.setValue(FULL, full), 3);
        }

        public void bind(ServerPlayer p) {
            if (KEPT.containsKey(p.getUUID())) return;
            owner = p.getUUID();
            var max = p.getAttribute(Attributes.MAX_HEALTH);
            if (max != null) max.addOrReplacePermanentModifier(new AttributeModifier(GIVEN, -2, AttributeModifier.Operation.ADD_VALUE));
            if (p.getHealth() > p.getMaxHealth()) p.setHealth(p.getMaxHealth());
            KEPT.put(owner, GlobalPos.of(p.level().dimension(), worldPosition.immutable()));
            p.level().playSound(null, worldPosition, SoundEvents.WARDEN_HEARTBEAT, SoundSource.BLOCKS, 1.5f, 1f);
            setChanged();
        }

        /** Its owner takes their heart back; anyone else sets loose all it holds on its owner. */
        public void broken(ServerLevel level, Player by) {
            if (owner == null) return;
            UUID was = owner;
            owner = null;
            ServerPlayer o = level.getServer().getPlayerList().getPlayer(was);
            if (!by.getUUID().equals(was) && o != null && held > 0) {
                BreastplateItem.paying = true;
                try {
                    o.hurtServer(o.level(), o.damageSources().magic(), held);
                } finally {
                    BreastplateItem.paying = false;
                }
            }
            forget(level.getServer(), was);
        }

        @Override
        public void onLoad() {
            super.onLoad();
            if (owner != null && level != null && !level.isClientSide()) KEPT.put(owner, GlobalPos.of(level.dimension(), worldPosition.immutable()));
        }

        @Override
        public void setRemoved() {
            super.setRemoved();
            if (owner != null) KEPT.remove(owner, GlobalPos.of(level.dimension(), worldPosition));
        }

        void beat(ServerLevel level, BlockPos pos) {
            if (owner == null) return;
            int every = held > MOST / 2f ? 20 : 30;
            if (level.getGameTime() % every != 0) return;
            float loud = 1f + held / MOST;
            level.playSound(null, pos, SoundEvents.WARDEN_HEARTBEAT, SoundSource.BLOCKS, loud * 1.5f, 0.8f);
            level.sendParticles(new DustParticleOptions(0x8A0F14, 1f), pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 3 + (int) (held / 8), 0.2, 0.2, 0.2, 0);
        }

        @Override
        protected void saveAdditional(ValueOutput out) {
            super.saveAdditional(out);
            if (owner != null) out.store("owner", UUIDUtil.CODEC, owner);
            out.putFloat("held", held);
        }

        @Override
        protected void loadAdditional(ValueInput in) {
            super.loadAdditional(in);
            owner = in.read("owner", UUIDUtil.CODEC).orElse(null);
            held = in.getFloatOr("held", 0);
        }
    }

    // ---- Events ----

    @Nullable
    static Cage of(ServerPlayer p) {
        GlobalPos at = KEPT.get(p.getUUID());
        if (at == null || at.dimension() != p.level().dimension()) return null;
        BlockPos pos = at.pos();
        if (p.level().dimension() == darktorch.abyss.Abyss.LEVEL) {
            if (darktorch.abyss.Slabs.slabAt(pos.getX(), pos.getZ()) != darktorch.abyss.Slabs.slabAt((long) Math.floor(p.getX()), (long) Math.floor(p.getZ()))) return null;
        } else if (pos.distToCenterSqr(p.position()) > (double) FAR * FAR) return null;
        return p.level().isLoaded(pos) && p.level().getBlockEntity(pos) instanceof Cage c && p.getUUID().equals(c.owner) ? c : null;
    }

    /** It drinks from every death near it. */
    static void died(LivingDeathEvent event) {
        LivingEntity e = event.getEntity();
        if (!(e.level() instanceof ServerLevel level)) return;
        for (GlobalPos at : KEPT.values()) {
            if (at.dimension() != level.dimension() || at.pos().distToCenterSqr(e.position()) > DRINK * DRINK) continue;
            if (!(level.getBlockEntity(at.pos()) instanceof Cage c) || c.held >= MOST) continue;
            c.fill(e.getMaxHealth() / 10f);
            Vec3 from = e.position().add(0, e.getBbHeight() / 2, 0), to = Vec3.atCenterOf(at.pos());
            for (int k = 0; k <= 8; k++) {
                Vec3 v = from.lerp(to, k / 8.0);
                level.sendParticles(new DustParticleOptions(0xB01A20, 0.8f), v.x, v.y, v.z, 1, 0, 0, 0, 0);
            }
        }
    }

    /** A blow that would kill its owner is paid from it, if it holds enough. */
    static void pay(LivingDamageEvent.Pre event) {
        if (!(event.getEntity() instanceof ServerPlayer p) || event.getNewDamage() < p.getHealth() || darktorch.abyss.Eden.ate(p, darktorch.abyss.Eden.Tree.KNOWLEDGE)) return;
        if (event.getSource().is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY)) return;
        Cage c = of(p);
        if (c == null || c.held < event.getNewDamage()) return;
        c.held -= event.getNewDamage();
        c.show();
        event.setNewDamage(Math.max(0, p.getHealth() - 2));
        p.level().sendParticles(ParticleTypes.DAMAGE_INDICATOR, p.getX(), p.getY() + 1, p.getZ(), 12, 0.4, 0.5, 0.4, 0.1);
        p.level().playSound(null, p.blockPosition(), SoundEvents.WARDEN_HEARTBEAT, SoundSource.PLAYERS, 2f, 0.5f);
    }

    /** When the server stops: nothing of this world is carried into the next one. */
    static void forgetWorld() {
        KEPT.clear();
    }
}
