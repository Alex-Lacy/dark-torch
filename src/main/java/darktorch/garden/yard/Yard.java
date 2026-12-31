package darktorch.garden.yard;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import darktorch.DarkTorchMod;
import java.util.Comparator;
import java.util.Locale;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.jspecify.annotations.Nullable;

/** The Yard: small stone children who play on what you build. Everything of theirs is registered here. */
@Mod(DarkTorchMod.MODID)
public final class Yard {
    private static final DeferredRegister<EntityType<?>> TYPES = DeferredRegister.create(Registries.ENTITY_TYPE, DarkTorchMod.MODID);
    private static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(DarkTorchMod.MODID);
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(DarkTorchMod.MODID);

    /** She's sent every tick, so that a hop is drawn along the very line that was tried for room. */
    public static final DeferredHolder<EntityType<?>, EntityType<YardChild>> CHILD = TYPES.register("garden_yard_child",
            key -> EntityType.Builder.of(YardChild::new, MobCategory.MISC).sized(Hops.WIDE, Hops.TALL).eyeHeight(0.85f).fireImmune().clientTrackingRange(8).updateInterval(1)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, key)));
    /** What she came out of. Its looks are a stand-in, to be replaced by the artist's. */
    public static final DeferredBlock<Plinth> PLINTH = BLOCKS.registerBlock("garden_yard_plinth", Plinth::new, p -> p.mapColor(MapColor.STONE).strength(1.5f, 1200).sound(SoundType.STONE).noOcclusion());

    static {
        ITEMS.registerSimpleBlockItem(PLINTH);
    }

    /** A rough cube, a little smaller than a block. */
    public static final class Plinth extends Block {
        private static final VoxelShape SHAPE = Block.box(3, 0, 3, 13, 10, 13);

        Plinth(BlockBehaviour.Properties p) {
            super(p);
        }

        @Override
        protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
            return SHAPE;
        }
    }

    public Yard(IEventBus modBus) {
        TYPES.register(modBus);
        BLOCKS.register(modBus);
        ITEMS.register(modBus);
        modBus.addListener((EntityAttributeCreationEvent e) -> e.put(CHILD.get(), Animal.createAnimalAttributes().add(Attributes.MAX_HEALTH, 20).add(Attributes.MOVEMENT_SPEED, 0).build()));
        NeoForge.EVENT_BUS.addListener(Yard::commands);
    }

    /** A new child, whose home is where she's put. */
    public static YardChild child(ServerLevel level, Vec3 at, float yaw, boolean freed, @Nullable Part head) {
        YardChild c = CHILD.get().create(level, EntitySpawnReason.COMMAND);
        Vec3 to = Hops.nearest(level, at, 2, v -> true);
        c.snapTo(to == null ? at : to, yaw, 0);
        c.yBodyRot = c.yHeadRot = yaw;
        c.freed(freed);
        if (head != null) c.wear(head.place, head, 1);
        c.temperament(Temperament.values()[level.getRandom().nextInt(Temperament.values().length)]);
        level.addFreshEntity(c);
        return c;
    }

    // ---- /darktorch garden_yard, for trying things out and for filming ----

    private static void commands(RegisterCommandsEvent event) {
        LiteralArgumentBuilder<CommandSourceStack> child = spawns("child", false);
        child.then(spawns("in_block", false)).then(spawns("freed", true));
        LiteralArgumentBuilder<CommandSourceStack> play = Commands.literal("play");
        for (YardChild.Play p : new YardChild.Play[] {YardChild.Play.SLIDE, YardChild.Play.PERCH, YardChild.Play.BUTT})
            play.then(Commands.literal(p.name().toLowerCase(Locale.ROOT)).executes(c -> play(c.getSource(), p)));
        event.getDispatcher().register(Commands.literal("darktorch").then(Commands.literal("garden_yard").requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS)).then(child).then(play)));
    }

    private static LiteralArgumentBuilder<CommandSourceStack> spawns(String word, boolean freed) {
        return Commands.literal(word).executes(c -> spawn(c.getSource(), freed, null)).then(Commands.literal("horns").executes(c -> spawn(c.getSource(), freed, Part.HORNS)));
    }

    private static int spawn(CommandSourceStack from, boolean freed, @Nullable Part head) {
        child(from.getLevel(), from.getPosition(), from.getRotation().y, freed, head);
        return Command.SINGLE_SUCCESS;
    }

    private static int play(CommandSourceStack from, YardChild.Play what) {
        YardChild c = from.getLevel().getEntitiesOfClass(YardChild.class, AABB.ofSize(from.getPosition(), 64, 64, 64), x -> x.isAlive() && (what != YardChild.Play.BUTT || x.wears(Part.HORNS))).stream()
                .min(Comparator.comparingDouble(x -> x.distanceToSqr(from.getPosition()))).orElse(null);
        if (c == null) {
            from.sendFailure(Component.translatable("command.darktorch.garden_yard.nobody"));
            return 0;
        }
        if (!c.play(from.getLevel(), what)) {
            from.sendFailure(Component.translatable("command.darktorch.garden_yard.nothing", what.name().toLowerCase(Locale.ROOT)));
            return 0;
        }
        from.sendSuccess(() -> Component.translatable("command.darktorch.garden_yard.off"), false);
        return Command.SINGLE_SUCCESS;
    }
}
