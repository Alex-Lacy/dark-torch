package darktorch.abyss;

import darktorch.DarkTorchMod;
import darktorch.abyss.AbyssSites.Site;
import darktorch.relic.Grade;
import darktorch.relic.RelicItem;
import darktorch.relic.RelicRegister;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.EntityCollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingExperienceDropEvent;
import net.neoforged.neoforge.event.entity.living.LivingUseTotemEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

/**
 * The Tree of Knowledge and the Tree of Life, which stand on a few of Da'at's false groves and are really there, and the one fruit each has in
 * the whole world. Whoever eats of one can never touch the other again.
 */
public final class Eden {
    private Eden() {}

    /** AL's to settle: the Fruit of Life's hearts, in half hearts, and what's left of its eater's blows. */
    private static final double LIFE = 20, MEEK = 0.8;
    /** How near a mob that's after you is seen through walls. */
    private static final double HUNTED = 32;
    /** Of the groves whose tree isn't there, how many have one that glows. */
    private static final double GLOWS = 0.5;

    public enum Tree {
        KNOWLEDGE, LIFE;

        Tree other() {
            return this == LIFE ? KNOWLEDGE : LIFE;
        }

        RelicItem fruit() {
            return (this == LIFE ? AbyssBlocks.FRUIT_OF_LIFE : AbyssBlocks.FRUIT_OF_KNOWLEDGE).get();
        }
    }

    private static final DeferredRegister<AttachmentType<?>> ATTACHMENTS = DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, DarkTorchMod.MODID);
    /** What someone has eaten of: 0 neither, 1 Knowledge, 2 Life. */
    private static final Supplier<AttachmentType<Integer>> EATEN = ATTACHMENTS.register("eaten_of", () -> AttachmentType.builder(() -> 0)
            .serialize(com.mojang.serialization.Codec.INT.fieldOf("tree"), n -> n != 0).copyOnDeath().sync(ByteBufCodecs.VAR_INT.cast()).build());

    public static void register(IEventBus modBus, IEventBus game) {
        ATTACHMENTS.register(modBus);
        game.addListener(Eden::tick);
        game.addListener(EventPriority.LOWEST, Eden::meek);
        game.addListener((LivingUseTotemEvent e) -> {
            if (ate(e.getEntity(), Tree.KNOWLEDGE)) e.setCanceled(true);
        });
        // What you know stays known.
        game.addListener((LivingExperienceDropEvent e) -> {
            if (ate(e.getEntity(), Tree.KNOWLEDGE)) e.setCanceled(true);
        });
        game.addListener((PlayerEvent.Clone e) -> {
            if (!e.isWasDeath() || !ate(e.getOriginal(), Tree.KNOWLEDGE)) return;
            e.getEntity().experienceLevel = e.getOriginal().experienceLevel;
            e.getEntity().experienceProgress = e.getOriginal().experienceProgress;
            e.getEntity().totalExperience = e.getOriginal().totalExperience;
        });
    }

    /** Whether someone has eaten of a tree. */
    public static boolean ate(Entity e, Tree tree) {
        return e instanceof Player && e.getExistingData(EATEN.get()).orElse(0) == tree.ordinal() + 1;
    }

    static void eat(Player p, Tree tree) {
        p.setData(EATEN.get(), tree.ordinal() + 1);
    }

    /** Undoes it: Lethe, or the Altar. The fruit grows back on its tree. */
    public static void forget(ServerPlayer p) {
        for (Tree t : Tree.values()) if (ate(p, t)) RelicRegister.of(p.level()).lost(t.fruit());
        p.removeData(EATEN.get());
    }

    // ---- Where they stand ----

    /** The tree that's really there in the middle of a grove, or null if it's a Doubt like the rest. */
    static Tree real(AbyssMap.Island i) {
        int t = AbyssMap.tree(i);
        return t == 0 ? null : Tree.values()[t - 1];
    }

    /** The grove with a tree that's really there whose clearing this is in, inside its ring of Doubts, or null. */
    public static AbyssMap.@org.jspecify.annotations.Nullable Island clearing(AbyssMap map, Vec3 v) {
        for (AbyssMap.Island i : map.islands(AbyssMap.DAAT, v.x - 12, v.z - 12, v.x + 12, v.z + 12, v.y - 14, v.y + 4)) {
            double dx = i.x() - v.x, dz = i.z() - v.z;
            if (real(i) != null && dx * dx + dz * dz < 12 * 12 && v.y > i.y() - 4 && v.y < i.y() + 14) return i;
        }
        return null;
    }

    /** Where the fruit hangs, and where the serpent lies, from a grove's middle. */
    private static final int[] FRUIT = {1, 4, 2}, FOOT = {-1, 1, 1};

    static void build(Site s) {
        Tree real = real(s.i);
        boolean glows = real == null ? s.roll(1, 1, 420) < GLOWS : real == Tree.LIFE;
        BlockState wood = real == null ? AbyssSites.block("doubt_log") : (real == Tree.LIFE ? AbyssBlocks.LIFE_WOOD : AbyssBlocks.KNOWLEDGE_WOOD).get().defaultBlockState();
        BlockState leaf = real == null ? AbyssSites.block(glows ? "doubt_glow" : "doubt_leaves") : (glows ? AbyssBlocks.LIFE_LEAVES : AbyssBlocks.KNOWLEDGE_LEAVES).get().defaultBlockState();
        // Its crown first, so that the wood goes through it.
        crown(s, 0, 11, 0, 3.6, leaf);
        int[][] boughs = {{1, 0, 5, 5}, {-1, 0, 7, 4}, {0, 1, 5, 5}, {0, -1, 6, 5}};
        for (int[] b : boughs) crown(s, b[0] * b[3], b[2] + 2, b[1] * b[3], 2.4, leaf);
        for (int[] b : boughs) for (int k = 1; k <= b[3]; k++) s.set(b[0] * k, b[2] + (k > 3 ? 1 : 0), b[1] * k, wood);
        s.fill(0, 0, 0, 0, 11, 0, wood);
        for (int[] r : new int[][] {{1, 0}, {-1, 0}, {0, -1}}) s.set(r[0], 1, r[1], wood);
        s.set(1, 5, 2, wood);
        // What's false always bears. What's true bears while its fruit is on no one (tick).
        if (real == null) s.set(FRUIT[0], FRUIT[1], FRUIT[2], AbyssSites.block(glows ? "doubt_pale_fruit" : "doubt_dark_fruit"));
    }

    private static void crown(Site s, int x, int y, int z, double r, BlockState leaf) {
        int n = (int) Math.ceil(r);
        for (int dx = -n; dx <= n; dx++) for (int dy = -n; dy <= n; dy++) for (int dz = -n; dz <= n; dz++) {
            double d = Math.sqrt(dx * dx + dy * dy * 1.9 + dz * dz) + s.roll((x + dx) * 31 + y + dy, z + dz, 421) * 0.9;
            if (d <= r) s.set(x + dx, y + dy, z + dz, leaf);
        }
    }

    private static BlockPos at(AbyssMap.Island i, int[] from) {
        Site s = new Site(null, i);
        return new BlockPos((int) (s.wx(from[0], from[2]) + Slabs.realX(AbyssMap.DAAT, 0)), s.y + from[1], (int) (s.wz(from[0], from[2]) + Slabs.realZ(AbyssMap.DAAT, 0)));
    }

    /** Hangs the fruit on the real trees near someone, or takes it off them if it's out in the world, and puts the serpent on a Tree of Knowledge. */
    static void tend(ServerLevel level, AbyssMap map, Vec3 v) {
        for (AbyssMap.Island i : map.islands(AbyssMap.DAAT, v.x - 80, v.z - 80, v.x + 80, v.z + 80, v.y - 80, v.y + 80)) {
            Tree tree = real(i);
            if (tree == null) continue;
            BlockPos fruit = at(i, FRUIT), foot = at(i, FOOT);
            if (!level.isLoaded(fruit) || !level.isLoaded(foot)) continue;
            Block hangs = (tree == Tree.LIFE ? AbyssBlocks.LIFE_FRUIT : AbyssBlocks.KNOWLEDGE_FRUIT).get();
            boolean out = RelicRegister.of(level).isOut(tree.fruit()), there = level.getBlockState(fruit).is(hangs);
            if (out && there) level.setBlock(fruit, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
            else if (!out && level.getBlockState(fruit).isAir()) level.setBlock(fruit, hangs.defaultBlockState(), Block.UPDATE_ALL);
            if (tree == Tree.KNOWLEDGE) serpent(level, foot);
        }
    }

    private static void serpent(ServerLevel level, BlockPos foot) {
        var type = BuiltInRegistries.ENTITY_TYPE.getOptional(DarkTorchMod.id("tree_serpent")).orElse(null);
        if (type == null || !level.getEntities(type, new AABB(foot).inflate(16), e -> true).isEmpty()) return;
        Entity e = type.create(level, EntitySpawnReason.STRUCTURE);
        if (e == null) return;
        e.snapTo(foot.getX() + 0.5, foot.getY(), foot.getZ() + 0.5, 0, 0);
        level.addFreshEntity(e);
    }

    // ---- What eating does ----

    private static void tick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer p) || p.tickCount % 10 != 0) return;
        var hearts = p.getAttribute(Attributes.MAX_HEALTH);
        var id = DarkTorchMod.id("fruit_of_life");
        if (ate(p, Tree.LIFE)) {
            if (!hearts.hasModifier(id)) hearts.addPermanentModifier(new AttributeModifier(id, LIFE, AttributeModifier.Operation.ADD_VALUE));
        } else if (hearts.hasModifier(id)) hearts.removeModifier(id);
        if (ate(p, Tree.KNOWLEDGE)) PacketDistributor.sendToPlayer(p, new Hunters(p.level().getEntitiesOfClass(Mob.class, p.getBoundingBox().inflate(HUNTED), m -> m.getTarget() == p).stream().map(Entity::getId).toList()));
    }

    /** After everything that makes a blow stronger. */
    private static void meek(LivingDamageEvent.Pre event) {
        if (ate(event.getSource().getEntity(), Tree.LIFE)) event.setNewDamage((float) (event.getNewDamage() * MEEK));
    }

    /** Whatever is after someone who knows, for their eyes only. */
    public record Hunters(List<Integer> ids) implements CustomPacketPayload {
        public static final Type<Hunters> TYPE = new Type<>(DarkTorchMod.id("hunters"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Hunters> CODEC = ByteBufCodecs.VAR_INT.apply(ByteBufCodecs.list()).map(Hunters::new, Hunters::ids).cast();

        @Override
        public Type<Hunters> type() {
            return TYPE;
        }
    }

    /** The client's: what's after the player just now. */
    public static volatile java.util.Set<Integer> hunters = java.util.Set.of();

    // ---- Wood, leaves and fruit ----

    /** Part of a real tree. To someone who has eaten of the other one it's a Doubt. */
    public static class Wood extends Block {
        final Tree tree;

        public Wood(Properties properties, Tree tree) {
            super(properties);
            this.tree = tree;
        }

        VoxelShape shape() {
            return Shapes.block();
        }

        final boolean gone(CollisionContext context) {
            return context instanceof EntityCollisionContext c && c.getEntity() != null && ate(c.getEntity(), tree.other());
        }

        @Override
        protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
            return gone(context) ? Shapes.empty() : shape();
        }

        @Override
        protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
            return getShape(state, level, pos, context);
        }

        @Override
        protected boolean skipRendering(BlockState state, BlockState beside, net.minecraft.core.Direction side) {
            return beside.is(this) || super.skipRendering(state, beside, side);
        }
    }

    public static final class Fruit extends Wood {
        private static final VoxelShape SHAPE = Block.column(7, 5, 16);

        public Fruit(Properties properties, Tree tree) {
            super(properties, tree);
        }

        @Override
        VoxelShape shape() {
            return SHAPE;
        }

        @Override
        protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
            if (ate(player, tree.other())) return InteractionResult.PASS;
            if (!(level instanceof ServerLevel server)) return InteractionResult.SUCCESS;
            level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
            if (!RelicRegister.of(server).claim(tree.fruit())) return InteractionResult.SUCCESS_SERVER;
            ItemStack fruit = new ItemStack(tree.fruit());
            if (!player.getInventory().add(fruit)) player.drop(fruit, false, net.minecraft.util.Prediction.SERVER_ONLY);
            level.playSound(null, pos, SoundEvents.CAVE_VINES_PICK_BERRIES, SoundSource.BLOCKS, 1, 0.6f);
            return InteractionResult.SUCCESS_SERVER;
        }
    }

    /** One of the two, picked. */
    public static final class FruitItem extends RelicItem {
        final Tree tree;

        public FruitItem(Properties properties, Tree tree) {
            super(properties, Grade.ATZILUTH, true);
            this.tree = tree;
        }

        @Override
        public InteractionResult use(Level level, Player player, InteractionHand hand) {
            if (player.getExistingData(EATEN.get()).orElse(0) != 0) {
                if (player instanceof ServerPlayer p) p.sendSystemMessage(Component.translatable("message.darktorch.fruit.eaten"), true);
                return InteractionResult.FAIL;
            }
            ItemStack held = player.getItemInHand(hand);
            Consumable food = held.get(DataComponents.CONSUMABLE);
            return food == null ? InteractionResult.PASS : food.startConsuming(player, held, hand);
        }

        @Override
        public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity eater) {
            ItemStack left = super.finishUsingItem(stack, level, eater);
            if (eater instanceof ServerPlayer p) {
                eat(p, tree);
                p.connection.send(new net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket(20, 100, 40));
                p.connection.send(new net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket(Component.translatable("message.darktorch.fruit." + tree.name().toLowerCase(java.util.Locale.ROOT))));
                p.connection.send(new net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket(Component.empty()));
                level.playSound(null, p.blockPosition(), tree == Tree.LIFE ? SoundEvents.BEACON_ACTIVATE : SoundEvents.BELL_RESONATE, SoundSource.PLAYERS, 1.4f, tree == Tree.LIFE ? 1.2f : 0.5f);
                if (tree == Tree.LIFE) p.level().getServer().schedule(new net.minecraft.server.TickTask(p.level().getServer().getTickCount() + 11, () -> p.setHealth(p.getMaxHealth())));
            }
            return left;
        }
    }

    /** What stands for a block on a false island. For the tests. */
    public static BlockState doubt(BlockState s) {
        return Doubts.of(s);
    }
}
