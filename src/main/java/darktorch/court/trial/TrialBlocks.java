package darktorch.court.trial;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import darktorch.DarkTorchMod;
import darktorch.ModBlocks;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/** The trial's blocks: the ring's gong and rewards chest, and the arena's Tribunal Stone, grate, chopping block and door out. */
public final class TrialBlocks {
    private TrialBlocks() {}

    private static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, DarkTorchMod.MODID);

    /** Nothing breaks it, moves it or blows it up. */
    private static BlockBehaviour.Properties fixed(ResourceKey<Block> key) {
        return BlockBehaviour.Properties.of().setId(key).mapColor(MapColor.COLOR_RED).strength(-1f, 3600000f).noLootTable().pushReaction(PushReaction.BLOCK);
    }

    private static ResourceKey<Block> key(net.minecraft.resources.Identifier k) {
        return ResourceKey.create(Registries.BLOCK, k);
    }

    public static final DeferredBlock<Block> TRIBUNAL_STONE = ModBlocks.BLOCKS.register("tribunal_stone", k -> new Block(fixed(key(k)).sound(SoundType.NETHER_BRICKS)));
    public static final DeferredBlock<Grate> TRIBUNAL_GRATE = ModBlocks.BLOCKS.register("tribunal_grate", k -> new Grate(fixed(key(k)).mapColor(MapColor.METAL).sound(SoundType.METAL).noOcclusion()));
    public static final DeferredBlock<Block> CHOPPING_BLOCK = ModBlocks.BLOCKS.register("chopping_block", k -> new Block(fixed(key(k)).mapColor(MapColor.WOOD).sound(SoundType.WOOD)));
    public static final DeferredBlock<GongBlock> GONG = ModBlocks.BLOCKS.register("trial_gong", k -> new GongBlock(fixed(key(k)).mapColor(MapColor.METAL).sound(SoundType.ANVIL).noOcclusion()));
    public static final DeferredBlock<DoorOutBlock> DOOR_OUT = ModBlocks.BLOCKS.register("trial_door", k -> new DoorOutBlock(fixed(key(k)).mapColor(MapColor.METAL).sound(SoundType.METAL).noOcclusion().lightLevel(s -> 8)));
    public static final DeferredBlock<RewardsBlock> REWARDS = ModBlocks.BLOCKS.register("trial_rewards", k -> new RewardsBlock(fixed(key(k)).mapColor(MapColor.WOOD).sound(SoundType.WOOD)));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<Rewards>> REWARDS_ENTITY =
            BLOCK_ENTITIES.register("trial_rewards", () -> new BlockEntityType<>(Rewards::new, REWARDS.get()));

    static {
        for (DeferredBlock<? extends Block> b : List.of(TRIBUNAL_STONE, TRIBUNAL_GRATE, CHOPPING_BLOCK, GONG, DOOR_OUT, REWARDS)) item(b);
    }

    private static DeferredItem<BlockItem> item(DeferredBlock<? extends Block> block) {
        DeferredItem<BlockItem> item = ModBlocks.ITEMS.registerItem(block.getId().getPath(), p -> new BlockItem(block.get(), p), p -> p.useBlockDescriptionPrefix());
        darktorch.abyss.AbyssBlocks.addToTab(item);
        return item;
    }

    public static void register(IEventBus modBus) {
        BLOCK_ENTITIES.register(modBus);
    }

    /** The roof and the gates: iron bars nothing breaks. */
    public static final class Grate extends IronBarsBlock {
        Grate(Properties p) {
            super(p);
        }
    }

    // ---- The gong ----

    /** Struck at the ring, it begins a trial; struck in the arena between rounds, it begins the next round. */
    public static final class GongBlock extends Block {
        GongBlock(Properties p) {
            super(p);
        }

        @Override
        protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
            if (level.isClientSide()) return InteractionResult.SUCCESS;
            if (player instanceof ServerPlayer p) Trial.struck((ServerLevel) level, pos, p);
            return InteractionResult.SUCCESS_SERVER;
        }
    }

    /** The open door between rounds: leave with your winnings. */
    public static final class DoorOutBlock extends Block {
        DoorOutBlock(Properties p) {
            super(p);
        }

        @Override
        protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
            if (level.isClientSide()) return InteractionResult.SUCCESS;
            if (player instanceof ServerPlayer p) Trial.leave(p);
            return InteractionResult.SUCCESS_SERVER;
        }
    }

    // ---- The rewards chest: each player's own winnings ----

    public static final class RewardsBlock extends BaseEntityBlock {
        private static final MapCodec<RewardsBlock> CODEC = simpleCodec(RewardsBlock::new);

        RewardsBlock(Properties p) {
            super(p);
        }

        @Override
        protected MapCodec<? extends BaseEntityBlock> codec() {
            return CODEC;
        }

        @Override
        protected RenderShape getRenderShape(BlockState state) {
            return RenderShape.MODEL;
        }

        @Override
        public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
            return new Rewards(pos, state);
        }

        @Override
        protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
            if (level.isClientSide()) return InteractionResult.SUCCESS;
            if (!(player instanceof ServerPlayer p) || !(level.getBlockEntity(pos) instanceof Rewards r)) return InteractionResult.PASS;
            SimpleContainer box = r.box(p.getUUID());
            p.openMenu(new SimpleMenuProvider((id, inv, who) -> ChestMenu.threeRows(id, inv, box), Component.translatable("container.darktorch.trial_rewards")));
            return InteractionResult.SUCCESS_SERVER;
        }
    }

    /** Each player's winnings, which only they can see. */
    public static final class Rewards extends BlockEntity {
        public static final int SIZE = 27;
        private static final Codec<Map<UUID, List<ItemStack>>> KEPT = Codec.unboundedMap(UUIDUtil.STRING_CODEC, ItemStack.OPTIONAL_CODEC.listOf());
        private final Map<UUID, List<ItemStack>> kept = new HashMap<>();

        public Rewards(BlockPos pos, BlockState state) {
            super(REWARDS_ENTITY.get(), pos, state);
        }

        /** Someone's box, kept up to date as they take from it. */
        SimpleContainer box(UUID who) {
            SimpleContainer box = new SimpleContainer(SIZE);
            List<ItemStack> mine = kept.getOrDefault(who, List.of());
            for (int i = 0; i < Math.min(SIZE, mine.size()); i++) box.setItem(i, mine.get(i).copy());
            box.addListener(c -> {
                List<ItemStack> now = new ArrayList<>();
                for (int i = 0; i < SIZE; i++) now.add(box.getItem(i).copy());
                if (now.stream().allMatch(ItemStack::isEmpty)) kept.remove(who);
                else kept.put(who, now);
                setChanged();
            });
            return box;
        }

        /** Puts someone's winnings in: what doesn't fit is lost. */
        public void add(UUID who, List<ItemStack> won) {
            SimpleContainer box = box(who);
            for (ItemStack s : won) box.addItem(s.copy());
            box.setChanged();
        }

        public List<ItemStack> of(UUID who) {
            return kept.getOrDefault(who, List.of()).stream().filter(s -> !s.isEmpty()).toList();
        }

        @Override
        protected void saveAdditional(ValueOutput out) {
            super.saveAdditional(out);
            out.store("kept", KEPT, Map.copyOf(kept));
        }

        @Override
        protected void loadAdditional(ValueInput in) {
            super.loadAdditional(in);
            kept.clear();
            in.read("kept", KEPT).ifPresent(m -> m.forEach((k, v) -> kept.put(k, new ArrayList<>(v))));
        }
    }
}
