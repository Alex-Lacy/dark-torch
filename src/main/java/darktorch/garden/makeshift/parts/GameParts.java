package darktorch.garden.makeshift.parts;

import darktorch.DarkTorchMod;
import darktorch.garden.makeshift.Makeshift;
import darktorch.garden.makeshift.Mark;
import darktorch.garden.makeshift.doing.Doing;
import darktorch.garden.makeshift.game.Climb;
import darktorch.garden.makeshift.game.Crew;
import darktorch.garden.makeshift.game.GameActs;
import darktorch.garden.makeshift.game.GameCommands;
import darktorch.garden.makeshift.game.GameTests;
import darktorch.garden.makeshift.game.Games;
import darktorch.garden.makeshift.game.Heads;
import darktorch.garden.makeshift.game.Stacked;
import darktorch.garden.makeshift.game.ThrownHead;
import darktorch.garden.makeshift.game.visit.Visits;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Supplier;
import java.util.stream.Stream;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** The makeshifts' games: Heads, the Stack that the Ladder builds, and the crews who build against you. */
public final class GameParts {
    private GameParts() {}

    private static final DeferredRegister<EntityType<?>> TYPES = DeferredRegister.create(Registries.ENTITY_TYPE, DarkTorchMod.MODID);

    /** A makeshift's head in the air. Never kept: without it, the head is back on the body. */
    public static final DeferredHolder<EntityType<?>, EntityType<ThrownHead>> HEAD = TYPES.register("garden_makeshift_head",
            key -> EntityType.Builder.<ThrownHead>of(ThrownHead::new, MobCategory.MISC).sized(0.44f, 0.44f).eyeHeight(0.2f).fireImmune().noSave().noSummon()
                    .clientTrackingRange(8).updateInterval(1).build(ResourceKey.create(Registries.ENTITY_TYPE, key)));

    /** Registers, events and messages. Called once, when the mod is made. */
    public static void register(IEventBus modBus) {
        TYPES.register(modBus);
        modBus.addListener(GameTests::onRegister);
        NeoForge.EVENT_BUS.addListener(GameCommands::register);
        Games.register(NeoForge.EVENT_BUS);
        Visits.register(modBus);
    }

    /** Things it does that break into its mark's want and its wandering. */
    public static final List<Supplier<Doing>> URGENT = and(List.of(Stacked::new, () -> new Heads(true)), Visits.URGENT);
    /** Things it does when nothing presses. */
    public static final List<Supplier<Doing>> IDLE = and(List.of(() -> new Heads(false)), Visits.IDLE);
    /** What a hand can do to it. */
    public static final List<Touch> TOUCHES = List.of(Crew.HANDS);
    /** What each mark of this part's wants: the thing it does, made once for each makeshift. */
    public static final Map<Mark, Supplier<Doing>> WANTS = Map.of(Mark.LADDER, Climb::new);
    /** Run for every makeshift, every tick, on the server. */
    public static final List<Consumer<Makeshift>> TICKS = List.of(Heads::check, Stacked::check, GameActs::tick, Visits::tick);

    private static List<Supplier<Doing>> and(List<Supplier<Doing>> first, List<Supplier<Doing>> then) {
        return Stream.concat(first.stream(), then.stream()).toList();
    }
}
