package darktorch.abyss;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import darktorch.DarkTorchMod;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.util.TriState;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.level.BlockGrowFeatureEvent;
import net.neoforged.neoforge.event.level.ExplosionEvent;
import net.neoforged.neoforge.event.level.block.BreakBlockEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

/**
 * The garden behind Malkuth's door: who gets in and out, what the spring washes away, and the rules of the four quiet places, one for each of
 * the four who went in. Nothing here fights. See {@link Garden} for the lie of it.
 */
public final class Paradise {
    private Paradise() {}

    public static final ResourceKey<Level> LEVEL = ResourceKey.create(Registries.DIMENSION, DarkTorchMod.id("paradise"));
    /** What opens the shut door: the Crown, once there is one. */
    public static final TagKey<Item> CROWN = TagKey.create(Registries.ITEM, DarkTorchMod.id("opens_the_shut_door"));
    /** Ticks: how long to stand in the light before it lets you out, how long the bright water can be looked at, and how long honey is enough for. */
    private static final int LEAVES = 60, STARES = 80, SWEET = 24000;
    private static final double LOOKS = 26;

    /** What the garden remembers of someone: where they came in from, whether they've ever left, their name being Other, the tree they've planted for it, and when they last had honey. */
    private record Known(Optional<BlockPos> from, boolean left, boolean other, Optional<BlockPos> planted, long honey) {
        static final Known NOBODY = new Known(Optional.empty(), false, false, Optional.empty(), Long.MIN_VALUE / 2);
        static final com.mojang.serialization.MapCodec<Known> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(BlockPos.CODEC.optionalFieldOf("from").forGetter(Known::from),
                Codec.BOOL.optionalFieldOf("left", false).forGetter(Known::left), Codec.BOOL.optionalFieldOf("other", false).forGetter(Known::other),
                BlockPos.CODEC.optionalFieldOf("planted").forGetter(Known::planted), Codec.LONG.optionalFieldOf("honey", NOBODY.honey).forGetter(Known::honey)).apply(i, Known::new));
    }

    private static final DeferredRegister<AttachmentType<?>> ATTACHMENTS = DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, DarkTorchMod.MODID);
    private static final Supplier<AttachmentType<Boolean>> OPENED = ATTACHMENTS.register("door_opened", () -> AttachmentType.builder(() -> false)
            .serialize(Codec.BOOL.fieldOf("opened"), b -> b).copyOnDeath().sync(ByteBufCodecs.BOOL.cast()).build());
    private static final Supplier<AttachmentType<Known>> KNOWN = ATTACHMENTS.register("known_in_paradise", () -> AttachmentType.builder(() -> Known.NOBODY).serialize(Known.CODEC).copyOnDeath().build());
    /** Counted only while someone's here: ticks in the light, ticks looking at the bright water. */
    private static final java.util.Map<java.util.UUID, int[]> COUNTS = new java.util.concurrent.ConcurrentHashMap<>();

    public static void register(IEventBus modBus, IEventBus game) {
        ATTACHMENTS.register(modBus);
        game.addListener(Paradise::tick);
        game.addListener(Paradise::ripen);
        game.addListener((BreakBlockEvent e) -> {
            if (kept((Level) e.getLevel(), e.getPos()) && !e.getPlayer().isCreative()) e.setCanceled(true);
        });
        game.addListener((BlockEvent.EntityPlaceEvent e) -> {
            if (!(e.getLevel() instanceof Level level) || !here(level)) return;
            if (kept(level, e.getPos()) && !(e.getEntity() instanceof Player p && p.isCreative())) e.setCanceled(true);
            else if (e.getEntity() instanceof ServerPlayer p && known(p).other && e.getPlacedBlock().getBlock() instanceof SaplingBlock) {
                Known k = known(p);
                p.setData(KNOWN.get(), new Known(k.from, k.left, true, Optional.of(e.getPos().immutable()), k.honey));
                say(p, "planted");
            }
        });
        game.addListener((net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.RightClickBlock e) -> {
            if (!e.getEntity().isShiftKeyDown() && answers(e.getLevel(), e.getPos(), e.getEntity(), e.getHand())) {
                e.setCancellationResult(InteractionResult.SUCCESS);
                e.setCanceled(true);
            }
        });
        // Nothing that grows here has thorns.
        game.addListener((net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent e) -> {
            if (here(e.getEntity().level()) && e.getSource().is(net.minecraft.world.damagesource.DamageTypes.SWEET_BERRY_BUSH)) e.setCanceled(true);
        });
        game.addListener((BlockGrowFeatureEvent e) -> {
            if (e.getLevel() instanceof ServerLevel level && here(level)) for (ServerPlayer p : level.getServer().getPlayerList().getPlayers()) if (known(p).planted.filter(e.getPos()::equals).isPresent()) other(p, false);
        });
        game.addListener((ExplosionEvent.Detonate e) -> {
            if (here(e.getLevel())) e.getAffectedBlocks().removeIf(q -> kept(e.getLevel(), q));
        });
        game.addListener((PlayerEvent.NameFormat e) -> {
            if (e.getEntity() instanceof ServerPlayer p && known(p).other) e.setDisplayname(Component.translatable("message.darktorch.paradise.other"));
        });
        game.addListener((PlayerEvent.TabListNameFormat e) -> {
            if (e.getEntity() instanceof ServerPlayer p && known(p).other) e.setDisplayName(Component.translatable("message.darktorch.paradise.other"));
        });
        game.addListener((PlayerEvent.PlayerLoggedOutEvent e) -> COUNTS.remove(e.getEntity().getUUID()));
    }

    /** A level the tests use for it, where there's no Paradise. */
    public static Level standIn;

    public static boolean here(Level level) {
        return level != null && (level.dimension() == LEVEL || level == standIn);
    }

    /** Whether a place is by the door or the throne, where nothing changes. */
    static boolean kept(Level level, BlockPos p) {
        if (!here(level)) return false;
        return Math.hypot(p.getX(), p.getZ() - Garden.DOOR) < Garden.KEPT || Math.abs(p.getX()) < 5 && p.getZ() > 8 && p.getZ() < Garden.DOOR || Math.hypot(p.getX(), p.getZ() - Garden.SPRING) < 8;
    }

    /** The table laid for one, and the little throne. True if it was one of them that was touched. */
    private static boolean answers(Level level, BlockPos at, Player player, net.minecraft.world.InteractionHand hand) {
        if (!here(level) || Math.abs(at.getX()) > 2 || at.getY() < Garden.LEVEL - 1 || at.getY() > Garden.LEVEL + 4) return false;
        boolean table = at.getY() >= Garden.LEVEL && (at.getZ() == Garden.TABLE && Math.abs(at.getX()) <= 1 || at.getZ() == Garden.TABLE + 2 && at.getX() == 0), throne = at.getZ() >= Garden.THRONE && at.getZ() <= Garden.THRONE + 3;
        if (!table && !throne || !kept(level, at)) return false;
        if (!(player instanceof ServerPlayer p) || hand != net.minecraft.world.InteractionHand.MAIN_HAND) return true;
        if (throne) say(p, "throne");
        else if (!p.getFoodData().needsFood()) say(p, "table_full");
        else {
            // However often it's eaten from, it's laid.
            p.getFoodData().eat(20, 1);
            level.playSound(null, at, SoundEvents.GENERIC_EAT.value(), SoundSource.PLAYERS, 0.8f, 1);
            say(p, "table");
        }
        return true;
    }

    private static Known known(Player p) {
        return p.getExistingData(KNOWN.get()).orElse(Known.NOBODY);
    }

    private static void say(ServerPlayer p, String what) {
        p.sendSystemMessage(Component.translatable("message.darktorch.paradise." + what), true);
    }

    // ---- In and out ----

    /** Whether the shut door is open to somebody. */
    public static boolean opened(Entity e) {
        return e instanceof Player p && p.getExistingData(OPENED.get()).orElse(false);
    }

    public static void open(ServerPlayer p) {
        p.setData(OPENED.get(), true);
    }

    static void enter(ServerPlayer p) {
        ServerLevel garden = p.level().getServer().getLevel(LEVEL);
        if (garden == null || p.isOnPortalCooldown()) return;
        Known k = known(p);
        boolean first = k.from.isEmpty();
        p.setData(KNOWN.get(), new Known(Optional.of(p.blockPosition()), k.left, k.other, k.planted, k.honey));
        // What's on a lead comes too. There are no animals here but those.
        List<Mob> led = p.level().getEntitiesOfClass(Mob.class, p.getBoundingBox().inflate(12), m -> m.getLeashHolder() == p);
        Vec3 to = threshold();
        p.teleport(new TeleportTransition(garden, to, Vec3.ZERO, 180, 0, TeleportTransition.DO_NOTHING));
        for (Mob m : led) {
            Entity came = m.teleport(new TeleportTransition(garden, to.add(0, 0, -1), Vec3.ZERO, 180, 0, TeleportTransition.DO_NOTHING));
            if (came instanceof Mob beast) beast.setLeashedTo(p, true);
        }
        p.setPortalCooldown(60);
        COUNTS.remove(p.getUUID());
        garden.playSound(null, p.blockPosition(), SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.AMBIENT, 1, 0.8f);
        // Somewhere a bell rings, once, for someone who hasn't been before.
        if (first) {
            for (ServerPlayer q : garden.players()) q.playSound(SoundEvents.BELL_RESONATE, 0.7f, 1.3f);
            p.connection.send(new net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket(30, 90, 40));
            p.connection.send(new net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket(Component.translatable("message.darktorch.paradise.welcome")));
            p.connection.send(new net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket(Component.empty()));
        }
    }

    /** Just inside, looking at the throne. */
    private static Vec3 threshold() {
        return new Vec3(0.5, Garden.LEVEL + 1, Garden.DOOR - 2.5);
    }

    private static void leave(ServerPlayer p) {
        Known k = known(p);
        ServerLevel abyss = p.level().getServer().getLevel(Abyss.LEVEL);
        if (abyss == null) return;
        if (k.from.isPresent()) p.teleport(new TeleportTransition(abyss, Vec3.atBottomCenterOf(k.from.get()), Vec3.ZERO, p.getYRot() + 180, 0, TeleportTransition.DO_NOTHING));
        else p.teleport(p.findRespawnPositionAndUseSpawnBlock(false, TeleportTransition.DO_NOTHING));
        p.setPortalCooldown(100);
        COUNTS.remove(p.getUUID());
        if (k.left) return;
        p.setData(KNOWN.get(), new Known(k.from, true, k.other, k.planted, k.honey));
        mark(p);
        p.level().playSound(null, p.blockPosition(), SoundEvents.PLAYER_HURT_FREEZE, SoundSource.PLAYERS, 1, 0.7f);
    }

    /** The heart it costs to have left, which nothing gives back. */
    private static void mark(ServerPlayer p) {
        var hearts = p.getAttribute(Attributes.MAX_HEALTH);
        var id = DarkTorchMod.id("left_paradise");
        if (known(p).left && !hearts.hasModifier(id)) hearts.addPermanentModifier(new AttributeModifier(id, -2, AttributeModifier.Operation.ADD_VALUE));
        if (p.getHealth() > p.getMaxHealth()) p.setHealth(p.getMaxHealth());
    }

    // ---- While someone's here ----

    private static void tick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer p)) return;
        if (p.tickCount % 20 == 0) mark(p);
        if (!here(p.level())) return;
        int[] count = COUNTS.computeIfAbsent(p.getUUID(), u -> new int[2]);
        boolean lit = p.level().getBlockState(p.blockPosition()).is(AbyssBlocks.GARDEN_LIGHT.get()) && !p.isOnPortalCooldown();
        count[0] = lit ? count[0] + 1 : 0;
        if (count[0] == 1) say(p, known(p).left ? "leaving" : "leaving_first");
        if (count[0] >= LEAVES) {
            leave(p);
            return;
        }
        if (p.tickCount % 4 != 0) return;
        count[1] = staring(p) ? count[1] + 4 : Math.max(0, count[1] - 8);
        if (count[1] >= STARES) {
            count[1] = 0;
            Vec3 to = threshold();
            p.teleportTo(p.level(), to.x, to.y, to.z, java.util.Set.of(), 180, 0, true);
            p.level().playSound(null, p.blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.AMBIENT, 1, 0.5f);
            say(p, "looked");
        }
        if (p.tickCount % 20 == 0 && p.isInWater() && Math.hypot(p.getX() - 0.5, p.getZ() - Garden.SPRING - 0.5) < Garden.POOL + 1) wash(p);
    }

    /** Whether someone is looking at the bright water. The client asks this too, to whiten what they see. */
    public static boolean staring(Player p) {
        Vec3 eye = p.getEyePosition();
        BlockHitResult hit = p.level().clip(new ClipContext(eye, eye.add(p.getLookAngle().scale(LOOKS)), ClipContext.Block.VISUAL, ClipContext.Fluid.ANY, p));
        return p.level().getBlockState(hit.getBlockPos()).is(darktorch.DarkFluids.BRIGHTWATER_BLOCK.get());
    }

    /** How long it can be looked at, in ticks. */
    public static int stares() {
        return STARES;
    }

    // ---- The spring ----

    /** One lasting change that can be washed away: whether someone has it, and how it goes back into the world. Whatever else changes people for good adds itself here. */
    public record Washing(Predicate<ServerPlayer> has, Consumer<ServerPlayer> undo) {}

    public static final List<Washing> WASHINGS = new java.util.concurrent.CopyOnWriteArrayList<>(List.of(
            new Washing(p -> Eden.ate(p, Eden.Tree.KNOWLEDGE) || Eden.ate(p, Eden.Tree.LIFE), Eden::forget), new Washing(AbyssEyes::has, AbyssEyes::wash)));

    public static void wash(ServerPlayer p) {
        for (Washing w : WASHINGS) if (w.has.test(p)) {
            w.undo.accept(p);
            p.level().sendParticles(ParticleTypes.SPLASH, p.getX(), p.getY() + 1, p.getZ(), 60, 0.5, 0.3, 0.5, 0.2);
            p.level().sendParticles(ParticleTypes.END_ROD, p.getX(), p.getY() + 1, p.getZ(), 24, 0.5, 0.8, 0.5, 0.03);
            p.level().playSound(null, p.blockPosition(), SoundEvents.PLAYER_SPLASH_HIGH_SPEED, SoundSource.PLAYERS, 1, 1.2f);
            say(p, "washed");
            return;
        }
    }

    // ---- The one who cut the shoots ----

    static void other(ServerPlayer p, boolean is) {
        Known k = known(p);
        if (k.other == is) return;
        p.setData(KNOWN.get(), new Known(k.from, k.left, is, Optional.empty(), k.honey));
        p.refreshDisplayName();
        p.refreshTabListName();
        say(p, is ? "cut" : "grown");
        p.level().playSound(null, p.blockPosition(), is ? SoundEvents.BELL_RESONATE : SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 1, is ? 0.5f : 1.1f);
    }

    public static boolean isOther(Player p) {
        return known(p).other;
    }

    // ---- Fruit that falls by itself ----

    private static void ripen(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel level) || !here(level) || level.getGameTime() % 40 != 0) return;
        for (ServerPlayer p : level.players()) {
            BlockPos.MutableBlockPos at = new BlockPos.MutableBlockPos();
            for (int n = 0; n < 24; n++) {
                at.set(p.getBlockX() + level.getRandom().nextInt(49) - 24, p.getBlockY() + level.getRandom().nextInt(10) - 1, p.getBlockZ() + level.getRandom().nextInt(49) - 24);
                BlockState s = level.getBlockState(at);
                if (!s.is(AbyssBlocks.GARDEN_FRUIT.get())) continue;
                level.removeBlock(at, false);
                level.addFreshEntity(new ItemEntity(level, at.getX() + 0.5, at.getY() + 0.3, at.getZ() + 0.5, new ItemStack(Items.APPLE), 0, 0, 0));
                level.playSound(null, at, SoundEvents.CAVE_VINES_PICK_BERRIES, SoundSource.BLOCKS, 0.6f, 0.8f);
                // Another comes on somewhere under the same leaves.
                for (int k = 0; k < 12; k++) {
                    BlockPos bud = at.offset(level.getRandom().nextInt(7) - 3, level.getRandom().nextInt(3) - 1, level.getRandom().nextInt(7) - 3);
                    if (!bud.equals(at) && level.isEmptyBlock(bud) && level.getBlockState(bud.above()).getBlock() instanceof LeavesBlock) {
                        level.setBlockAndUpdate(bud, s);
                        break;
                    }
                }
                break;
            }
        }
    }

    // ---- Blocks ----

    /** Counts as every kind of ground there is, and hurries on whatever grows on it. */
    public static final class SoilBlock extends Block {
        public SoilBlock(Properties properties) {
            super(properties);
        }

        @Override
        public TriState canSustainPlant(BlockState state, BlockGetter level, BlockPos pos, Direction facing, BlockState plant) {
            return TriState.TRUE;
        }

        @Override
        protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
            BlockPos up = pos.above();
            BlockState on = level.getBlockState(up);
            if (on.isRandomlyTicking() && !(on.getBlock() instanceof SoilBlock)) on.randomTick(level, up, random);
        }
    }

    /** Marble so clear that it looks like water. Do not say that it is. Laid deep, it's one clear stone from its surface to its bed. */
    public static final class ClearMarbleBlock extends Block {
        /** Whether there's more of it over it, and under it. */
        public static final BooleanProperty UP = BooleanProperty.create("up"), DOWN = BooleanProperty.create("down");

        public ClearMarbleBlock(Properties properties) {
            super(properties);
            registerDefaultState(defaultBlockState().setValue(UP, false).setValue(DOWN, false));
        }

        @Override
        protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
            b.add(UP, DOWN);
        }

        @Override
        public BlockState getStateForPlacement(BlockPlaceContext c) {
            return defaultBlockState().setValue(UP, c.getLevel().getBlockState(c.getClickedPos().above()).is(this)).setValue(DOWN, c.getLevel().getBlockState(c.getClickedPos().below()).is(this));
        }

        @Override
        protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos, Direction side, BlockPos by, BlockState beside, RandomSource random) {
            return side == Direction.UP ? state.setValue(UP, beside.is(this)) : side == Direction.DOWN ? state.setValue(DOWN, beside.is(this)) : state;
        }

        @Override
        protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
            if (!stack.is(Items.BUCKET) && !stack.is(Items.GLASS_BOTTLE)) return super.useItemOn(stack, state, level, pos, player, hand, hit);
            if (player instanceof ServerPlayer p) {
                level.playSound(null, pos, stack.is(Items.BUCKET) ? SoundEvents.ITEM_BREAK.value() : SoundEvents.GLASS_BREAK, SoundSource.PLAYERS, 1, 0.9f);
                stack.consume(1, player);
                say(p, "water");
            }
            return InteractionResult.SUCCESS;
        }
    }

    /** One of the saplings that were here first. */
    public static final class ShootBlock extends AbyssPlantBlock {
        public ShootBlock(Properties properties) {
            super(properties);
        }

        @Override
        public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
            if (player instanceof ServerPlayer p && here(level)) other(p, true);
            return super.playerWillDestroy(level, pos, state, player);
        }
    }

    /** What hangs in the orchard. */
    public static final class FruitBlock extends Block {
        public static final IntegerProperty SORT = IntegerProperty.create("sort", 0, 2);
        private static final VoxelShape SHAPE = Block.column(8, 6, 16);

        public FruitBlock(Properties properties) {
            super(properties);
        }

        @Override
        protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
            builder.add(SORT);
        }

        @Override
        protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
            return SHAPE;
        }

        @Override
        protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
            return !level.isEmptyBlock(pos.above());
        }

        @Override
        protected BlockState updateShape(BlockState state, LevelReader level, net.minecraft.world.level.ScheduledTickAccess ticks, BlockPos pos, Direction to, BlockPos beside, BlockState neighbour, RandomSource random) {
            return canSurvive(state, level, pos) ? state : Blocks.AIR.defaultBlockState();
        }

        @Override
        protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
            if (level instanceof ServerLevel) {
                level.removeBlock(pos, false);
                popResource(level, pos, new ItemStack(Items.APPLE));
                level.playSound(null, pos, SoundEvents.CAVE_VINES_PICK_BERRIES, SoundSource.BLOCKS, 1, 0.9f);
            }
            return InteractionResult.SUCCESS;
        }
    }

    /** Honey: one taste is good, and more is too much. */
    public static final class HoneyBlock extends HorizontalDirectionalBlock {
        public HoneyBlock(Properties properties) {
            super(properties);
        }

        @Override
        protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
            builder.add(FACING);
        }

        @Override
        protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
            if (!(player instanceof ServerPlayer p)) return InteractionResult.SUCCESS;
            Known k = known(p);
            level.playSound(null, pos, SoundEvents.HONEY_DRINK.value(), SoundSource.PLAYERS, 1, 1);
            boolean enough = level.getGameTime() - k.honey < SWEET;
            if (enough) {
                p.addEffect(new MobEffectInstance(MobEffects.HUNGER, 600, 1));
                p.addEffect(new MobEffectInstance(MobEffects.POISON, 120, 0));
            } else {
                p.setData(KNOWN.get(), new Known(k.from, k.left, k.other, k.planted, level.getGameTime()));
                p.getFoodData().eat(8, 1.2f);
                p.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 400, 1));
            }
            say(p, enough ? "honey_more" : "honey");
            return InteractionResult.SUCCESS_SERVER;
        }
    }

    /** What fills the doorway from inside. */
    public static final class LightBlock extends Block {
        /** Which way it's walked through. */
        public static final net.minecraft.world.level.block.state.properties.EnumProperty<Direction.Axis> AXIS = net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_AXIS;

        public LightBlock(Properties properties) {
            super(properties);
            registerDefaultState(stateDefinition.any().setValue(AXIS, Direction.Axis.Z));
        }

        @Override
        protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
            builder.add(AXIS);
        }

        @Override
        protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
            return state.getValue(AXIS) == Direction.Axis.Z ? Shapes.box(0, 0, 0.4, 1, 1, 0.6) : Shapes.box(0.4, 0, 0, 0.6, 1, 1);
        }

        @Override
        protected boolean skipRendering(BlockState state, BlockState beside, Direction side) {
            return beside.is(this) || super.skipRendering(state, beside, side);
        }
    }

    // ---- Malkuth's door ----

    static InteractionResult knock(ItemStack stack, Level level, BlockPos pos, Player player) {
        if (opened(player) || !stack.is(CROWN)) return InteractionResult.TRY_WITH_EMPTY_HAND;
        // It's for whoever made it, and nobody else.
        if (!darktorch.relic.CrownOfSacrifice.serves(stack, player)) {
            if (player instanceof ServerPlayer p) say(p, "not_yours");
            return InteractionResult.FAIL;
        }
        if (player instanceof ServerPlayer p) {
            open(p);
            level.playSound(null, pos, SoundEvents.VAULT_OPEN_SHUTTER, SoundSource.BLOCKS, 1.4f, 0.5f);
            level.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.BLOCKS, 1, 0.7f);
        }
        return InteractionResult.SUCCESS;
    }

    static void through(Level level, Entity e) {
        if (e instanceof ServerPlayer p && opened(p) && p.level() == level) level.getServer().execute(() -> {
            if (p.level() == level && p.isAlive()) enter(p);
        });
    }

    /** For the command. */
    public static void visit(ServerPlayer p) {
        p.setPortalCooldown(0);
        enter(p);
    }

    /** /darktorch abyss goto, for the garden: one of its finds, or paradise_tree, _spring, _parting, _orchard, _river, _marble. */
    static int go(net.minecraft.commands.CommandSourceStack source, ServerPlayer p, String place) {
        ServerLevel garden = source.getServer().getLevel(LEVEL);
        Garden g = AbyssLight.map(source.getServer().getLevel(Abyss.LEVEL)).garden;
        double[] at = switch (place) {
            case "paradise_tree" -> new double[] {0, 34, 24};
            case "paradise_spring" -> new double[] {0, Garden.SPRING, 1};
            case "paradise_parting" -> new double[] {0, -Garden.PARTS, 6};
            default -> null;
        };
        double off = place.equals("paradise_tree") ? 62 : place.equals("paradise_parting") ? 30 : 13;
        for (double r = 100; at == null && r < 3000; r += 12) for (int k = 0; k < 24 && at == null; k++) {
            double x = Math.cos(k * Math.PI / 12) * r, z = Math.sin(k * Math.PI / 12) * r;
            if (place.equals("paradise_" + g.land(x, z).name().toLowerCase(java.util.Locale.ROOT)) && g.land(x + 30, z) == g.land(x, z) && g.land(x - 30, z) == g.land(x, z)) at = new double[] {x, z, g.top(x, z) - Garden.LEVEL + 3};
        }
        if (at == null) {
            Garden.Site best = null;
            for (boolean small : new boolean[] {true, false}) for (Garden.Site s : small ? g.pieces(-1500, -1500, 1500, 1500) : g.places(-2500, -2500, 2500, 2500))
                if ((place.equals("paradise_disc") ? small && GardenLand.song(s) != null : Finds.ALL.get(s.find()).name().equals(place)) && (best == null || Math.hypot(s.x(), s.z()) < Math.hypot(best.x(), best.z()))) best = s;
            if (best == null) {
                source.sendFailure(Component.literal("Nothing called " + place + "."));
                return 0;
            }
            at = new double[] {best.x(), best.z(), best.y() - Garden.LEVEL + 3};
            off = best.r() * 1.5 + 4;
        }
        p.setPortalCooldown(100);
        p.teleport(new TeleportTransition(garden, new Vec3(at[0] + 0.5, Garden.LEVEL + at[2] + off * 0.35, at[1] + 0.5 + off), Vec3.ZERO, 180, 18, TeleportTransition.DO_NOTHING));
        return 1;
    }
}
