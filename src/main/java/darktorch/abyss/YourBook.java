package darktorch.abyss;

import darktorch.DarkTorchMod;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.StatType;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

/** The one book in Hod with your name on it. It's a record: how far down you've been, what has killed you, and what you've killed. Whoever opens it reads their own. */
public class YourBook extends HorizontalDirectionalBlock {
    private static final VoxelShape SHAPE = net.minecraft.world.phys.shapes.Shapes.or(Block.box(0, 0, 0, 16, 2, 16), Block.box(4, 2, 4, 12, 14, 12), Block.box(1, 12, 1, 15, 17, 15));
    private static final DeferredRegister<AttachmentType<?>> ATTACHMENTS = DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, DarkTorchMod.MODID);
    /** The floors a player has stood on, a bit for each. */
    private static final Supplier<AttachmentType<Integer>> BEEN = ATTACHMENTS.register("floors_been", () -> AttachmentType.builder(() -> 0).serialize(com.mojang.serialization.Codec.INT.fieldOf("floors")).copyOnDeath().build());

    /** Shows the pages, on the client. */
    public static Consumer<List<Component>> show = pages -> {};

    public YourBook(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, net.minecraft.core.Direction.NORTH));
    }

    static void register(IEventBus modBus, IEventBus gameBus) {
        ATTACHMENTS.register(modBus);
        gameBus.addListener(YourBook::standing);
    }

    private static void standing(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer p) || p.tickCount % 40 != 0 || !p.onGround()) return;
        if (p.level().dimension() == Abyss.LEVEL) been(p, Slabs.slabAt(p.blockPosition().getX(), p.blockPosition().getZ()));
        else if (p.level().dimension() == Paradise.LEVEL) been(p, PARADISE);
    }

    /** Paradise has a world of its own, so it keeps the bit after the last slab's. */
    static final int PARADISE = 13;

    /** Whether they have stood on this floor, by its key (AbyssMap.floorKey), or in Paradise. The Book of Raziel asks this. */
    public static boolean reached(ServerPlayer p, String floor) {
        int been = p.getData(BEEN);
        if (floor.equals("paradise")) return (been >> PARADISE & 1) != 0;
        for (int s = 0; s < AbyssMap.FLOORS; s++) if (AbyssMap.floorKey(s).equals(floor) && (been >> s & 1) != 0) return true;
        return false;
    }

    /** Notes that somebody has stood on a floor. */
    public static void been(ServerPlayer p, int slab) {
        int before = p.getData(BEEN), now = before | 1 << slab;
        if (now != before) p.setData(BEEN, now);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (player instanceof ServerPlayer p) {
            level.playSound(null, pos, SoundEvents.BOOK_PAGE_TURN, SoundSource.BLOCKS, 1, 0.7f);
            PacketDistributor.sendToPlayer(p, new Pages(pages(p)));
        }
        return InteractionResult.SUCCESS;
    }

    private static net.minecraft.network.chat.MutableComponent line(String key, Object... with) {
        return Component.translatable("your_book.darktorch." + key, with);
    }

    /** A heading, or nothing, and what's under it with a line between. */
    private static Component page(Component head, Component... under) {
        var page = Component.empty().append(head).append("\n\n");
        for (Component c : under) page.append("\n").append(c).append("\n");
        return page;
    }

    /** What it says about somebody. */
    public static List<Component> pages(ServerPlayer p) {
        var stats = p.getStats();
        List<Component> all = new ArrayList<>();
        all.add(page(p.getDisplayName(), line("title.1"), line("title.2")));

        int been = p.getData(BEEN);
        var floors = Component.empty().append(line("down")).append("\n");
        for (int s = 0; s <= AbyssMap.MALKUTH; s++) if (s != 10 && s != 11) {
            // What it hasn't seen you do, it leaves room for.
            floors.append("\n").append(line("floor." + ((been >> s & 1) != 0 ? AbyssMap.floorKey(s) : "blank")));
        }
        all.add(floors);

        int deaths = stats.getValue(Stats.CUSTOM.get(Stats.DEATHS));
        EntityType<?> by = most(p, Stats.ENTITY_KILLED_BY), of = most(p, Stats.ENTITY_KILLED);
        all.add(deaths == 0 ? page(line("deaths"), line("deaths.none"), line("deaths.page"))
                : by == null ? page(line("deaths"), line("deaths.times", deaths), line("deaths.alone"))
                : page(line("deaths"), line("deaths.times", deaths), line("deaths.by", by.getDescription()), line("deaths.again", stats.getValue(Stats.ENTITY_KILLED_BY.get(by)))));
        all.add(of == null ? page(line("kills"), line("kills.none"), line("kills.asked"))
                : page(line("kills"), line("kills.all", stats.getValue(Stats.CUSTOM.get(Stats.MOB_KILLS))), line("kills.most", of.getDescription(), stats.getValue(Stats.ENTITY_KILLED.get(of))), line("kills.why")));
        // Distances are counted in hundredths of a block, and harm in tenths of half a heart.
        all.add(page(line("rest"), line("rest.fallen", stats.getValue(Stats.CUSTOM.get(Stats.FALL_ONE_CM)) / 100), line("rest.hearts", stats.getValue(Stats.CUSTOM.get(Stats.DAMAGE_TAKEN)) / 20),
                line("rest.chests", stats.getValue(Stats.CUSTOM.get(Stats.OPEN_CHEST))), line("rest.crept", stats.getValue(Stats.CUSTOM.get(Stats.CROUCH_ONE_CM)) / 100)));
        all.add((been >> AbyssMap.MALKUTH & 1) != 0 ? page(Component.empty(), line("last.deep"), line("last"), line("last.up")) : page(Component.empty(), line("last"), line("last.stuck")));
        return all;
    }

    /** What a player has the most of in a count of creatures, or null for nothing at all. */
    private static EntityType<?> most(ServerPlayer p, StatType<EntityType<?>> count) {
        EntityType<?> best = null;
        int most = 0;
        for (EntityType<?> type : BuiltInRegistries.ENTITY_TYPE) {
            int n = p.getStats().getValue(count, type);
            if (n > most) {
                most = n;
                best = type;
            }
        }
        return best;
    }

    record Pages(List<Component> pages) implements CustomPacketPayload {
        static final Type<Pages> TYPE = new Type<>(DarkTorchMod.id("your_book"));
        static final StreamCodec<RegistryFriendlyByteBuf, Pages> CODEC = StreamCodec.composite(ComponentSerialization.STREAM_CODEC.apply(ByteBufCodecs.list(16)), Pages::pages, Pages::new);

        @Override
        public Type<Pages> type() {
            return TYPE;
        }
    }
}
