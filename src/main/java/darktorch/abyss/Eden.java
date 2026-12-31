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

    /** What an eater had is gone, if the fruit was taken back since they ate it. It's on its tree again already. */
    public static void stripped(ServerPlayer p) {
        for (Tree t : Tree.values()) if (ate(p, t) && RelicRegister.of(p.level()).uneaten(t.fruit(), p)) p.removeData(EATEN.get());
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

    /** Where the fruit hangs, and the foot of the limb the serpent winds round, from a grove's middle. */
    private static final int[] FRUIT = {5, 5, 0}, FOOT = {8, 1, 0};

    /**
     * The one tree in the middle, twice as high as the ring round it and far wider, pale under a dark flat crown, on a mound of its own. A true one
     * and a false one are the same but for the serpent, so nobody can tell from here. A limb comes down from the end of the lowest bough to the ground.
     */
    static void build(Site s) {
        Tree real = real(s.i);
        boolean glows = real == null ? s.roll(1, 1, 420) < GLOWS : real == Tree.LIFE;
        BlockState wood = real == null ? AbyssSites.block("doubt_bark") : (real == Tree.LIFE ? AbyssBlocks.LIFE_WOOD : AbyssBlocks.KNOWLEDGE_WOOD).get().defaultBlockState();
        BlockState leaf = real == null ? AbyssSites.block(glows ? "doubt_glow" : "doubt_crown") : (glows ? AbyssBlocks.LIFE_LEAVES : AbyssBlocks.KNOWLEDGE_LEAVES).get().defaultBlockState();
        for (int x = -7; x <= 7; x++) for (int z = -7; z <= 7; z++) {
            double d = AbyssMap.hypot(x - 0.5, z - 0.5) + s.roll(x, z, 422) * 0.8;
            for (int y = 1; y <= 2; y++) if (d < (y == 1 ? 6.6 : 4.2)) s.set(x, y, z, AbyssSites.block(real == null ? "doubt_earth" : "sure_earth"));
        }
        // Its crown first, in flat clouds one over another like an old cedar's, so that the wood goes through it.
        plate(s, 0.5, 12, 0.5, 5.6, leaf);
        plate(s, 0.5, 13, 0.5, 4.4, leaf);
        plate(s, 0.5, 14, 0.5, 2.4, leaf);
        // Which way each bough goes, how high it starts, how far it goes, how much it climbs, and how wide the cloud at the end of it is.
        int[][] boughs = {{1, 0, 7, 10, 1, 35}, {-1, 0, 8, 8, 2, 43}, {0, 1, 9, 8, 2, 40}, {0, -1, 7, 8, 2, 39}, {1, 1, 10, 5, 1, 30}, {-1, -1, 10, 5, 1, 32}, {1, -1, 9, 5, 1, 27}};
        for (boolean leaves : new boolean[] {true, false}) for (int[] b : boughs) {
            int x = 0, z = 0, y = b[2];
            for (int k = 1; k <= b[3]; k++) {
                x = (b[0] > 0 ? 1 : 0) + b[0] * k;
                z = (b[1] > 0 ? 1 : 0) + b[1] * k;
                // It wanders a little on its way, but for the lowest, which has the fruit on it.
                if (b[2] > 7 && k > 3) {
                    if (b[0] == 0) x += s.roll(b[2], b[1], 423) < 0.5 ? 1 : -1;
                    if (b[1] == 0) z += s.roll(b[2], b[0], 423) < 0.5 ? 1 : -1;
                }
                y = b[2] + (b[4] * k + b[3] / 2) / b[3];
                if (leaves) continue;
                s.set(x, y, z, wood);
                if (k < 3) s.set(x, y - 1, z, wood);
                // Where it climbs, it's as thick as two.
                if ((b[4] * k + b[3] / 2) / b[3] > (b[4] * (k - 1) + b[3] / 2) / b[3]) s.set(x, y - 1, z, wood);
            }
            if (leaves) {
                plate(s, x, y + 1, z, b[5] / 10.0, leaf);
                plate(s, x - b[0] * 0.5, y + 2, z - b[1] * 0.5, b[5] / 10.0 - 1.5, leaf);
            }
        }
        s.fill(0, 0, 0, 1, 12, 1, wood);
        // Great roots, down off the mound, each its own length and going its own way. They're also the way up.
        double[] roots = {0.75, 1.9, 2.75, 3.6, 4.5, 5.6};
        for (int n = 0; n < roots.length; n++) {
            double way = roots[n] + (s.roll(n, 0, 424) - 0.5) * 0.4, bend = (s.roll(n, 1, 424) - 0.5) * 0.14, x = 0.5, z = 0.5, far = 5.5 + s.roll(n, 2, 424) * 2.5, high = 4.6 + s.roll(n, 3, 424);
            for (double d = 0.5; d <= far; d += 0.5) {
                x += Math.cos(way) * 0.5;
                z += Math.sin(way) * 0.5;
                way += bend;
                int up = (int) Math.round(1 + high * Math.pow(1 - d / (far + 0.5), 1.6));
                s.fill((int) Math.round(x), 0, (int) Math.round(z), (int) Math.round(x), up, (int) Math.round(z), wood);
            }
        }
        s.fill(FOOT[0], FOOT[1], FOOT[2], FOOT[0], 7, FOOT[2], wood);
        s.set(FRUIT[0], FRUIT[1] + 1, FRUIT[2], real == null ? AbyssSites.block("doubt_stalk") : (real == Tree.LIFE ? AbyssBlocks.LIFE_STALK : AbyssBlocks.KNOWLEDGE_STALK).get().defaultBlockState());
        // What's false always bears. What's true bears while its fruit is on no one (tick).
        if (real == null) s.set(FRUIT[0], FRUIT[1], FRUIT[2], AbyssSites.block(glows ? "doubt_pale_fruit" : "doubt_dark_fruit"));
    }

    /** One flat layer of leaves, ragged at its edge. */
    private static void plate(Site s, double x, int y, double z, double r, BlockState leaf) {
        for (int bx = (int) Math.floor(x - r); bx <= x + r; bx++) for (int bz = (int) Math.floor(z - r); bz <= z + r; bz++)
            if (AbyssMap.hypot(bx - x, bz - z) + s.roll(bx * 31 + y, bz, 421) * 1.3 <= r) s.set(bx, y, bz, leaf);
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
            else if (!out && level.getBlockState(fruit).isAir() && level.getBlockState(fruit.above()).getBlock() instanceof Stalk) level.setBlock(fruit, hangs.defaultBlockState(), Block.UPDATE_ALL);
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
        stripped(p);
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

    public static final class Stalk extends Wood {
        private static final VoxelShape SHAPE = Block.column(2, 0, 16);

        public Stalk(Properties properties, Tree tree) {
            super(properties, tree);
        }

        @Override
        VoxelShape shape() {
            return SHAPE;
        }
    }

    public static final class Fruit extends Wood {
        private static final VoxelShape SHAPE = Block.column(9, 5, 16);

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
                RelicRegister.of(p.level()).eaten(this, p);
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
