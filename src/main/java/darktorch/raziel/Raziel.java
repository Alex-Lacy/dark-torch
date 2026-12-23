package darktorch.raziel;

import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import darktorch.DarkTorchMod;
import darktorch.ModBlocks;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/** The Book of Raziel: a relic you type questions into, which knows how this world is made. Everything it adds to the game is registered here. */
public final class Raziel {
    private Raziel() {}

    private static final DeferredRegister<BlockEntityType<?>> TYPES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, DarkTorchMod.MODID);

    public static final DeferredBlock<RazielBlock> BLOCK = ModBlocks.BLOCKS.register("book_of_raziel", key -> new RazielBlock(BlockBehaviour.Properties.of()
            .setId(ResourceKey.create(Registries.BLOCK, key)).mapColor(MapColor.LAPIS).strength(50f, 3600000f).requiresCorrectToolForDrops()
            .sound(SoundType.LODESTONE).noOcclusion().pushReaction(PushReaction.IMMOVEABLE)));
    public static final DeferredItem<Item> ITEM = ModBlocks.ITEMS.registerItem("book_of_raziel", p -> new BlockItem(BLOCK.get(), p) {
        @Override
        public void appendHoverText(net.minecraft.world.item.ItemStack stack, TooltipContext context, net.minecraft.world.item.component.TooltipDisplay display,
                                    java.util.function.Consumer<Component> lines, net.minecraft.world.item.TooltipFlag flag) {
            lines.accept(Component.translatable("raziel.tooltip").withStyle(ChatFormatting.BLUE, ChatFormatting.ITALIC));
        }
    }, p -> p.useBlockDescriptionPrefix().stacksTo(1).fireResistant().rarity(Rarity.EPIC));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<RazielBlockEntity>> TYPE =
            TYPES.register("book_of_raziel", () -> new BlockEntityType<>(RazielBlockEntity::new, BLOCK.get()));

    public static final DeferredBlock<InterfacePartBlock> INTERFACE = ModBlocks.BLOCKS.register("angelic_interface_part", key -> new InterfacePartBlock(BlockBehaviour.Properties.of()
            .setId(ResourceKey.create(Registries.BLOCK, key)).mapColor(MapColor.COLOR_GRAY).strength(5f, 1200f).requiresCorrectToolForDrops().sound(SoundType.COPPER).noOcclusion()
            .lightLevel(s -> s.getValue(InterfacePartBlock.SPOT) == InterfacePartBlock.DESK ? 9 : 0).pushReaction(PushReaction.IMMOVEABLE)));
    public static final DeferredItem<Item> INTERFACE_ITEM = ModBlocks.ITEMS.registerItem("angelic_interface_part", p -> new BlockItem(INTERFACE.get(), p) {
        @Override
        public void appendHoverText(net.minecraft.world.item.ItemStack stack, TooltipContext context, net.minecraft.world.item.component.TooltipDisplay display,
                                    java.util.function.Consumer<Component> lines, net.minecraft.world.item.TooltipFlag flag) {
            lines.accept(Component.translatable("raziel.interface.tooltip").withStyle(ChatFormatting.GRAY));
        }
    }, p -> p.useBlockDescriptionPrefix().rarity(Rarity.RARE));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<InterfaceBlockEntity>> INTERFACE_TYPE =
            TYPES.register("angelic_interface", () -> new BlockEntityType<>(InterfaceBlockEntity::new, INTERFACE.get()));

    public static void register(IEventBus modBus, ModContainer container) {
        ModBlocks.addToTab(ITEM);
        ModBlocks.addToTab(INTERFACE_ITEM);
        TYPES.register(modBus);
        // Not SYNCED: a server's budget and limits are its owner's business.
        container.registerConfig(ModConfig.Type.LOCAL, RazielConfig.SPEC, "darktorch-raziel.toml");
        container.registerConfig(ModConfig.Type.CLIENT, RazielConfig.CLIENT_SPEC, "darktorch-raziel-client.toml");
        modBus.addListener(Letters::register);
        RazielGameTests.register(modBus);
        IEventBus game = NeoForge.EVENT_BUS;
        game.addListener(ServerStartedEvent.class, e -> Keeper.open(e.getServer()));
        game.addListener(ServerStoppingEvent.class, e -> Keeper.shut());
        game.addListener(ServerTickEvent.Post.class, e -> {
            if (Keeper.current() != null) Keeper.current().tick();
        });
        // Last, so that a death something else prevents isn't written down.
        game.addListener(EventPriority.LOWEST, LivingDeathEvent.class, Deeds::died);
        game.addListener(Raziel::commands);
    }

    // ---- Commands, for operators: asking without a Book to hand, and looking after him ----

    private static void commands(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("raziel").requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                .then(Commands.literal("ask").then(Commands.argument("question", StringArgumentType.greedyString()).executes(Raziel::ask)))
                .then(Commands.literal("plead").then(Commands.argument("seal", StringArgumentType.word())
                        .suggests((c, b) -> SharedSuggestionProvider.suggest(keeper().seals(c.getSource().getPlayerOrException()).stream().filter(m -> !m.open()).map(m -> m.seal().id()), b))
                        .then(Commands.argument("plea", StringArgumentType.greedyString()).executes(Raziel::plead))))
                .then(Commands.literal("accept").executes(c -> {
                    keeper().accept(c.getSource().getPlayerOrException());
                    return say(c, Component.translatable("raziel.command.accepted"));
                }))
                .then(Commands.literal("pretend").then(Commands.argument("who", StringArgumentType.word())
                        .suggests((c, b) -> SharedSuggestionProvider.suggest(java.util.Arrays.stream(Mode.values()).map(m -> m.name().toLowerCase(java.util.Locale.ROOT)), b)).executes(Raziel::pretend)))
                .then(Commands.literal("why").executes(Raziel::why))
                .then(Commands.literal("budget").executes(c -> say(c, budget())))
                .then(Commands.literal("test").then(Commands.argument("dollars at most", DoubleArgumentType.doubleArg(0.05, 100)).executes(Raziel::test)))
                .then(Commands.literal("wake").executes(c -> {
                    keeper().wake();
                    return say(c, Component.translatable("raziel.command.state." + keeper().sleep().name().toLowerCase(java.util.Locale.ROOT)));
                })));
    }

    private static Keeper keeper() {
        return java.util.Objects.requireNonNull(Keeper.current(), "no server is running");
    }

    private static int say(CommandContext<CommandSourceStack> c, Component text) {
        c.getSource().sendSuccess(() -> text, false);
        return 1;
    }

    private static Component budget() {
        return Component.translatable("raziel.command.budget", String.format("%.2f", keeper().spent()), String.format("%.2f", RazielConfig.MONTHLY_BUDGET.get()),
                Component.translatable("raziel.command.state." + keeper().sleep().name().toLowerCase(java.util.Locale.ROOT)));
    }

    private static int ask(CommandContext<CommandSourceStack> c) throws CommandSyntaxException {
        ServerPlayer p = c.getSource().getPlayerOrException();
        Mode mode = keeper().mode();
        if (keeper().ask(p, StringArgumentType.getString(c, "question"), mode, r -> p.sendSystemMessage(told(r, mode))))
            p.sendSystemMessage(Component.translatable("raziel.thinking").withStyle(ChatFormatting.DARK_AQUA, ChatFormatting.ITALIC));
        return 1;
    }

    private static int plead(CommandContext<CommandSourceStack> c) throws CommandSyntaxException {
        ServerPlayer p = c.getSource().getPlayerOrException();
        Mode mode = keeper().mode();
        if (keeper().plead(p, StringArgumentType.getString(c, "seal"), StringArgumentType.getString(c, "plea"), mode, r -> p.sendSystemMessage(told(r, mode))))
            p.sendSystemMessage(Component.translatable("raziel.thinking").withStyle(ChatFormatting.DARK_AQUA, ChatFormatting.ITALIC));
        return 1;
    }

    /** Tries him and the machine on the real Claude. Nothing in the world is changed. */
    private static int test(CommandContext<CommandSourceStack> c) {
        double most = DoubleArgumentType.getDouble(c, "dollars at most");
        CommandSourceStack to = c.getSource();
        // So that a new key is found without having to wake him first.
        if (keeper().sleep() == Keeper.Sleep.NO_KEY) keeper().wake();
        if (keeper().tryingOut()) return say(c, Component.translatable("raziel.command.test.already"));
        boolean begun = keeper().tryOut(most, r -> to.sendSuccess(() -> r == null ? Component.translatable("raziel.command.test.broke")
                : Component.translatable(r.stopped().isEmpty() ? "raziel.command.test.ended" : "raziel.command.test.stopped", r.right(), r.asked(), String.format("%.2f", r.dollars()),
                        keeper().tryoutFile().toString(), r.stopped()), false));
        return say(c, begun ? Component.translatable("raziel.command.test.begins", String.format("%.2f", most)) : budget());
    }

    private static int pretend(CommandContext<CommandSourceStack> c) {
        String who = StringArgumentType.getString(c, "who");
        for (Mode m : Mode.values()) if (m.name().equalsIgnoreCase(who)) {
            keeper().pretend(m);
            return say(c, Component.translatable("raziel.command.pretend." + m.name().toLowerCase(java.util.Locale.ROOT)));
        }
        c.getSource().sendFailure(Component.translatable("raziel.command.pretend.unknown"));
        return 0;
    }

    /** A reply as chat text. */
    private static Component told(Keeper.Reply r, Mode mode) {
        if (r.outcome() == Keeper.Outcome.ANSWER) return Component.literal(r.text()).withStyle(ChatFormatting.AQUA);
        MutableComponent s = Letters.words(r.outcome().name().toLowerCase(java.util.Locale.ROOT), mode, r.outcome() == Keeper.Outcome.OPENED ? r.title() : r.waitSeconds()).withStyle(ChatFormatting.BLUE);
        if (r.outcome() == Keeper.Outcome.NOTICE) s.append("\n").append(Component.translatable("raziel.notice")).append("\n").append(Component.translatable("raziel.command.how_to_accept"));
        if (!r.text().isEmpty()) s.append("\n" + (r.title().isEmpty() || r.outcome() == Keeper.Outcome.OPENED ? "" : r.title() + "\n") + r.text());
        return s;
    }

    private static int why(CommandContext<CommandSourceStack> c) {
        Keeper.Traced t = keeper().last();
        if (t == null) return say(c, Component.translatable("raziel.command.why_nothing"));
        return say(c, Component.translatable("raziel.command.why", t.asker(), t.question(), t.model(), String.format("%.4f", t.dollars()), String.join("\n", t.passages())));
    }
}
